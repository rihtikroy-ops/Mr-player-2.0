package com.example.data

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import com.example.model.MediaFolder
import com.example.model.MediaItemModel
import com.example.model.MediaKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MediaScannerRepository(private val context: Context) {

    private val cacheFile: File get() = File(context.cacheDir, "mrplayer_library_cache.json")

    suspend fun loadCachedFolders(showHiddenFolders: Boolean): List<MediaFolder> = withContext(Dispatchers.IO) {
        runCatching {
            if (!cacheFile.exists()) return@withContext emptyList()
            val arr = JSONArray(cacheFile.readText())
            val out = mutableListOf<MediaFolder>()
            for (i in 0 until arr.length()) {
                val fo = arr.getJSONObject(i)
                val isHidden = fo.optBoolean("h", false)
                if (isHidden && !showHiddenFolders) continue
                val itemsArr = fo.optJSONArray("items") ?: JSONArray()
                val items = mutableListOf<MediaItemModel>()
                for (j in 0 until itemsArr.length()) {
                    val io = itemsArr.getJSONObject(j)
                    val ih = io.optBoolean("h", false)
                    if (ih && !showHiddenFolders) continue
                    items.add(
                        MediaItemModel(
                            id = io.getString("id"),
                            title = io.getString("t"),
                            uriString = io.getString("u"),
                            folderName = io.getString("fn"),
                            folderPath = io.getString("fp"),
                            isHidden = ih,
                            kind = if (io.optString("k") == "A") MediaKind.AUDIO else MediaKind.VIDEO,
                            sizeBytes = io.optLong("sz", 0L),
                            durationMs = io.optLong("d", 0L),
                            resolutionLabel = io.optString("r", ""),
                            isStream = io.optBoolean("st", false),
                            fileExtension = io.optString("ex", ""),
                            dateAddedMs = io.optLong("da", 0L),
                            dateModifiedMs = io.optLong("dm", 0L),
                            lastOpenedMs = io.optLong("lo", 0L)
                        )
                    )
                }
                if (items.isNotEmpty()) {
                    out.add(
                        MediaFolder(
                            path = fo.getString("p"),
                            name = fo.getString("n"),
                            isHidden = isHidden,
                            treeUriString = fo.optString("tu").takeIf { it.isNotBlank() },
                            items = items,
                            lastOpenedMs = fo.optLong("lo", 0L)
                        )
                    )
                }
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun saveCachedFolders(folders: List<MediaFolder>) {
        runCatching {
            val arr = JSONArray()
            folders.forEach { f ->
                val itemsArr = JSONArray()
                f.items.forEach { m ->
                    itemsArr.put(
                        JSONObject().apply {
                            put("id", m.id)
                            put("t", m.title)
                            put("u", m.uriString)
                            put("fn", m.folderName)
                            put("fp", m.folderPath)
                            put("h", m.isHidden)
                            put("k", if (m.kind == MediaKind.AUDIO) "A" else "V")
                            put("sz", m.sizeBytes)
                            put("d", m.durationMs)
                            put("r", m.resolutionLabel)
                            put("st", m.isStream)
                            put("ex", m.fileExtension)
                            put("da", m.dateAddedMs)
                            put("dm", m.dateModifiedMs)
                            put("lo", m.lastOpenedMs)
                        }
                    )
                }
                arr.put(
                    JSONObject().apply {
                        put("p", f.path)
                        put("n", f.name)
                        put("h", f.isHidden)
                        put("tu", f.treeUriString ?: "")
                        put("lo", f.lastOpenedMs)
                        put("items", itemsArr)
                    }
                )
            }
            cacheFile.writeText(arr.toString())
        }
    }

    /**
     * Ultra-fast Phase 1 scan: queries indexed MediaStore Video + Audio + saved streams only (~80ms)
     * so the Library renders immediately before the deep .dot / SD card scan completes.
     */
    suspend fun scanQuickFolders(
        savedStreams: Set<String>,
        showHiddenFolders: Boolean
    ): List<MediaFolder> = withContext(Dispatchers.IO) {
        val grouped = linkedMapOf<String, MutableList<MediaItemModel>>()
        val folderNames = mutableMapOf<String, String>()
        val hiddenFlags = mutableMapOf<String, Boolean>()
        val seenKeys = hashSetOf<String>()

        fun canonicalizeKey(raw: String): String {
            var k = raw.trim().replace('\\', '/').lowercase()
            if (k.startsWith("file://")) k = k.removePrefix("file://")
            if (k.startsWith("/sdcard/")) k = "/storage/emulated/0/" + k.removePrefix("/sdcard/")
            return k
        }

        fun addItem(folderKey: String, name: String, isHidden: Boolean, item: MediaItemModel, dedupKey: String) {
            if (isHidden && !showHiddenFolders) return
            if (!seenKeys.add(canonicalizeKey(dedupKey))) return
            val normFolder = canonicalizeKey(folderKey)
            val key = grouped.keys.firstOrNull { canonicalizeKey(it) == normFolder } ?: folderKey
            grouped.getOrPut(key) { mutableListOf() }.add(item)
            folderNames[key] = name
            hiddenFlags[key] = (hiddenFlags[key] ?: false) || isHidden
        }

        scanMediaStoreVideos(showHiddenFolders) { fp, fn, h, item, dk -> addItem(fp, fn, h, item, dk) }
        scanMediaStoreAudio(showHiddenFolders) { fp, fn, h, item, dk -> addItem(fp, fn, h, item, dk) }

        if (savedStreams.isNotEmpty()) {
            savedStreams.forEach { entry ->
                val parts = entry.split("|", limit = 2)
                if (parts.size != 2 || parts[1].isBlank()) return@forEach
                val url = parts[1]
                val isAudio = audioExtensions.any { url.lowercase().endsWith(".$it") }
                val item = MediaItemModel(
                    id = "stream_${url.hashCode()}",
                    title = parts[0].ifBlank { url.substringAfterLast('/') },
                    uriString = url,
                    folderName = "My Streams",
                    folderPath = "streams://saved",
                    isHidden = false,
                    kind = if (isAudio) MediaKind.AUDIO else MediaKind.VIDEO,
                    resolutionLabel = "Stream",
                    isStream = true
                )
                addItem("streams://saved", "My Streams", false, item, "stream:$url")
            }
        }

        grouped.map { (path, items) ->
            MediaFolder(
                path = path,
                name = folderNames[path] ?: path.substringAfterLast('/'),
                isHidden = hiddenFlags[path] ?: false,
                treeUriString = null,
                items = items.sortedBy { it.title.lowercase() }
            )
        }.sortedWith(compareByDescending<MediaFolder> { it.isHidden }.thenBy { it.name.lowercase() })
    }

    private val videoExtensions = setOf(
        "mp4", "mkv", "mov", "avi", "webm", "flv", "wmv", "m4v", "3gp", "3gpp",
        "ts", "mts", "m2ts", "m2t", "tp", "trp", "m3u8", "mpd", "mpeg", "mpg",
        "divx", "vob", "ogv", "asf", "rm", "rmvb", "f4v", "3g2", "mod", "tod", "mxf"
    )
    private val audioExtensions = setOf(
        "mp3", "m4a", "m4b", "m4p", "aac", "aac3", "adts", "ac3", "eac3", "ec3",
        "ac4", "dts", "dtshd", "mka", "mlp", "thd", "truehd", "flac", "alac",
        "wav", "aiff", "aif", "ape", "wv", "tta", "caf", "ogg", "oga", "spx",
        "opus", "wma", "amr", "mid", "mp2", "mpa", "weba"
    )

    /**
     * Full automatic background device scan:
     * 1. Queries MediaStore.Video & MediaStore.Audio for all gallery/download/WhatsApp/camera media.
     * 2. Walks accessible public storage roots (including dot-prefixed hidden folders like .secret / .nomedia).
     * 3. Scans any user-added SAF folder trees & app-scoped storage.
     * 4. Merges & deduplicates cleanly while respecting the showHiddenFolders setting (ON by default).
     */
    suspend fun scanAllFolders(
        savedTreeUris: Set<String>,
        savedStreams: Set<String>,
        showHiddenFolders: Boolean
    ): List<MediaFolder> = withContext(Dispatchers.IO) {
        val grouped = linkedMapOf<String, MutableList<MediaItemModel>>()
        val folderNames = mutableMapOf<String, String>()
        val hiddenFlags = mutableMapOf<String, Boolean>()
        val treeUrisByFolder = mutableMapOf<String, String?>()
        val seenKeys = hashSetOf<String>()

        fun canonicalizeKey(raw: String): String {
            var k = raw.trim().replace('\\', '/').lowercase()
            if (k.startsWith("file://")) k = k.removePrefix("file://")
            if (k.startsWith("/sdcard/")) k = "/storage/emulated/0/" + k.removePrefix("/sdcard/")
            return k
        }

        fun addItem(folderKey: String, name: String, isHidden: Boolean, treeUri: String?, item: MediaItemModel, dedupKey: String) {
            if (isHidden && !showHiddenFolders) return
            val normalizedDedup = canonicalizeKey(dedupKey)
            if (!seenKeys.add(normalizedDedup)) return
            val normalizedFolderKey = canonicalizeKey(folderKey)
            val displayFolderKey = grouped.keys.firstOrNull { canonicalizeKey(it) == normalizedFolderKey } ?: folderKey
            grouped.getOrPut(displayFolderKey) { mutableListOf() }.add(item)
            folderNames[displayFolderKey] = name
            hiddenFlags[displayFolderKey] = (hiddenFlags[displayFolderKey] ?: false) || isHidden
            if (treeUri != null) treeUrisByFolder[displayFolderKey] = treeUri
        }

        // 1. MediaStore VIDEO (phone Gallery, Camera, Downloads, WhatsApp, Movies, Telegram, etc.)
        scanMediaStoreVideos(showHiddenFolders) { folderPath, folderName, isHidden, item, dedupKey ->
            addItem(folderPath, folderName, isHidden, null, item, dedupKey)
        }

        // 2. MediaStore AUDIO (Music, Recordings, Downloads, WhatsApp Audio, etc.)
        scanMediaStoreAudio(showHiddenFolders) { folderPath, folderName, isHidden, item, dedupKey ->
            addItem(folderPath, folderName, isHidden, null, item, dedupKey)
        }

        // 2b. MediaStore.Files pass catches media files indexed with MEDIA_TYPE_NONE inside .dot / .nomedia folders
        if (showHiddenFolders) {
            scanMediaStoreFilesForHidden { folderPath, folderName, isHidden, item, dedupKey ->
                addItem(folderPath, folderName, isHidden, null, item, dedupKey)
            }
        }

        // 3. Direct filesystem scan for dot-prefixed hidden folders, Android/media & .nomedia folders
        scanAccessibleFilesystemRoots(showHiddenFolders) { folderPath, folderName, isHidden, item, dedupKey ->
            addItem(folderPath, folderName, isHidden, null, item, dedupKey)
        }

        // 4. User-picked SAF folder trees (persisted across restarts)
        savedTreeUris.forEach { uriString ->
            runCatching {
                val treeUri = Uri.parse(uriString)
                val rootDoc = DocumentFile.fromTreeUri(context, treeUri)
                if (rootDoc != null && rootDoc.exists() && rootDoc.isDirectory) {
                    val discovered = mutableMapOf<String, MutableList<MediaItemModel>>()
                    val flags = mutableMapOf<String, Boolean>()
                    scanDocumentTree(
                        doc = rootDoc,
                        currentPath = rootDoc.name ?: "Picked Folder",
                        currentFolderName = rootDoc.name ?: "Picked Folder",
                        insideHidden = (rootDoc.name ?: "").startsWith("."),
                        showHiddenFolders = showHiddenFolders,
                        outItems = discovered,
                        hiddenFlags = flags,
                        depth = 0
                    )
                    discovered.forEach { (folderPath, items) ->
                        val isHidden = flags[folderPath] ?: false
                        val fname = folderPath.substringAfterLast('/')
                        items.forEach { item ->
                            addItem(folderPath, fname, isHidden, uriString, item, "saf:${item.uriString}")
                        }
                    }
                }
            }
        }

        // 5. App-scoped storage directories
        listOfNotNull(context.filesDir, context.getExternalFilesDir(null)).forEach { root ->
            runCatching {
                root.walkTopDown().maxDepth(4).filter { it.isFile }.forEach { file ->
                    val kind = classifyExtension(file.name) ?: return@forEach
                    val parent = file.parentFile ?: return@forEach
                    val relPath = runCatching { parent.relativeTo(root).path }.getOrDefault(parent.name)
                    val isHidden = relPath.split('/').any { it.startsWith(".") } || file.name.startsWith(".")
                    if (isHidden && !showHiddenFolders) return@forEach
                    val modMs = file.lastModified().coerceAtLeast(0L)
                    val item = MediaItemModel(
                        id = "file_${file.absolutePath.hashCode()}",
                        title = file.nameWithoutExtension.ifBlank { file.name },
                        uriString = Uri.fromFile(file).toString(),
                        folderName = parent.name,
                        folderPath = parent.absolutePath,
                        isHidden = isHidden,
                        kind = kind,
                        sizeBytes = file.length(),
                        durationMs = 0L,
                        fileExtension = file.extension.uppercase(),
                        dateAddedMs = modMs,
                        dateModifiedMs = modMs
                    )
                    addItem(
                        folderKey = parent.absolutePath,
                        name = parent.name,
                        isHidden = isHidden,
                        treeUri = null,
                        item = item,
                        dedupKey = file.absolutePath.lowercase()
                    )
                }
            }
        }

        // 6. User-saved network streams
        if (savedStreams.isNotEmpty()) {
            savedStreams.forEach { entry ->
                val parts = entry.split("|", limit = 2)
                if (parts.size != 2 || parts[1].isBlank()) return@forEach
                val url = parts[1]
                val isAudio = audioExtensions.any { url.lowercase().endsWith(".$it") }
                val item = MediaItemModel(
                    id = "stream_${url.hashCode()}",
                    title = parts[0].ifBlank { url.substringAfterLast('/') },
                    uriString = url,
                    folderName = "My Streams",
                    folderPath = "streams://saved",
                    isHidden = false,
                    kind = if (isAudio) MediaKind.AUDIO else MediaKind.VIDEO,
                    resolutionLabel = "Stream",
                    isStream = true
                )
                addItem("streams://saved", "My Streams", false, null, item, "stream:$url")
            }
        }

        val result = grouped.map { (path, items) ->
            MediaFolder(
                path = path,
                name = folderNames[path] ?: path.substringAfterLast('/'),
                isHidden = hiddenFlags[path] ?: false,
                treeUriString = treeUrisByFolder[path],
                items = items.sortedBy { it.title.lowercase() }
            )
        }.sortedWith(compareByDescending<MediaFolder> { it.isHidden }.thenBy { it.name.lowercase() })
        saveCachedFolders(result)
        result
    }

    private fun scanMediaStoreVideos(
        showHiddenFolders: Boolean,
        onFound: (folderPath: String, folderName: String, isHidden: Boolean, item: MediaItemModel, dedupKey: String) -> Unit
    ) {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }
        val projection = buildList {
            add(MediaStore.Video.Media._ID)
            add(MediaStore.Video.Media.DISPLAY_NAME)
            add(MediaStore.Video.Media.TITLE)
            add(MediaStore.Video.Media.DURATION)
            add(MediaStore.Video.Media.SIZE)
            add(MediaStore.Video.Media.WIDTH)
            add(MediaStore.Video.Media.HEIGHT)
            add(MediaStore.Video.Media.DATE_ADDED)
            add(MediaStore.Video.Media.DATE_MODIFIED)
            @Suppress("DEPRECATION")
            add(MediaStore.Video.Media.DATA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                add(MediaStore.Video.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                "${MediaStore.Video.Media.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME)
                val titleCol = cursor.getColumnIndex(MediaStore.Video.Media.TITLE)
                val durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE)
                val hCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)
                val addedCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
                val modCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_MODIFIED)
                @Suppress("DEPRECATION")
                val dataCol = cursor.getColumnIndex(MediaStore.Video.Media.DATA)
                val bucketCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                } else -1
                val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Video.Media.RELATIVE_PATH)
                } else -1

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol) ?: "Video" else "Video"
                    val title = if (titleCol >= 0) cursor.getString(titleCol)?.takeIf { it.isNotBlank() } else null
                    val dur = if (durCol >= 0) cursor.getLong(durCol).coerceAtLeast(0L) else 0L
                    val size = if (sizeCol >= 0) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                    val height = if (hCol >= 0) cursor.getInt(hCol) else 0
                    val addedMs = if (addedCol >= 0) cursor.getLong(addedCol).coerceAtLeast(0L) * 1000L else 0L
                    val modMs = if (modCol >= 0) cursor.getLong(modCol).coerceAtLeast(0L) * 1000L else 0L
                    val rawPath = if (dataCol >= 0) cursor.getString(dataCol) else null
                    val relPath = if (relCol >= 0) cursor.getString(relCol) else null
                    val bucket = if (bucketCol >= 0) cursor.getString(bucketCol) else null

                    val parentPath = rawPath?.let { File(it).parent }
                        ?: relPath?.trimEnd('/')
                        ?: bucket
                        ?: "Videos"
                    val folderName = bucket?.takeIf { it.isNotBlank() }
                        ?: parentPath.substringAfterLast('/').ifBlank { "Videos" }
                    val isHidden = parentPath.split('/').any { it.startsWith(".") } || displayName.startsWith(".")
                    if (isHidden && !showHiddenFolders) continue

                    val contentUri = ContentUris.withAppendedId(collection, id)
                    val resLabel = when {
                        height >= 2160 -> "4K"
                        height >= 1440 -> "2K"
                        height >= 1080 -> "1080p"
                        height >= 720 -> "720p"
                        height > 0 -> "${height}p"
                        else -> ""
                    }
                    val item = MediaItemModel(
                        id = "msv_$id",
                        title = title ?: displayName.substringBeforeLast('.').ifBlank { displayName },
                        uriString = contentUri.toString(),
                        folderName = folderName,
                        folderPath = parentPath,
                        isHidden = isHidden,
                        kind = MediaKind.VIDEO,
                        sizeBytes = size,
                        durationMs = dur,
                        resolutionLabel = resLabel,
                        fileExtension = displayName.substringAfterLast('.', "").uppercase(),
                        dateAddedMs = addedMs,
                        dateModifiedMs = modMs
                    )
                    val dedup = rawPath?.lowercase() ?: contentUri.toString()
                    onFound(parentPath, folderName, isHidden, item, dedup)
                }
            }
        }
    }

    private fun scanMediaStoreAudio(
        showHiddenFolders: Boolean,
        onFound: (folderPath: String, folderName: String, isHidden: Boolean, item: MediaItemModel, dedupKey: String) -> Unit
    ) {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projection = buildList {
            add(MediaStore.Audio.Media._ID)
            add(MediaStore.Audio.Media.DISPLAY_NAME)
            add(MediaStore.Audio.Media.TITLE)
            add(MediaStore.Audio.Media.DURATION)
            add(MediaStore.Audio.Media.SIZE)
            add(MediaStore.Audio.Media.DATE_ADDED)
            add(MediaStore.Audio.Media.DATE_MODIFIED)
            @Suppress("DEPRECATION")
            add(MediaStore.Audio.Media.DATA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Audio.Media.BUCKET_DISPLAY_NAME)
                add(MediaStore.Audio.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                "${MediaStore.Audio.Media.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)
                val addedCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                val modCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_MODIFIED)
                @Suppress("DEPRECATION")
                val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                val bucketCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.BUCKET_DISPLAY_NAME)
                } else -1
                val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                } else -1

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol) ?: "Audio" else "Audio"
                    val title = if (titleCol >= 0) cursor.getString(titleCol)?.takeIf { it.isNotBlank() } else null
                    val dur = if (durCol >= 0) cursor.getLong(durCol).coerceAtLeast(0L) else 0L
                    val size = if (sizeCol >= 0) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                    val addedMs = if (addedCol >= 0) cursor.getLong(addedCol).coerceAtLeast(0L) * 1000L else 0L
                    val modMs = if (modCol >= 0) cursor.getLong(modCol).coerceAtLeast(0L) * 1000L else 0L
                    val rawPath = if (dataCol >= 0) cursor.getString(dataCol) else null
                    val relPath = if (relCol >= 0) cursor.getString(relCol) else null
                    val bucket = if (bucketCol >= 0) cursor.getString(bucketCol) else null

                    val parentPath = rawPath?.let { File(it).parent }
                        ?: relPath?.trimEnd('/')
                        ?: bucket
                        ?: "Music"
                    val folderName = bucket?.takeIf { it.isNotBlank() }
                        ?: parentPath.substringAfterLast('/').ifBlank { "Music" }
                    val isHidden = parentPath.split('/').any { it.startsWith(".") } || displayName.startsWith(".")
                    if (isHidden && !showHiddenFolders) continue

                    val contentUri = ContentUris.withAppendedId(collection, id)
                    val item = MediaItemModel(
                        id = "msa_$id",
                        title = title ?: displayName.substringBeforeLast('.').ifBlank { displayName },
                        uriString = contentUri.toString(),
                        folderName = folderName,
                        folderPath = parentPath,
                        isHidden = isHidden,
                        kind = MediaKind.AUDIO,
                        sizeBytes = size,
                        durationMs = dur,
                        fileExtension = displayName.substringAfterLast('.', "").uppercase(),
                        dateAddedMs = addedMs,
                        dateModifiedMs = modMs
                    )
                    val dedup = rawPath?.lowercase() ?: contentUri.toString()
                    onFound(parentPath, folderName, isHidden, item, dedup)
                }
            }
        }
    }

    private fun scanMediaStoreFilesForHidden(
        onFound: (folderPath: String, folderName: String, isHidden: Boolean, item: MediaItemModel, dedupKey: String) -> Unit
    ) {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Files.getContentUri("external")
        }
        val projection = buildList {
            add(MediaStore.Files.FileColumns._ID)
            add(MediaStore.Files.FileColumns.DISPLAY_NAME)
            add(MediaStore.Files.FileColumns.SIZE)
            add(MediaStore.Files.FileColumns.MIME_TYPE)
            add(MediaStore.Files.FileColumns.DATE_ADDED)
            add(MediaStore.Files.FileColumns.DATE_MODIFIED)
            @Suppress("DEPRECATION")
            add(MediaStore.Files.FileColumns.DATA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Files.FileColumns.RELATIVE_PATH)
                add(MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME)
            }
        }.toTypedArray()

        val hiddenSelection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "${MediaStore.Files.FileColumns.DATA} LIKE '%/.%' OR ${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE '.%' OR ${MediaStore.Files.FileColumns.RELATIVE_PATH} LIKE '%.%'"
        } else {
            "${MediaStore.Files.FileColumns.DATA} LIKE '%/.%' OR ${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE '.%'"
        }

        fun queryWith(selection: String?) = runCatching {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                null,
                "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
                val mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)
                val addedCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATE_ADDED)
                val modCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATE_MODIFIED)
                @Suppress("DEPRECATION")
                val dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)
                val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Files.FileColumns.RELATIVE_PATH)
                } else -1
                val bucketCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME)
                } else -1

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val rawPath = if (dataCol >= 0) cursor.getString(dataCol) else null
                    val displayName = (if (nameCol >= 0) cursor.getString(nameCol) else null)
                        ?.takeIf { it.isNotBlank() }
                        ?: rawPath?.substringAfterLast('/')
                        ?: continue
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol) else null
                    val kind = classifyMimeOrExt(mime, displayName) ?: continue
                    val relPath = if (relCol >= 0) cursor.getString(relCol) else null
                    val bucket = if (bucketCol >= 0) cursor.getString(bucketCol) else null
                    val addedMs = if (addedCol >= 0) cursor.getLong(addedCol).coerceAtLeast(0L) * 1000L else 0L
                    val modMs = if (modCol >= 0) cursor.getLong(modCol).coerceAtLeast(0L) * 1000L else 0L
                    val parentPath = rawPath?.let { File(it).parent }
                        ?: relPath?.trimEnd('/')
                        ?: bucket
                        ?: ".hidden"
                    val isHidden = parentPath.split('/').any { it.startsWith(".") } ||
                        displayName.startsWith(".") ||
                        (relPath?.split('/')?.any { it.startsWith(".") } == true)
                    if (!isHidden) continue
                    val folderName = bucket?.takeIf { it.isNotBlank() }
                        ?: parentPath.substringAfterLast('/').ifBlank { ".hidden" }
                    val size = if (sizeCol >= 0) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                    val uri = ContentUris.withAppendedId(collection, id)
                    val item = MediaItemModel(
                        id = "msf_$id",
                        title = displayName.substringBeforeLast('.').ifBlank { displayName },
                        uriString = uri.toString(),
                        folderName = folderName,
                        folderPath = parentPath,
                        isHidden = true,
                        kind = kind,
                        sizeBytes = size,
                        durationMs = 0L,
                        fileExtension = displayName.substringAfterLast('.', "").uppercase(),
                        dateAddedMs = addedMs,
                        dateModifiedMs = modMs
                    )
                    val dedup = rawPath?.lowercase() ?: uri.toString()
                    onFound(parentPath, folderName, true, item, dedup)
                }
            }
        }

        if (queryWith(hiddenSelection).isFailure) {
            queryWith(null)
        }
    }

    private fun scanAccessibleFilesystemRoots(
        showHiddenFolders: Boolean,
        onFound: (folderPath: String, folderName: String, isHidden: Boolean, item: MediaItemModel, dedupKey: String) -> Unit
    ) {
        val extRoot = runCatching { Environment.getExternalStorageDirectory() }.getOrNull() ?: return
        val rootsToWalk = linkedSetOf(
            File(extRoot, "DCIM"),
            File(extRoot, "Movies"),
            File(extRoot, "Music"),
            File(extRoot, "Download"),
            File(extRoot, "Podcasts"),
            File(extRoot, "Audiobooks"),
            File(extRoot, "Recordings"),
            File(extRoot, "Pictures"),
            File(extRoot, "WhatsApp/Media"),
            File(extRoot, "WhatsApp/Media/.Statuses"),
            File(extRoot, "Android/media")
        )
        // Directly probe common dot-prefixed hidden folders that MediaStore ignores
        if (showHiddenFolders) {
            listOf(
                ".hidden", ".secret", ".private", ".vault", ".Statuses", ".nomedia",
                "DCIM/.hidden", "DCIM/.secret", "DCIM/.thumbnails",
                "Movies/.hidden", "Movies/.secret",
                "Music/.hidden", "Music/.secret",
                "Download/.hidden", "Download/.secret",
                "Android/media/com.whatsapp/WhatsApp/Media/.Statuses",
                "Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses",
                "Android/media/org.telegram.messenger/Telegram"
            ).forEach { rel ->
                rootsToWalk.add(File(extRoot, rel))
            }
        }
        // Also probe SD card / secondary storage roots cleanly
        val storageRoots = linkedSetOf(extRoot)
        runCatching {
            context.getExternalFilesDirs(null).forEach { appDir ->
                val path = appDir?.absolutePath ?: return@forEach
                val androidIdx = path.indexOf("/Android/")
                if (androidIdx > 0) {
                    storageRoots.add(File(path.substring(0, androidIdx)))
                }
            }
        }

        storageRoots.forEach { volumeRoot ->
            runCatching {
                volumeRoot.listFiles()?.forEach { child ->
                    if (child.isDirectory && (child.name.startsWith(".") || !child.name.equals("Android", ignoreCase = true))) {
                        if (!child.name.startsWith(".") || showHiddenFolders) {
                            rootsToWalk.add(child)
                        }
                    }
                }
            }
        }

        rootsToWalk.forEach { dir ->
            if (!dir.exists() || !dir.isDirectory || !dir.canRead()) return@forEach
            val relRoot = runCatching { dir.relativeTo(extRoot).path }.getOrDefault(dir.name)
            val isAndroidLocked = relRoot.equals("Android/data", ignoreCase = true) ||
                relRoot.equals("Android/obb", ignoreCase = true) ||
                relRoot.startsWith("Android/data/", ignoreCase = true) ||
                relRoot.startsWith("Android/obb/", ignoreCase = true)
            if (isAndroidLocked) return@forEach
            val rootHidden = relRoot.split('/').any { it.startsWith(".") } || dir.name.startsWith(".")
            if (rootHidden && !showHiddenFolders) return@forEach
            runCatching {
                dir.walkTopDown()
                    .onEnter { sub ->
                        val name = sub.name
                        val subRel = runCatching { sub.relativeTo(extRoot).path }.getOrDefault(name)
                        if (subRel.equals("Android/data", ignoreCase = true) ||
                            subRel.equals("Android/obb", ignoreCase = true)
                        ) return@onEnter false
                        if (name.startsWith(".") && !showHiddenFolders) return@onEnter false
                        true
                    }
                    .maxDepth(8)
                    .filter { it.isFile }
                    .forEach { file ->
                        val kind = classifyExtension(file.name) ?: return@forEach
                        val parent = file.parentFile ?: return@forEach
                        val rel = runCatching { parent.relativeTo(extRoot).path }.getOrDefault(parent.absolutePath)
                        val isHidden = rootHidden ||
                            rel.split('/').any { it.startsWith(".") } ||
                            file.name.startsWith(".") ||
                            File(parent, ".nomedia").exists()
                        if (isHidden && !showHiddenFolders) return@forEach
                        val modMs = file.lastModified().coerceAtLeast(0L)
                        val item = MediaItemModel(
                            id = "fs_${file.absolutePath.hashCode()}",
                            title = file.nameWithoutExtension.ifBlank { file.name },
                            uriString = Uri.fromFile(file).toString(),
                            folderName = parent.name,
                            folderPath = parent.absolutePath,
                            isHidden = isHidden,
                            kind = kind,
                            sizeBytes = file.length(),
                            durationMs = 0L,
                            fileExtension = file.extension.uppercase(),
                            dateAddedMs = modMs,
                            dateModifiedMs = modMs
                        )
                        onFound(parent.absolutePath, parent.name, isHidden, item, file.absolutePath)
                    }
            }
        }
    }

    private fun scanDocumentTree(
        doc: DocumentFile,
        currentPath: String,
        currentFolderName: String,
        insideHidden: Boolean,
        showHiddenFolders: Boolean,
        outItems: MutableMap<String, MutableList<MediaItemModel>>,
        hiddenFlags: MutableMap<String, Boolean>,
        depth: Int
    ) {
        if (depth > 8) return
        val children = runCatching { doc.listFiles() }.getOrNull() ?: return
        for (child in children) {
            val name = child.name ?: continue
            val childHidden = insideHidden || name.startsWith(".")
            if (child.isDirectory) {
                if (!childHidden || showHiddenFolders) {
                    scanDocumentTree(
                        doc = child,
                        currentPath = "$currentPath/$name",
                        currentFolderName = name,
                        insideHidden = childHidden,
                        showHiddenFolders = showHiddenFolders,
                        outItems = outItems,
                        hiddenFlags = hiddenFlags,
                        depth = depth + 1
                    )
                }
            } else if (child.isFile) {
                val kind = classifyMimeOrExt(child.type, name) ?: continue
                if (childHidden && !showHiddenFolders) continue
                val uri = child.uri
                val modMs = child.lastModified().coerceAtLeast(0L)
                val item = MediaItemModel(
                    id = "saf_${uri.toString().hashCode()}",
                    title = name.substringBeforeLast('.').ifBlank { name },
                    uriString = uri.toString(),
                    folderName = currentFolderName,
                    folderPath = currentPath,
                    isHidden = childHidden,
                    kind = kind,
                    sizeBytes = child.length(),
                    durationMs = 0L,
                    fileExtension = name.substringAfterLast('.', "").uppercase(),
                    dateAddedMs = modMs,
                    dateModifiedMs = modMs
                )
                outItems.getOrPut(currentPath) { mutableListOf() }.add(item)
                hiddenFlags[currentPath] = (hiddenFlags[currentPath] ?: false) || childHidden
            }
        }
    }

    fun resolveSingleDocument(uri: Uri): MediaItemModel? {
        var name = uri.lastPathSegment ?: "Media Item"
        var size = 0L
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                    if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
                }
            }
        }
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        val kind = classifyMimeOrExt(mime, name) ?: MediaKind.VIDEO
        return MediaItemModel(
            id = "picked_${uri.toString().hashCode()}",
            title = name.substringBeforeLast('.').ifBlank { name },
            uriString = uri.toString(),
            folderName = "Opened File",
            folderPath = "picked://single",
            isHidden = name.startsWith("."),
            kind = kind,
            sizeBytes = size,
            durationMs = readLocalDuration(uri)
        )
    }

    private fun readLocalDuration(uri: Uri): Long {
        return runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            retriever.release()
            dur
        }.getOrDefault(0L)
    }

    private fun classifyMimeOrExt(mime: String?, name: String): MediaKind? {
        val m = mime?.lowercase()
        if (m != null) {
            if (m.startsWith("video/") || m == "application/x-matroska") return MediaKind.VIDEO
            if (m.startsWith("audio/") ||
                m.contains("ac3") || m.contains("eac3") || m.contains("ac4") ||
                m.contains("aac") || m.contains("dolby") || m.contains("dts")
            ) {
                return MediaKind.AUDIO
            }
        }
        return classifyExtension(name)
    }

    private fun classifyExtension(name: String): MediaKind? {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when {
            ext in videoExtensions -> MediaKind.VIDEO
            ext in audioExtensions -> MediaKind.AUDIO
            else -> null
        }
    }
}
