package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.UpdateCheckState
import com.example.model.EqPreset
import com.example.model.PlayerSettings
import com.example.ui.components.InlineExpandableDrawer
import com.example.ui.components.PrismActionButton
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.components.ThemeTactileChip
import com.example.ui.theme.LocalPrismTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: PlayerSettings,
    updateRepo: String,
    updateCheckState: UpdateCheckState,
    hasAllFilesAccess: Boolean = true,
    onRequestAllFilesAccess: () -> Unit = {},
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onOpenThemes: () -> Unit,
    onResetThemes: () -> Unit,
    onOpenPremiumFeatures: () -> Unit = {},
    premiumEnabledCount: Int = 0,
    premiumTotalCount: Int = 19,
    onRequestVisualizerPermission: () -> Unit,
    onSaveUpdateRepo: (String) -> Unit,
    onCheckForUpdates: (String) -> Unit,
    onDismissUpdateState: () -> Unit,
    onShowMessage: (String) -> Unit,
    expandableDrawersEnabled: Boolean = false,
    tactileChipsEnabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    var expandBackground by remember { mutableStateOf(true) }
    var expandGestures by remember { mutableStateOf(false) }
    var expandAudio by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                PrismText(
                    text = "Player Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    isHeroTitle = true
                )
                Text(
                    text = "Hidden folders, background play, PiP floating window & HDR engine",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary
                )
            }
        }

        // CORE REQUESTED FEATURES
        item {
            SectionHeader("LIBRARY & PRIVACY")
        }

        item {
            PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsToggleRow(
                        icon = if (settings.showHiddenFolders) Icons.Rounded.Visibility else Icons.Rounded.FolderOff,
                        title = "Show Hidden Folders (starting with .)",
                        subtitle = "ON by default — turn off to hide dot-prefixed folders like .secret or .nomedia",
                        checked = settings.showHiddenFolders,
                        testTag = "setting_show_hidden_toggle",
                        onToggle = { enabled -> onUpdateSettings { it.copy(showHiddenFolders = enabled) } }
                    )
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasAllFilesAccess) "All Files Access: ON" else "All Files Access: OFF",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasAllFilesAccess) theme.accent else theme.primary
                                )
                                Text(
                                    text = if (hasAllFilesAccess) {
                                        "Auto-scanning all .dot hidden files & folders across device storage."
                                    } else {
                                        "Required on Android 11+ to auto-show .dot hidden videos & music."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = theme.textSecondary
                                )
                            }
                            if (!hasAllFilesAccess) {
                                PrismActionButton(
                                    label = "Enable",
                                    icon = Icons.Rounded.Visibility,
                                    onClick = onRequestAllFilesAccess,
                                    filled = true,
                                    modifier = Modifier.testTag("setting_all_files_access_btn")
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsGroupContainer(
                title = "Background & Floating Window",
                subtitle = "Background play, PiP window & auto-rotate",
                icon = Icons.Rounded.PictureInPictureAlt,
                expandable = expandableDrawersEnabled,
                expanded = expandBackground,
                onToggle = { expandBackground = !expandBackground }
            ) {
                SettingsToggleRow(
                    icon = Icons.Rounded.Headphones,
                    title = "Background Play",
                    subtitle = "Keep playing music & video audio even after closing or minimizing the app",
                    checked = settings.backgroundPlayEnabled,
                    testTag = "setting_bg_play_toggle",
                    onToggle = { enabled -> onUpdateSettings { it.copy(backgroundPlayEnabled = enabled) } }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.PictureInPictureAlt,
                    title = "Auto Floating Screen (PiP)",
                    subtitle = "Pressing Home while watching video automatically opens a floating window",
                    checked = settings.autoPipEnabled,
                    testTag = "setting_auto_pip_toggle",
                    onToggle = { enabled -> onUpdateSettings { it.copy(autoPipEnabled = enabled) } }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.ScreenRotation,
                    title = "Auto-Rotate by Video Orientation",
                    subtitle = "Rotate screen to match landscape/portrait videos even if phone Auto-Rotate is OFF",
                    checked = settings.autoRotateByVideo,
                    testTag = "setting_auto_rotate_video_toggle",
                    onToggle = { enabled -> onUpdateSettings { it.copy(autoRotateByVideo = enabled) } }
                )
            }
        }

        item {
            SettingsGroupContainer(
                title = "Gestures, Watermark & HDR",
                subtitle = "Seek duration (${settings.doubleTapSeekSeconds}s), swipe gestures & HDR boost",
                icon = Icons.Rounded.TouchApp,
                expandable = expandableDrawersEnabled,
                expanded = expandGestures,
                onToggle = { expandGestures = !expandGestures }
            ) {
                SettingsToggleRow(
                    icon = Icons.Rounded.Swipe,
                    title = "Seek Watermark Overlay",
                    subtitle = "Show exact delta & timestamps while sliding horizontally",
                    checked = settings.seekWatermarkEnabled,
                    testTag = "setting_watermark_toggle",
                    onToggle = { enabled -> onUpdateSettings { it.copy(seekWatermarkEnabled = enabled) } }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.TouchApp,
                    title = "Touch Slide Gestures",
                    subtitle = "Horizontal seek, left-side brightness & right-side volume swipe",
                    checked = settings.swipeGesturesEnabled,
                    testTag = "setting_gestures_toggle",
                    onToggle = { enabled -> onUpdateSettings { it.copy(swipeGesturesEnabled = enabled) } }
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.Hd,
                    title = "4K HDR Vivid Boost",
                    subtitle = "Enhanced dynamic contrast glow and crisp UI accents",
                    checked = settings.hdrBoostEnabled,
                    testTag = "setting_hdr_toggle",
                    onToggle = { enabled -> onUpdateSettings { it.copy(hdrBoostEnabled = enabled) } }
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        "Double-Tap Seek Duration",
                        style = MaterialTheme.typography.labelLarge,
                        color = theme.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 30).forEach { sec ->
                            SettingsOptionChip(
                                label = "${sec}s",
                                selected = settings.doubleTapSeekSeconds == sec,
                                useTactile = tactileChipsEnabled,
                                onClick = { onUpdateSettings { it.copy(doubleTapSeekSeconds = sec) } }
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsGroupContainer(
                title = "Ambient Sync & Audio Engine",
                subtitle = "EQ: ${settings.eqPreset.label} • Bass ${settings.bassBoostStrength / 10}%",
                icon = Icons.Rounded.GraphicEq,
                expandable = expandableDrawersEnabled,
                expanded = expandAudio,
                onToggle = { expandAudio = !expandAudio }
            ) {
                SettingsToggleRow(
                    icon = Icons.Rounded.GraphicEq,
                    title = "Ambient Music Beat Sync",
                    subtitle = "Drives Theme 8 live color shifts and jumping text reaction",
                    checked = settings.ambientVisualizerEnabled,
                    testTag = "setting_ambient_toggle",
                    onToggle = { enabled ->
                        onUpdateSettings { it.copy(ambientVisualizerEnabled = enabled) }
                        if (enabled) onRequestVisualizerPermission()
                    }
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("Equalizer Preset", style = MaterialTheme.typography.labelLarge, color = theme.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        EqPreset.entries.forEach { preset ->
                            SettingsOptionChip(
                                label = preset.label,
                                selected = settings.eqPreset == preset,
                                useTactile = tactileChipsEnabled,
                                onClick = { onUpdateSettings { it.copy(eqPreset = preset) } }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Bass Boost", style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
                        Text("${settings.bassBoostStrength / 10}%", style = MaterialTheme.typography.labelMedium, color = theme.primary)
                    }
                    Slider(
                        value = settings.bassBoostStrength.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(bassBoostStrength = v.toInt()) } },
                        valueRange = 0f..1000f,
                        colors = SliderDefaults.colors(thumbColor = theme.sliderThumb, activeTrackColor = theme.sliderActive)
                    )
                }
            }
        }

        item {
            SectionHeader("THEMES & APPEARANCE")
        }

        item {
            PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        PrismActionButton(
                            label = "Themes Studio",
                            icon = Icons.Rounded.Palette,
                            onClick = onOpenThemes,
                            filled = true,
                            modifier = Modifier.weight(1f)
                        )
                        PrismActionButton(
                            label = "Reset Theme",
                            icon = Icons.Rounded.RestartAlt,
                            onClick = onResetThemes,
                            filled = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    PrismActionButton(
                        label = "Premium Features ($premiumEnabledCount/$premiumTotalCount)",
                        icon = Icons.Rounded.WorkspacePremium,
                        onClick = onOpenPremiumFeatures,
                        filled = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setting_open_premium_btn")
                    )
                }
            }
        }

        item {
            SectionHeader("UPDATES & RELEASES")
        }

        item {
            UpdatesSectionCard(
                savedRepo = updateRepo,
                state = updateCheckState,
                onSaveRepo = onSaveUpdateRepo,
                onCheckUpdates = onCheckForUpdates,
                onDismiss = onDismissUpdateState,
                onShowMessage = onShowMessage
            )
        }

        item {
            SectionHeader("ABOUT MR PLAYER 2.0")
        }

        item {
            AboutSectionCard(
                updateRepo = updateRepo,
                onShowMessage = onShowMessage
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val theme = LocalPrismTheme.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = theme.primary,
        modifier = Modifier.padding(start = 6.dp, top = 6.dp)
    )
}

@Composable
private fun SettingsGroupContainer(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expandable: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    if (expandable) {
        InlineExpandableDrawer(
            title = title,
            subtitle = subtitle,
            icon = icon,
            expanded = expanded,
            onToggle = onToggle,
            content = content
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader(title.uppercase())
            PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
private fun SettingsOptionChip(
    label: String,
    selected: Boolean,
    useTactile: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalPrismTheme.current
    if (useTactile) {
        ThemeTactileChip(label = label, selected = selected, onClick = onClick)
    } else {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = { Text(label) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = theme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
            )
        )
    }
}

@Composable
private fun SettingsToggleRow(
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = theme.primary, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            PrismText(title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary, maxLines = 2)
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
