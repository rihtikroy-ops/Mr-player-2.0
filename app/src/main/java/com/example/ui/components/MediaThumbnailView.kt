package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.MediaItemModel
import com.example.model.MediaKind
import com.example.ui.theme.LocalPrismTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.util.Collections

private object MediaThumbnailCache {
    private val cacheSizeKb = 24 * 1024 // ~24 MB crisp HDR thumbnail cache
    private val cache = object : LruCache<String, Bitmap>(cacheSizeKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }
    private val failedKeys: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())
    private val decodeSemaphore = Semaphore(4)

    fun get(key: String): Bitmap? = cache.get(key)
    fun isFailed(key: String): Boolean = key in failedKeys

    suspend fun load(context: Context, item: MediaItemModel): Bitmap? {
        val key = item.uriString
        if (item.isStream || key.startsWith("http://") || key.startsWith("https://")) {
            return null
        }
        cache.get(key)?.let { return it }
        if (failedKeys.contains(key)) return null

        return decodeSemaphore.withPermit {
            cache.get(key)?.let { return@withPermit it }
            if (failedKeys.contains(key)) return@withPermit null
            val bitmap = withContext(Dispatchers.IO) {
                runCatching { decodeThumbnail(context, item) }.getOrNull()
            }
            if (bitmap != null) {
                cache.put(key, bitmap)
            } else {
                failedKeys.add(key)
            }
            bitmap
        }
    }

    private fun decodeThumbnail(context: Context, item: MediaItemModel): Bitmap? {
        val uri = Uri.parse(item.uriString)
        // 1. Android 10+ system fast thumbnail cache (works for MediaStore video & album art!)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.scheme == "content") {
            val size = if (item.kind == MediaKind.VIDEO) Size(360, 240) else Size(260, 260)
            val sysThumb = runCatching { context.contentResolver.loadThumbnail(uri, size, null) }.getOrNull()
            if (sysThumb != null) return sysThumb
        }

        // 2. Fallback via MediaMetadataRetriever for file://, SAF, .dot hidden files, and embedded MP3/M4A art
        val retriever = MediaMetadataRetriever()
        return try {
            if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
                retriever.setDataSource(uri.path)
            } else {
                retriever.setDataSource(context, uri)
            }
            if (item.kind == MediaKind.AUDIO) {
                val artBytes = retriever.embeddedPicture ?: return null
                decodeScaledBytes(artBytes, 260, 260)
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    retriever.getScaledFrameAtTime(
                        1_000_000L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        360,
                        240
                    ) ?: retriever.getScaledFrameAtTime(
                        0L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        360,
                        240
                    ) ?: retriever.getScaledFrameAtTime(
                        -1L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        360,
                        240
                    )
                } else {
                    val raw = retriever.getFrameAtTime(1_000_000L)
                        ?: retriever.getFrameAtTime(0L)
                        ?: retriever.frameAtTime
                        ?: return null
                    scaleBitmap(raw, 360, 240)
                }
            }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun decodeScaledBytes(bytes: ByteArray, reqW: Int, reqH: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / sample > reqW * 2 || bounds.outHeight / sample > reqH * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    private fun scaleBitmap(src: Bitmap, maxW: Int, maxH: Int): Bitmap {
        val ratio = minOf(maxW.toFloat() / src.width.coerceAtLeast(1), maxH.toFloat() / src.height.coerceAtLeast(1))
        if (ratio >= 1f) return src
        val scaled = Bitmap.createScaledBitmap(
            src,
            (src.width * ratio).toInt().coerceAtLeast(1),
            (src.height * ratio).toInt().coerceAtLeast(1),
            true
        )
        if (scaled != src) src.recycle()
        return scaled
    }
}

@Composable
fun MediaThumbnail(
    item: MediaItemModel,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp
) {
    val context = LocalContext.current
    val theme = LocalPrismTheme.current
    var bitmap by remember(item.uriString) {
        mutableStateOf(MediaThumbnailCache.get(item.uriString))
    }

    LaunchedEffect(item.uriString) {
        if (bitmap == null && !MediaThumbnailCache.isFailed(item.uriString)) {
            bitmap = MediaThumbnailCache.load(context, item)
        }
    }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(theme.primary.copy(alpha = 0.28f), theme.secondary.copy(alpha = 0.22f))
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = if (item.kind == MediaKind.VIDEO) Icons.Rounded.Movie else Icons.Rounded.MusicNote,
                contentDescription = item.kind.name,
                tint = theme.primary,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
