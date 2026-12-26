package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.CustomSlot
import com.example.model.CustomThemeConfig
import com.example.model.FlatColorConfig
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.theme.LocalPrismTheme
import java.io.File

private val vibrantPalette = listOf(
    0xFF00D4FF, 0xFF7B61FF, 0xFFFF2E93, 0xFFFF6B35,
    0xFF00F5A0, 0xFFFFD600, 0xFF4CC9F0, 0xFFF72585,
    0xFFFFB703, 0xFF39FF14, 0xFFFFFFFF, 0xFF9AA8C7
)

private val deepBgPalette = listOf(
    0xFF0B0E17, 0xFF091628, 0xFF1A0D2E, 0xFF081F1A,
    0xFF260A11, 0xFF141A29, 0xFF1C2438, 0xFF000000,
    0xFF102A43, 0xFF2B1B17, 0xFF1E293B, 0xFF2E1A47
)

/**
 * Full Theme 1 Flat Color Editor:
 * Modify EVERY UI color, gradient start/end, gradient angle, shade depth & corner radius.
 */
@Composable
fun FlatColorEditorCard(
    config: FlatColorConfig,
    onChange: (FlatColorConfig) -> Unit,
    onClose: () -> Unit
) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flat_color_editor_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                PrismText("Theme 1: Full Color & Depth Studio", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close editor", tint = theme.textSecondary)
                }
            }

            ColorSwatchPicker("Primary Accent & Buttons", vibrantPalette, config.primaryHex) {
                onChange(config.copy(primaryHex = it, sliderActiveHex = it))
            }
            ColorSwatchPicker("Secondary Gradient & Highlight", vibrantPalette, config.secondaryHex) {
                onChange(config.copy(secondaryHex = it))
            }
            ColorSwatchPicker("Background Base", deepBgPalette, config.backgroundHex) {
                onChange(config.copy(backgroundHex = it))
            }
            ColorSwatchPicker("Header & Footer Surface", deepBgPalette, config.surfaceHex) {
                onChange(config.copy(surfaceHex = it))
            }
            ColorSwatchPicker("Cards & Menus", deepBgPalette, config.cardHex) {
                onChange(config.copy(cardHex = it))
            }
            ColorSwatchPicker("Folder Icon Color", vibrantPalette, config.folderHex) {
                onChange(config.copy(folderHex = it))
            }
            ColorSwatchPicker("Primary Text Color", vibrantPalette, config.textHex) {
                onChange(config.copy(textHex = it))
            }
            ColorSwatchPicker("Slider Active Track", vibrantPalette, config.sliderActiveHex) {
                onChange(config.copy(sliderActiveHex = it))
            }

            // Gradient controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Use Background Gradient", style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
                Switch(
                    checked = config.useGradient,
                    onCheckedChange = { onChange(config.copy(useGradient = it)) },
                    colors = SwitchDefaults.colors(checkedTrackColor = theme.primary)
                )
            }
            if (config.useGradient) {
                ColorSwatchPicker("Gradient Start Shade", deepBgPalette, config.gradientStartHex) {
                    onChange(config.copy(gradientStartHex = it))
                }
                ColorSwatchPicker("Gradient End Shade", deepBgPalette, config.gradientEndHex) {
                    onChange(config.copy(gradientEndHex = it))
                }
                LabeledSlider(
                    label = "Gradient Angle",
                    valueText = "${config.gradientAngleDeg.toInt()}°",
                    value = config.gradientAngleDeg,
                    range = 0f..360f
                ) { onChange(config.copy(gradientAngleDeg = it)) }
            }

            LabeledSlider(
                label = "Shadow Depth / Elevation",
                valueText = "${config.shadeDepthDp.toInt()} dp",
                value = config.shadeDepthDp,
                range = 0f..24f
            ) { onChange(config.copy(shadeDepthDp = it)) }

            LabeledSlider(
                label = "UI Corner Roundness",
                valueText = "${config.cornerRadiusDp.toInt()} dp",
                value = config.cornerRadiusDp,
                range = 4f..32f
            ) { onChange(config.copy(cornerRadiusDp = it)) }
        }
    }
}

