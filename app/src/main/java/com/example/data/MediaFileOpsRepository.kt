package com.example.data

import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import com.example.model.MediaFolder
import com.example.model.MediaItemModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class FileOpResult(
    val succeeded: Int,
    val failed: Int,
    val message: String
)

class MediaFileOpsRepository(private val context: Context) {

    suspend fun deleteSelection(
        folders: List<MediaFolder>,
        items: List<MediaItemModel>
    ): FileOpResult = withContext(Dispatchers.IO) {
        var ok = 0
        var fail = 0
        val deletedPaths = mutableListOf<String>()

        folders.forEach { folder ->
            if (folder.path.startsWith("streams://") || folder.path.startsWith("picked://")) {
                fail++
                return@forEach
            }
            if (deleteFolder(folder, deletedPaths)) ok++ else fail++
        }

        items.forEach { item ->
            if (item.isStream) {
                fail++
                return@forEach
            }
            if (deleteSingleItem(item, deletedPaths)) ok++ else fail++
        }

        if (deletedPaths.isNotEmpty()) {
            notifyMediaScanner(deletedPaths)
        }
        val msg = when {
            ok > 0 && fail == 0 -> "Deleted $ok item(s)"
            ok > 0 -> "Deleted $ok item(s), $fail skipped/failed"
            else -> "Could not delete selected items (check All Files Access)"
        }
        FileOpResult(ok, fail, msg)
    }

    suspend fun transferSelection(
        folders: List<MediaFolder>,
        items: List<MediaItemModel>,
        destDirPath: String,
        move: Boolean
    ): FileOpResult = withContext(Dispatchers.IO) {
        val targetRoot = File(destDirPath)
        if (!targetRoot.exists() && !targetRoot.mkdirs()) {
            return@withContext FileOpResult(0, folders.size + items.size, "Cannot create destination folder")
        }
        if (!targetRoot.isDirectory || !targetRoot.canWrite()) {
            return@withContext FileOpResult(0, folders.size + items.size, "Destination is not writable (enable All Files Access)")
        }

        var ok = 0
        var fail = 0
        val touchedPaths = mutableListOf<String>()
        val verb = if (move) "Moved" else "Copied"

        folders.forEach { folder ->
            if (folder.path.startsWith("streams://") || folder.path.startsWith("picked://")) {
                fail++
                return@forEach
            }
            val srcDir = File(folder.path)
            val safeTargetName = folder.name.ifBlank { "Folder" }
            if (srcDir.exists() && srcDir.isDirectory) {
                if (srcDir.absolutePath.equals(targetRoot.absolutePath, ignoreCase = true) ||
                    targetRoot.absolutePath.startsWith(srcDir.absolutePath + File.separator, ignoreCase = true)
                ) {
                    fail++
                    return@forEach
                }
                val destFolder = uniqueFile(targetRoot, safeTargetName, isDir = true)
                val copied = copyDirectoryRecursive(srcDir, destFolder, touchedPaths)
                if (copied) {
                    if (move) {
                        val removed = srcDir.deleteRecursively()
                        if (removed) touchedPaths.add(srcDir.absolutePath)
                    }
                    ok++
                } else {
                    fail++
                }
            } else if (folder.items.isNotEmpty()) {
                val destFolder = uniqueFile(targetRoot, safeTargetName, isDir = true)
                if (!destFolder.mkdirs()) {
                    fail++
                    return@forEach
                }
                var anyItemOk = false
                folder.items.filterNot { it.isStream }.forEach { item ->
                    if (transferSingleItemToDir(item, destFolder, move, touchedPaths)) {
                        anyItemOk = true
                    }
                }
                if (anyItemOk) ok++ else fail++
            } else {
                fail++
            }
        }

        items.forEach { item ->
            if (item.isStream) {
                fail++
                return@forEach
            }
            if (transferSingleItemToDir(item, targetRoot, move, touchedPaths)) ok++ else fail++
        }

        if (touchedPaths.isNotEmpty()) {
            notifyMediaScanner(touchedPaths)
        }
        val msg = when {
            ok > 0 && fail == 0 -> "$verb $ok item(s) to ${targetRoot.name}"
            ok > 0 -> "$verb $ok item(s), $fail skipped/failed"
            else -> "Could not ${verb.lowercase()} items (check All Files Access)"
        }
        FileOpResult(ok, fail, msg)
    }

    fun getDefaultParentDirectory(): File {
        val ext = runCatching { Environment.getExternalStorageDirectory() }.getOrNull()
        return if (ext != null && ext.exists()) ext else context.filesDir
    }

    fun createNewFolder(parentPath: String, name: String): File? {
        val clean = name.trim().replace(Regex("[/\\\\:*?\"<>|]"), "_")
        if (clean.isBlank()) return null
        val parent = File(parentPath).takeIf { it.exists() && it.isDirectory } ?: getDefaultParentDirectory()
        val dest = File(parent, clean)
        return if (dest.exists() || dest.mkdirs()) dest else null
    }

    private fun deleteFolder(folder: MediaFolder, deletedPaths: MutableList<String>): Boolean {
        val dir = File(folder.path)
        if (dir.exists() && dir.isDirectory && dir.deleteRecursively()) {
            deletedPaths.add(dir.absolutePath)
            return true
        }
        if (!folder.treeUriString.isNullOrBlank()) {
            val docOk = runCatching {
                val tree = DocumentFile.fromTreeUri(context, Uri.parse(folder.treeUriString))
                tree?.delete() == true
            }.getOrDefault(false)
            if (docOk) return true
        }
        var anyDeleted = false
        folder.items.filterNot { it.isStream }.forEach { item ->
            if (deleteSingleItem(item, deletedPaths)) anyDeleted = true
        }
        runCatching { if (dir.exists() && dir.listFiles().isNullOrEmpty()) dir.delete() }
        return anyDeleted
    }

