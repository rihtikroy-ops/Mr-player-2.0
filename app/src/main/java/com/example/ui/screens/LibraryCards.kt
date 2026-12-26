package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LibraryDisplayOptions
import com.example.model.MediaFolder
import com.example.model.MediaItemModel
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.PrismFolderIcon
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.components.formatDateLabel
import com.example.ui.components.formatDisplayPath
import com.example.ui.components.formatDuration
import com.example.ui.components.formatFileSize
import com.example.ui.components.formatRelativeOpened
import com.example.ui.theme.LocalPrismTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FolderListCard(
    folder: MediaFolder,
    display: LibraryDisplayOptions,
    compact: Boolean,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)?
) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(
        onClick = onClick,
        onLongClick = onLongClick,
        isSelected = isSelected,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("folder_card_${folder.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 12.dp else 14.dp, vertical = if (compact) 10.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PrismFolderIcon(isHidden = folder.isHidden, size = if (compact) 40.dp else 50.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PrismText(
                            text = folder.name,
                            style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (display.showNewBadge && folder.isNewlyCreated) {
                            TinyBadge(label = "NEW", color = theme.primary)
                        }
                        if (folder.isHidden) {
                            TinyBadge(label = "HIDDEN", color = theme.accent)
                        }
                    }

                    val primaryParts = buildList {
                        if (display.showFileCount) {
                            add("${folder.fileCount} files (${folder.videoCount}V • ${folder.audioCount}A)")
                        }
                        if (display.showSize && folder.totalSizeBytes > 0L) {
                            add(formatFileSize(folder.totalSizeBytes))
                        }
                    }
                    if (primaryParts.isNotEmpty()) {
                        Text(
                            text = primaryParts.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (selectionMode) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) theme.primary else theme.textSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                } else if (onRemove != null) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove folder",
                            tint = theme.textSecondary
                        )
                    }
                }
            }

            if (!compact) {
                val metaChips = buildList {
                    if (display.showFileTypes && folder.fileTypesSummary.isNotBlank()) {
                        add(folder.fileTypesSummary)
                    }
                    if (display.showCreatedDate && folder.latestCreatedMs > 0L) {
                        add("Created ${formatDateLabel(folder.latestCreatedMs)}")
                    }
                    if (display.showLastOpened && folder.lastOpenedMs > 0L) {
                        add("Opened ${formatRelativeOpened(folder.lastOpenedMs)}")
                    }
                }
                if (metaChips.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        metaChips.forEach { text ->
                            MetaPill(text)
                        }
                    }
                }
            }

            if (display.showPath) {
                PathLine(folder.path)
            }
        }
    }
}

