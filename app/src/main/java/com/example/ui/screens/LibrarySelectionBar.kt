package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MediaFolder
import com.example.ui.components.HoldToDeleteButton
import com.example.ui.components.PrismActionButton
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.components.formatDisplayPath
import com.example.ui.theme.LocalPrismTheme

@Composable
fun SelectionActionBar(
    visible: Boolean,
    selectedCount: Int,
    allSelected: Boolean,
    onSelectAllToggle: () -> Unit,
    onCopy: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        PrismSurfaceCard(
            isFooter = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("selection_action_bar")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.testTag("selection_clear_btn")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Cancel selection",
                            tint = theme.textPrimary
                        )
                    }
                    PrismText(
                        text = "$selectedCount Selected",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onSelectAllToggle,
                        modifier = Modifier.testTag("selection_all_btn")
                    ) {
                        Icon(
                            Icons.Rounded.SelectAll,
                            contentDescription = null,
                            tint = theme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (allSelected) "None" else "All",
                            color = theme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val hasSelection = selectedCount > 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectionMiniAction(
                        label = "Copy",
                        icon = Icons.Rounded.ContentCopy,
                        tint = theme.primary,
                        enabled = hasSelection,
                        onClick = onCopy,
                        testTag = "selection_copy_btn",
                        modifier = Modifier.weight(1f)
                    )
                    SelectionMiniAction(
                        label = "Move",
                        icon = Icons.AutoMirrored.Rounded.DriveFileMove,
                        tint = theme.accent,
                        enabled = hasSelection,
                        onClick = onMove,
                        testTag = "selection_move_btn",
                        modifier = Modifier.weight(1f)
                    )
                    SelectionMiniAction(
                        label = "Delete",
                        icon = Icons.Rounded.Delete,
                        tint = Color(0xFFFF4D5A),
                        enabled = hasSelection,
                        onClick = onDelete,
                        testTag = "selection_delete_btn",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectionMiniAction(
    label: String,
    icon: ImageVector,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val alpha = if (enabled) 1f else 0.38f
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(tint.copy(alpha = 0.14f * alpha))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint.copy(alpha = alpha),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = tint.copy(alpha = alpha),
            maxLines = 1
        )
    }
}

@Composable
fun DeleteConfirmDialog(
    selectedCount: Int,
    folderCount: Int,
    useHoldToDelete: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    val detail = if (folderCount > 0) {
        "Delete $selectedCount selected item(s) including $folderCount folder(s) and their media files permanently from storage?"
    } else {
        "Delete $selectedCount selected file(s) permanently from your device?"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        title = { PrismText("Confirm Delete", style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = theme.textSecondary
            )
        },
        confirmButton = {
            if (useHoldToDelete) {
                HoldToDeleteButton(
                    onConfirmed = onConfirm,
                    label = "Hold to Delete"
                )
            } else {
                TextButton(
                    onClick = onConfirm,
                    modifier = Modifier.testTag("confirm_delete_btn")
                ) {
                    Text("Delete", color = Color(0xFFFF4D5A), fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = theme.textSecondary)
            }
        }
    )
}

@Composable
fun DestinationFolderDialog(
    isMove: Boolean,
    folders: List<MediaFolder>,
    onSelectPath: (String) -> Unit,
    onCreateAndSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    var newFolderName by remember { mutableStateOf("") }
    val writableFolders = remember(folders) {
        folders.filter { !it.path.startsWith("streams://") && !it.path.startsWith("picked://") }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        title = {
            PrismText(
                text = if (isMove) "Move To Folder" else "Copy To Folder",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        placeholder = { Text("New folder name", color = theme.textSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = theme.primary,
                            unfocusedBorderColor = theme.borderColor,
                            focusedTextColor = theme.textPrimary,
                            unfocusedTextColor = theme.textPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_dest_folder_input")
                    )
                    PrismActionButton(
                        label = "New",
                        icon = Icons.Rounded.CreateNewFolder,
                        onClick = {
                            val clean = newFolderName.trim()
                            if (clean.isNotBlank()) onCreateAndSelect(clean)
                        },
                        filled = true,
                        modifier = Modifier.testTag("create_dest_folder_btn")
                    )
                }

                HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

                Text(
                    text = "Existing Folders",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = theme.primary
                )

                if (writableFolders.isEmpty()) {
                    Text(
                        text = "Type a new folder name above to create one in storage.",
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textSecondary
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(writableFolders, key = { it.path }) { folder ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(theme.primary.copy(alpha = 0.08f))
                                    .clickable { onSelectPath(folder.path) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Folder,
                                    contentDescription = null,
                                    tint = theme.folderColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = folder.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = theme.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${folder.fileCount} files • ${formatDisplayPath(folder.path)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = theme.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = theme.textSecondary)
            }
        }
    )
}
