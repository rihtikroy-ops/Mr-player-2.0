package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalPrismTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * F1: Lightweight LRU-cached video frame extractor for seekbar hover thumbnail preview.
 * Buckets timestamps into 1-second slots so scrubbing stays 120/144fps silky smooth!
 */
object SeekFramePreviewCache {
    private val cache = object : LruCache<String, Bitmap>(36) {}

    suspend fun getFrame(context: Context, uriString: String, positionMs: Long): Bitmap? {
        if (uriString.isBlank() || uriString.startsWith("http")) return null
        val bucketSec = (positionMs / 1000L).coerceAtLeast(0L)
        val key = "$uriString#$bucketSec"
        cache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            runCatching {
                val uri = Uri.parse(uriString)
                if (uri.scheme == "content" || uri.scheme == "file") {
                    retriever.setDataSource(context, uri)
                } else {
                    retriever.setDataSource(uriString)
                }
                val raw = retriever.getFrameAtTime(
                    bucketSec * 1_000_000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                ) ?: return@runCatching null
                val scaled = Bitmap.createScaledBitmap(raw, 224, 126, true)
                if (scaled != raw) raw.recycle()
                cache.put(key, scaled)
                scaled
            }.getOrNull().also {
                runCatching { retriever.release() }
            }
        }
    }
}

/**
 * F1: Floating thumbnail card shown right above the seekbar while dragging/scrubbing a video.
 */
@Composable
fun SeekbarFramePreviewCard(
    visible: Boolean,
    uriString: String?,
    previewMs: Long,
    isVideo: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val theme = LocalPrismTheme.current
    var frame by remember(uriString) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(visible, uriString, previewMs / 1000L) {
        if (visible && isVideo && !uriString.isNullOrBlank()) {
            SeekFramePreviewCache.getFrame(context, uriString, previewMs)?.let {
                frame = it
            }
        }
    }

    AnimatedVisibility(
        visible = visible && isVideo && !uriString.isNullOrBlank(),
        enter = fadeIn() + scaleIn(initialScale = 0.85f),
        exit = fadeOut() + scaleOut(targetScale = 0.88f),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xD9070B14))
                .border(1.4.dp, theme.primary.copy(alpha = 0.82f), RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(78.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF101828)),
                contentAlignment = Alignment.Center
            ) {
                val bmp = frame
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Frame preview at ${formatDuration(previewMs)}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = theme.primary.copy(alpha = 0.7f)
                    )
                }
            }
            Text(
                text = formatDuration(previewMs),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = theme.primary,
                modifier = Modifier.padding(top = 3.dp, bottom = 1.dp)
            )
        }
    }
}