@Composable
fun FolderGridCard(
    folder: MediaFolder,
    display: LibraryDisplayOptions,
    compactGrid: Boolean,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(
        onClick = onClick,
        onLongClick = onLongClick,
        isSelected = isSelected,
        modifier = modifier.testTag("folder_grid_${folder.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compactGrid) 10.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                PrismFolderIcon(isHidden = folder.isHidden, size = if (compactGrid) 46.dp else 56.dp)
                if (selectionMode) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) theme.primary else theme.textSecondary,
                        modifier = Modifier.align(Alignment.TopStart).size(22.dp)
                    )
                }
                if (display.showNewBadge && folder.isNewlyCreated) {
                    Box(modifier = Modifier.align(Alignment.TopEnd)) {
                        TinyBadge("NEW", theme.primary)
                    }
                } else if (folder.isHidden) {
                    Box(modifier = Modifier.align(Alignment.TopEnd)) {
                        TinyBadge("DOT", theme.accent)
                    }
                }
            }
            PrismText(
                text = folder.name,
                style = if (compactGrid) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                maxLines = 1
            )
            val summary = buildList {
                if (display.showFileCount) add("${folder.fileCount}")
                if (display.showSize && folder.totalSizeBytes > 0L) add(formatFileSize(folder.totalSizeBytes))
            }.joinToString(" • ")
            if (summary.isNotBlank()) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!compactGrid && display.showFileTypes && folder.fileTypesSummary.isNotBlank()) {
                Text(
                    text = folder.fileTypesSummary,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = theme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!compactGrid && display.showLastOpened && folder.lastOpenedMs > 0L) {
                Text(
                    text = "Opened ${formatRelativeOpened(folder.lastOpenedMs)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = theme.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!compactGrid && display.showPath) {
                Text(
                    text = formatDisplayPath(folder.path),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    color = theme.textSecondary.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaListCard(
    item: MediaItemModel,
    display: LibraryDisplayOptions,
    compact: Boolean,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    resumePosMs: Long = 0L,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(
        onClick = onClick,
        onLongClick = onLongClick,
        isSelected = isSelected,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("media_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = if (compact) 8.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = if (compact) 62.dp else 82.dp, height = if (compact) 42.dp else 54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, theme.borderColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    MediaThumbnail(
                        item = item,
                        iconSize = if (compact) 18.dp else 24.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (item.durationMs > 0L) {
                        Text(
                            text = formatDuration(item.durationMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(3.dp)
                                .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                    if (display.showNewBadge && item.isNewlyCreated) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(3.dp)
                        ) {
                            TinyBadge("NEW", theme.primary)
                        }
                    }
                    // F11: Thin watch progress bar along bottom edge of thumbnail
                    if (resumePosMs > 5_000L && item.durationMs > 0L) {
                        val frac = (resumePosMs.toFloat() / item.durationMs).coerceIn(0.03f, 0.99f)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(Color(0x88000000))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .height(3.dp)
                                    .background(theme.primary)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    PrismText(
                        text = item.title,
                        style = if (compact) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        else MaterialTheme.typography.titleSmall,
                        maxLines = if (compact) 1 else 2
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val quickInfo = buildList {
                            if (display.showFileTypes && item.fileExtension.isNotBlank()) add(item.fileExtension)
                            if (item.resolutionLabel.isNotBlank()) add(item.resolutionLabel)
                            if (display.showSize && item.sizeBytes > 0L) add(formatFileSize(item.sizeBytes))
                        }.joinToString(" • ")
                        if (quickInfo.isNotBlank()) {
                            Text(
                                text = quickInfo,
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (item.isHidden) {
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = "Hidden item",
                                tint = theme.accent,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                if (selectionMode) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) theme.primary else theme.textSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Play ${item.title}",
                        tint = theme.primary,
                        modifier = Modifier.size(if (compact) 22.dp else 26.dp)
                    )
                }
            }

            if (!compact) {
                val metaChips = buildList {
                    if (resumePosMs > 5_000L) {
                        add("Resume ${formatDuration(resumePosMs)}")
                    }
                    if (display.showCreatedDate && item.bestTimestampMs > 0L) {
                        add("Created ${formatDateLabel(item.bestTimestampMs)}")
                    }
                    if (display.showLastOpened && item.lastOpenedMs > 0L) {
                        add("Opened ${formatRelativeOpened(item.lastOpenedMs)}")
                    }
                }
                if (metaChips.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        metaChips.forEach { MetaPill(it) }
                    }
                }
            }

            if (display.showPath) {
                PathLine(item.folderPath)
            }
        }
    }
}

@Composable
fun MediaGridCard(
    item: MediaItemModel,
    display: LibraryDisplayOptions,
    compactGrid: Boolean,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(
        onClick = onClick,
        onLongClick = onLongClick,
        isSelected = isSelected,
        modifier = modifier.testTag("media_grid_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            ) {
                MediaThumbnail(
                    item = item,
                    iconSize = if (compactGrid) 22.dp else 28.dp,
                    modifier = Modifier.fillMaxSize()
                )
                if (item.durationMs > 0L) {
                    Text(
                        text = formatDuration(item.durationMs),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
                if (selectionMode) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) theme.primary else Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .size(22.dp)
                    )
                } else if (display.showNewBadge && item.isNewlyCreated) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                    ) {
                        TinyBadge("NEW", theme.primary)
                    }
                }
                if (item.isHidden) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = "Hidden",
                        tint = theme.accent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(14.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(if (compactGrid) 7.dp else 9.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                PrismText(
                    text = item.title,
                    style = if (compactGrid) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                    maxLines = if (compactGrid) 1 else 2
                )
                val info = buildList {
                    if (display.showFileTypes && item.fileExtension.isNotBlank()) add(item.fileExtension)
                    if (display.showSize && item.sizeBytes > 0L) add(formatFileSize(item.sizeBytes))
                }.joinToString(" • ")
                if (info.isNotBlank()) {
                    Text(
                        text = info,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = theme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!compactGrid && display.showLastOpened && item.lastOpenedMs > 0L) {
                    Text(
                        text = "Opened ${formatRelativeOpened(item.lastOpenedMs)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = theme.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!compactGrid && display.showPath) {
                    Text(
                        text = formatDisplayPath(item.folderPath),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                        color = theme.textSecondary.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TinyBadge(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.20f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            ),
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun MetaPill(text: String) {
    val theme = LocalPrismTheme.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (theme.isLightSurface) Color.Black.copy(alpha = 0.06f)
                else Color.White.copy(alpha = 0.09f)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = theme.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PathLine(rawPath: String) {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            Icons.Rounded.FolderCopy,
            contentDescription = null,
            tint = theme.textSecondary.copy(alpha = 0.75f),
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = formatDisplayPath(rawPath),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            ),
            color = theme.textSecondary.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