/**
 * Full Theme 7 Custom Studio:
 * Pick real images from the device Gallery via zero-permission Android Photo Picker
 * OR set custom colors on Background, Header, Footer, Buttons, Folder Icon, Menu & Sliders.
 */
@Composable
fun CustomStudioEditorCard(
    config: CustomThemeConfig,
    onChange: (CustomThemeConfig) -> Unit,
    onPickSlotImage: (CustomSlot, android.net.Uri) -> Unit,
    onClearSlotImage: (CustomSlot) -> Unit,
    onResetAll: () -> Unit,
    onClose: () -> Unit
) {
    val theme = LocalPrismTheme.current
    var pendingSlot by remember { mutableStateOf(CustomSlot.BACKGROUND) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickSlotImage(pendingSlot, uri)
    }

    PrismSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_studio_editor_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                PrismText("Theme 7: Gallery Image & Color Studio", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = theme.textSecondary)
                }
            }

            Text(
                "Tap any slot to pick a photo from your gallery (zero-permission Photo Picker) or customize its color:",
                style = MaterialTheme.typography.bodySmall,
                color = theme.textSecondary
            )

            CustomSlot.entries.forEach { slot ->
                val imgPath = when (slot) {
                    CustomSlot.BACKGROUND -> config.backgroundImagePath
                    CustomSlot.HEADER -> config.headerImagePath
                    CustomSlot.FOOTER -> config.footerImagePath
                    CustomSlot.BUTTON -> config.buttonImagePath
                    CustomSlot.FOLDER -> config.folderImagePath
                    CustomSlot.MENU -> config.menuImagePath
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.surface.copy(alpha = 0.5f))
                        .border(1.dp, theme.borderColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(theme.primary.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!imgPath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(imgPath),
                                contentDescription = slot.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(44.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.Image, contentDescription = null, tint = theme.primary)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(slot.label, style = MaterialTheme.typography.labelLarge, color = theme.textPrimary)
                        Text(
                            if (!imgPath.isNullOrBlank()) "Custom image set" else "No image — using color",
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary
                        )
                    }
                    Surface(
                        onClick = {
                            pendingSlot = slot
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = theme.primary,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pick_slot_${slot.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("Gallery", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (!imgPath.isNullOrBlank()) {
                        IconButton(onClick = { onClearSlotImage(slot) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear image", tint = theme.textSecondary)
                        }
                    }
                }
            }

            ColorSwatchPicker("Button Color", vibrantPalette, config.buttonColorHex) {
                onChange(config.copy(buttonColorHex = it))
            }
            ColorSwatchPicker("Slider Active Color", vibrantPalette, config.sliderActiveHex) {
                onChange(config.copy(sliderActiveHex = it))
            }
            ColorSwatchPicker("Slider Dot Thumb Color", vibrantPalette, config.sliderThumbHex) {
                onChange(config.copy(sliderThumbHex = it))
            }
            ColorSwatchPicker("Folder Tint Color", vibrantPalette, config.folderTintHex) {
                onChange(config.copy(folderTintHex = it))
            }
            ColorSwatchPicker("Global Text Color", vibrantPalette, config.textHex) {
                onChange(config.copy(textHex = it))
            }

            TextButton(onClick = onResetAll, modifier = Modifier.align(Alignment.End)) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = theme.accent)
                Spacer(Modifier.width(6.dp))
                Text("Reset Custom Studio", color = theme.accent)
            }
        }
    }
}

@Composable
private fun ColorSwatchPicker(
    label: String,
    palette: List<Long>,
    selectedHex: Long,
    onSelect: (Long) -> Unit
) {
    val theme = LocalPrismTheme.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = theme.textPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(palette) { hex ->
                val isSelected = hex == selectedHex
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 34.dp else 28.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    val theme = LocalPrismTheme.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = theme.primary)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = theme.sliderThumb,
                activeTrackColor = theme.sliderActive,
                inactiveTrackColor = theme.sliderTrack
            )
        )
    }
}
