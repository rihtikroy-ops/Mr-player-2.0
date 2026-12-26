package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewComfy
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LibraryDisplayOptions
import com.example.model.LibraryViewMode
import com.example.ui.components.PrismText
import com.example.ui.theme.LocalPrismTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LibraryViewModeSheet(
    folderViewMode: LibraryViewMode,
    fileViewMode: LibraryViewMode,
    onSelectFolderMode: (LibraryViewMode) -> Unit,
    onSelectFileMode: (LibraryViewMode) -> Unit,
    onOpenDisplayFields: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = theme.menuBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PrismText("View Mode", style = MaterialTheme.typography.titleLarge)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "FOLDER VIEW MODE",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LibraryViewMode.entries.forEach { mode ->
                        ViewModeChip(
                            mode = mode,
                            selected = folderViewMode == mode,
                            testTag = "folder_mode_${mode.name.lowercase()}",
                            onClick = { onSelectFolderMode(mode) }
                        )
                    }
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.4f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "FILE VIEW MODE (VIDEOS & MUSIC)",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LibraryViewMode.entries.forEach { mode ->
                        ViewModeChip(
                            mode = mode,
                            selected = fileViewMode == mode,
                            testTag = "file_mode_${mode.name.lowercase()}",
                            onClick = { onSelectFileMode(mode) }
                        )
                    }
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.4f))

            Surface(
                onClick = {
                    onDismiss()
                    onOpenDisplayFields()
                },
                shape = RoundedCornerShape(14.dp),
                color = theme.primary.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_open_display_fields_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Category, contentDescription = null, tint = theme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Customize Shown Info Fields",
                            style = MaterialTheme.typography.titleSmall,
                            color = theme.textPrimary
                        )
                        Text(
                            "Size (MB), count, types, created date, NEW, last opened & path",
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewModeChip(
    mode: LibraryViewMode,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val theme = LocalPrismTheme.current
    val icon = when (mode) {
        LibraryViewMode.LIST -> Icons.Rounded.ViewList
        LibraryViewMode.COMPACT_LIST -> Icons.Rounded.ViewAgenda
        LibraryViewMode.GRID_2 -> Icons.Rounded.GridView
        LibraryViewMode.GRID_3 -> Icons.Rounded.ViewComfy
    }
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        },
        label = {
            Text(mode.label, style = MaterialTheme.typography.labelLarge)
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = theme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = theme.card,
            labelColor = theme.textPrimary,
            iconColor = theme.textSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = theme.borderColor,
            selectedBorderColor = theme.primary
        ),
        modifier = Modifier.testTag(testTag)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryDisplayFieldsSheet(
    options: LibraryDisplayOptions,
    onUpdateOptions: (LibraryDisplayOptions) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = theme.menuBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PrismText("Folder & File Info", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            onUpdateOptions(
                                LibraryDisplayOptions(
                                    showSize = true,
                                    showFileCount = true,
                                    showFileTypes = true,
                                    showCreatedDate = true,
                                    showNewBadge = true,
                                    showLastOpened = true,
                                    showPath = true
                                )
                            )
                        },
                        modifier = Modifier.testTag("display_fields_all_btn")
                    ) {
                        Text("All", color = theme.primary, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = {
                            onUpdateOptions(
                                LibraryDisplayOptions(
                                    showSize = true,
                                    showFileCount = true,
                                    showFileTypes = false,
                                    showCreatedDate = false,
                                    showNewBadge = false,
                                    showLastOpened = false,
                                    showPath = false
                                )
                            )
                        },
                        modifier = Modifier.testTag("display_fields_minimal_btn")
                    ) {
                        Text("Minimal", color = theme.textSecondary)
                    }
                }
            }

            Text(
                "Choose what small details appear below folders and files (full details show clearly in List View).",
                style = MaterialTheme.typography.bodySmall,
                color = theme.textSecondary
            )
            Spacer(Modifier.height(6.dp))

            DisplayToggleRow(
                icon = Icons.Rounded.DataUsage,
                title = "Total Size (MB / GB)",
                subtitle = "Folder combined size & individual file size",
                checked = options.showSize,
                testTag = "disp_toggle_size",
                onToggle = { onUpdateOptions(options.copy(showSize = it)) }
            )
            DisplayToggleRow(
                icon = Icons.Rounded.Numbers,
                title = "File Count",
                subtitle = "Number of videos & audio files inside each folder",
                checked = options.showFileCount,
                testTag = "disp_toggle_count",
                onToggle = { onUpdateOptions(options.copy(showFileCount = it)) }
            )
            DisplayToggleRow(
                icon = Icons.Rounded.Category,
                title = "File Types",
                subtitle = "Extensions like MP4, MKV, MP3, FLAC, M4A",
                checked = options.showFileTypes,
                testTag = "disp_toggle_types",
                onToggle = { onUpdateOptions(options.copy(showFileTypes = it)) }
            )
            DisplayToggleRow(
                icon = Icons.Rounded.CalendarToday,
                title = "Created / Last Modified Date",
                subtitle = "When the folder or file was created or updated",
                checked = options.showCreatedDate,
                testTag = "disp_toggle_created",
                onToggle = { onUpdateOptions(options.copy(showCreatedDate = it)) }
            )
            DisplayToggleRow(
                icon = Icons.Rounded.NewReleases,
                title = "NEW Badge",
                subtitle = "Highlight folders & files added in the last 48 hours",
                checked = options.showNewBadge,
                testTag = "disp_toggle_new",
                onToggle = { onUpdateOptions(options.copy(showNewBadge = it)) }
            )
            DisplayToggleRow(
                icon = Icons.Rounded.History,
                title = "Last Opened Time",
                subtitle = "Track when you last opened a folder or played a file",
                checked = options.showLastOpened,
                testTag = "disp_toggle_opened",
                onToggle = { onUpdateOptions(options.copy(showLastOpened = it)) }
            )
            DisplayToggleRow(
                icon = Icons.Rounded.FolderCopy,
                title = "Storage Path",
                subtitle = "Exact folder path & file location path",
                checked = options.showPath,
                testTag = "disp_toggle_path",
                onToggle = { onUpdateOptions(options.copy(showPath = it)) }
            )
        }
    }
}

@Composable
private fun DisplayToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onToggle: (Boolean) -> Unit
) {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = theme.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = theme.primary,
                uncheckedThumbColor = if (theme.isLightSurface) Color.White else MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = theme.surface
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
