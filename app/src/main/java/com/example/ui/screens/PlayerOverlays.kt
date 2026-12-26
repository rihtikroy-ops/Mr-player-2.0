package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EqPreset
import com.example.model.PlayerSettings
import com.example.model.TrackInfo
import com.example.ui.components.PrismText
import com.example.ui.components.formatDuration
import com.example.ui.components.formatSignedDelta
import com.example.ui.theme.LocalPrismTheme

/**
 * Watermark-style translucent seek overlay shown whenever the user slides horizontally
 * on the video surface or drags the progress dot. Displays exact delta moved and start → target time.
 */
@Composable
fun SeekWatermarkOverlay(
    visible: Boolean,
    startMs: Long,
    targetMs: Long,
    durationMs: Long,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val deltaMs = targetMs - startMs
    val fraction = if (durationMs > 0L) (targetMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.88f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xA6070B14))
                .border(1.2.dp, theme.primary.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (deltaMs >= 0L) Icons.Rounded.FastForward else Icons.Rounded.FastRewind,
                    contentDescription = null,
                    tint = theme.primary,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = formatSignedDelta(deltaMs),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${formatDuration(startMs)}  →  ${formatDuration(targetMs)}",
                style = MaterialTheme.typography.labelLarge,
                color = theme.primary.copy(alpha = 0.95f)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(190.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(theme.primary)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Remaining -${formatDuration((durationMs - targetMs).coerceAtLeast(0L))}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
fun VerticalHudGauge(
    visible: Boolean,
    isBrightness: Boolean,
    level: Float,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xA8060A12))
                .border(1.dp, theme.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (isBrightness) Icons.Rounded.Brightness6 else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (isBrightness) "Brightness" else "Volume",
                tint = theme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(100.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height((100f * level.coerceIn(0f, 1f)).dp)
                        .clip(CircleShape)
                        .background(theme.primary)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${(level * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeedDialog(
    currentSpeed: Float,
    onSelect: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    val presets = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f, 4.0f)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        icon = { Icon(Icons.Rounded.Speed, contentDescription = null, tint = theme.primary) },
        title = { PrismText("Playback Speed", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "${String.format(java.util.Locale.US, "%.2f", currentSpeed)}x",
                    style = MaterialTheme.typography.headlineSmall,
                    color = theme.primary
                )
                Slider(
                    value = currentSpeed,
                    onValueChange = onSelect,
                    valueRange = 0.25f..4.0f,
                    colors = SliderDefaults.colors(thumbColor = theme.sliderThumb, activeTrackColor = theme.sliderActive)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { spd ->
                        FilterChip(
                            selected = kotlin.math.abs(currentSpeed - spd) < 0.05f,
                            onClick = { onSelect(spd) },
                            label = { Text("${spd}x", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = theme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = theme.primary, fontWeight = FontWeight.Bold) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EqualizerDialog(
    settings: PlayerSettings,
    onUpdate: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        icon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = theme.primary) },
        title = { PrismText("HDR Audio Engine & EQ", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EqPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = settings.eqPreset == preset,
                            onClick = { onUpdate { it.copy(eqPreset = preset) } },
                            label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = theme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Bass Boost", color = theme.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        Text("${settings.bassBoostStrength / 10}%", color = theme.primary, style = MaterialTheme.typography.labelMedium)
                    }
                    Slider(
                        value = settings.bassBoostStrength.toFloat(),
                        onValueChange = { v -> onUpdate { it.copy(bassBoostStrength = v.toInt()) } },
                        valueRange = 0f..1000f,
                        colors = SliderDefaults.colors(thumbColor = theme.sliderThumb, activeTrackColor = theme.sliderActive)
                    )
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Volume Amplifier", color = theme.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        Text("+${settings.loudnessBoostMb / 100} dB", color = theme.accent, style = MaterialTheme.typography.labelMedium)
                    }
                    Slider(
                        value = settings.loudnessBoostMb.toFloat().coerceIn(0f, 2000f),
                        onValueChange = { v -> onUpdate { it.copy(loudnessBoostMb = v.toInt()) } },
                        valueRange = 0f..2000f,
                        colors = SliderDefaults.colors(thumbColor = theme.accent, activeTrackColor = theme.accent)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = theme.primary, fontWeight = FontWeight.Bold) }
        }
    )
}

@Composable
fun SleepTimerDialog(
    activeMinutes: Int?,
    remainingSec: Long,
    onSelect: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    val options = listOf(null to "Off", 15 to "15 min", 30 to "30 min", 45 to "45 min", 60 to "60 min", 90 to "90 min")
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        icon = { Icon(Icons.Rounded.Timer, contentDescription = null, tint = theme.primary) },
        title = { PrismText("Sleep Timer", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (activeMinutes != null && remainingSec > 0) {
                    Text(
                        "Stops in ${formatDuration(remainingSec * 1000L)}",
                        color = theme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(6.dp))
                }
                options.forEach { (mins, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelect(mins)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, color = theme.textPrimary, style = MaterialTheme.typography.bodyLarge)
                        if (activeMinutes == mins) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = theme.primary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = theme.textSecondary) }
        }
    )
}

@Composable
fun TrackSelectorDialog(
    audioTracks: List<TrackInfo>,
    textTracks: List<TrackInfo>,
    onSelectTrack: (TrackInfo) -> Unit,
    onDisableSubtitles: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        icon = { Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = theme.primary) },
        title = { PrismText("Audio & Subtitles", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AUDIO TRACKS", style = MaterialTheme.typography.labelSmall, color = theme.primary)
                if (audioTracks.isEmpty()) {
                    Text("Default audio track active", color = theme.textSecondary, style = MaterialTheme.typography.bodySmall)
                } else {
                    audioTracks.forEach { track ->
                        TrackRow(track) { onSelectTrack(track); onDismiss() }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("SUBTITLES", style = MaterialTheme.typography.labelSmall, color = theme.primary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDisableSubtitles(); onDismiss() }
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Off", color = theme.textPrimary)
                    if (textTracks.none { it.selected }) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = theme.primary)
                    }
                }
                textTracks.forEach { track ->
                    TrackRow(track) { onSelectTrack(track); onDismiss() }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = theme.textSecondary) }
        }
    )
}

@Composable
private fun TrackRow(track: TrackInfo, onClick: () -> Unit) {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(track.label, color = theme.textPrimary, style = MaterialTheme.typography.bodyMedium)
        if (track.selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = theme.primary)
    }
}