    private fun deleteSingleItem(item: MediaItemModel, deletedPaths: MutableList<String>): Boolean {
        val uri = Uri.parse(item.uriString)
        val realFile = resolveRealFile(uri, item)
        if (realFile != null && realFile.exists() && realFile.isFile) {
            if (realFile.delete()) {
                deletedPaths.add(realFile.absolutePath)
                if (uri.scheme == "content") {
                    runCatching { context.contentResolver.delete(uri, null, null) }
                }
                return true
            }
        }
        if (uri.scheme == "content") {
            val rows = runCatching { context.contentResolver.delete(uri, null, null) }.getOrDefault(0)
            if (rows > 0) return true
            val docDeleted = runCatching {
                DocumentFile.fromSingleUri(context, uri)?.delete() == true
            }.getOrDefault(false)
            if (docDeleted) return true
        }
        return false
    }

    private fun transferSingleItemToDir(
        item: MediaItemModel,
        destDir: File,
        move: Boolean,
        touchedPaths: MutableList<String>
    ): Boolean {
        val uri = Uri.parse(item.uriString)
        val realSrc = resolveRealFile(uri, item)
        val displayName = realSrc?.name ?: run {
            val ext = item.fileExtension.takeIf { it.isNotBlank() }?.lowercase() ?: "mp4"
            val base = item.title.trim().replace(Regex("[/\\\\:*?\"<>|]"), "_").ifBlank { "media" }
            if (base.contains('.')) base else "$base.$ext"
        }

        if (realSrc != null && realSrc.exists() && realSrc.isFile) {
            if (realSrc.parentFile?.absolutePath.equals(destDir.absolutePath, ignoreCase = true)) {
                return if (move) true else copyFileStream(realSrc, uniqueFile(destDir, displayName, false), touchedPaths)
            }
            val destFile = uniqueFile(destDir, displayName, false)
            if (move && realSrc.renameTo(destFile)) {
                touchedPaths.add(realSrc.absolutePath)
                touchedPaths.add(destFile.absolutePath)
                return true
            }
            val copied = copyFileStream(realSrc, destFile, touchedPaths)
            if (copied && move) {
                if (realSrc.delete()) {
                    touchedPaths.add(realSrc.absolutePath)
                }
                if (uri.scheme == "content") {
                    runCatching { context.contentResolver.delete(uri, null, null) }
                }
            }
            return copied
        }

        // Content/SAF URI stream copy fallback
        val destFile = uniqueFile(destDir, displayName, false)
        val copied = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            } != null
        }.getOrDefault(false)
        if (copied) {
            touchedPaths.add(destFile.absolutePath)
            if (move) {
                runCatching {
                    val rows = context.contentResolver.delete(uri, null, null)
                    if (rows == 0) DocumentFile.fromSingleUri(context, uri)?.delete()
                }
            }
            return true
        }
        return false
    }

    private fun copyDirectoryRecursive(src: File, dest: File, touchedPaths: MutableList<String>): Boolean {
        if (!dest.exists() && !dest.mkdirs()) return false
        val children = src.listFiles() ?: return true
        var ok = true
        for (child in children) {
            val target = File(dest, child.name)
            if (child.isDirectory) {
                if (!copyDirectoryRecursive(child, target, touchedPaths)) ok = false
            } else if (child.isFile) {
                if (!copyFileStream(child, target, touchedPaths)) ok = false
            }
        }
        return ok
    }

    private fun copyFileStream(src: File, dest: File, touchedPaths: MutableList<String>): Boolean {
        return runCatching {
            FileInputStream(src).use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            }
            touchedPaths.add(dest.absolutePath)
            true
        }.getOrDefault(false)
    }

    private fun resolveRealFile(uri: Uri, item: MediaItemModel): File? {
        if (uri.scheme == "file") {
            uri.path?.takeIf { it.isNotBlank() }?.let { return File(it) }
        }
        if (uri.scheme == "content") {
            val dataPath = runCatching {
                @Suppress("DEPRECATION")
                context.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DATA), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }.getOrNull()
            if (!dataPath.isNullOrBlank()) {
                return File(dataPath)
            }
        }
        val guessed = File(item.folderPath)
        if (guessed.exists() && guessed.isDirectory && item.fileExtension.isNotBlank()) {
            val candidate = File(guessed, "${item.title}.${item.fileExtension.lowercase()}")
            if (candidate.exists()) return candidate
        }
        return null
    }

    private fun uniqueFile(dir: File, name: String, isDir: Boolean): File {
        var candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val base = if (isDir || !name.contains('.')) name else name.substringBeforeLast('.')
        val ext = if (isDir || !name.contains('.')) "" else "." + name.substringAfterLast('.')
        var idx = 1
        while (candidate.exists()) {
            candidate = File(dir, "$base ($idx)$ext")
            idx++
        }
        return candidate
    }

    private fun notifyMediaScanner(paths: List<String>) {
        runCatching {
            MediaScannerConnection.scanFile(
                context,
                paths.distinct().toTypedArray(),
                null,
                null
            )
        }
    }
}
