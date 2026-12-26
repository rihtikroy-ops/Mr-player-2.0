package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppThemeId
import com.example.model.CustomSlot
import com.example.model.CustomThemeConfig
import com.example.model.FlatColorConfig
import com.example.ui.components.PrismActionButton
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.theme.LocalPrismTheme
import java.io.File

private fun defaultBgResFor(themeId: AppThemeId): Int? = when (themeId) {
    AppThemeId.FLAT_COLOR -> R.drawable.img_theme_flat
    AppThemeId.NEON_GLOW -> R.drawable.img_theme_neon
    AppThemeId.FROSTY_GLASS -> R.drawable.img_theme_frost
    AppThemeId.ANIMATED_UI -> R.drawable.img_theme_animated
    AppThemeId.LIQUID_GLASS -> R.drawable.img_theme_liquid_glass
    AppThemeId.LAVA_HOT -> R.drawable.img_theme_lava
    AppThemeId.CUSTOM_STUDIO -> R.drawable.img_theme_flat
    AppThemeId.AMBIENT_SYNC -> R.drawable.img_theme_ambient
    AppThemeId.SUNSET_TROPICAL -> R.drawable.img_theme_sunset_tropical
    AppThemeId.COMING_SOON -> null
    AppThemeId.THUNDERSTORM -> null
    AppThemeId.FERROFLUID -> null
    AppThemeId.MERCURY_METAL -> null
    AppThemeId.PHOENIX_EMBER -> null
    AppThemeId.LIVING_MOSS -> null
}

@Composable
fun ThemesScreen(
    activeTheme: AppThemeId,
    flatConfig: FlatColorConfig,
    customConfig: CustomThemeConfig,
    themeBgOverrides: Map<String, String>,
    onSelectTheme: (AppThemeId) -> Unit,
    onUpdateFlat: (FlatColorConfig) -> Unit,
    onUpdateCustom: (CustomThemeConfig) -> Unit,
    onPickSlotImage: (CustomSlot, Uri) -> Unit,
    onClearSlotImage: (CustomSlot) -> Unit,
    onPickThemeBg: (AppThemeId, Uri) -> Unit,
    onClearThemeBg: (AppThemeId) -> Unit,
    onResetThemes: () -> Unit,
    premiumConfig: com.example.model.PremiumConfig = com.example.model.PremiumConfig(),
    onOpenPremiumAdmin: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    var showFlatEditor by remember { mutableStateOf(false) }
    var showCustomEditor by remember { mutableStateOf(false) }

    val customBgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickThemeBg(activeTheme, uri)
        }
    }

    BackHandler { onBack() }

    val activeOverridePath = themeBgOverrides[activeTheme.name]
        ?: if (activeTheme == AppThemeId.CUSTOM_STUDIO) customConfig.backgroundImagePath else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("themes_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Settings",
                        tint = theme.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    PrismText(
                        text = "Live Themes Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        isHeroTitle = true
                    )
                    Text(
                        text = "14 live HDR themes • PRO themes controlled in Premium Admin",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary
                    )
                }
            }
        }

        // Quick launch studio buttons for Theme 1 and Theme 7
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                PrismActionButton(
                    label = "Flat Editor",
                    icon = Icons.Rounded.Palette,
                    onClick = {
                        onSelectTheme(AppThemeId.FLAT_COLOR)
                        showFlatEditor = !showFlatEditor
                        showCustomEditor = false
                    },
                    filled = activeTheme == AppThemeId.FLAT_COLOR || theme.liquidEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_flat_editor_btn")
                )
                PrismActionButton(
                    label = "Custom Studio",
                    icon = Icons.Rounded.Brush,
                    onClick = {
                        onSelectTheme(AppThemeId.CUSTOM_STUDIO)
                        showCustomEditor = !showCustomEditor
                        showFlatEditor = false
                    },
                    filled = activeTheme == AppThemeId.CUSTOM_STUDIO,
                    secondaryGlow = theme.liquidEnabled && activeTheme != AppThemeId.CUSTOM_STUDIO,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_custom_editor_btn")
                )
            }
        }

        // Active Theme Background Image Manager (Default + Custom Photo Picker for EVERY theme!)
        item {
            PrismSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_bg_picker_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(width = 64.dp, height = 84.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, theme.borderColor, RoundedCornerShape(12.dp))
                        ) {
                            val bgModel: Any? = if (!activeOverridePath.isNullOrBlank()) {
                                File(activeOverridePath)
                            } else {
                                defaultBgResFor(activeTheme)
                            }
                            if (bgModel != null) {
                                AsyncImage(
                                    model = bgModel,
                                    contentDescription = "${activeTheme.title} background",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrismText(
                                    text = "${activeTheme.title} Wallpaper",
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = theme.primary.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = if (!activeOverridePath.isNullOrBlank()) "CUSTOM" else "DEFAULT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = theme.primary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Every theme ships with its own default wallpaper. Pick any photo from your gallery as a custom background.",
                                style = MaterialTheme.typography.bodySmall,
                                color = theme.textSecondary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PrismActionButton(
                            label = "Custom Background",
                            icon = Icons.Rounded.Image,
                            onClick = {
                                customBgPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            filled = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_theme_bg_btn")
                        )
                        if (!activeOverridePath.isNullOrBlank()) {
                            PrismActionButton(
                                label = "Default",
                                icon = Icons.Rounded.RestartAlt,
                                onClick = { onClearThemeBg(activeTheme) },
                                filled = false,
                                modifier = Modifier.testTag("reset_theme_bg_btn")
                            )
                        }
                    }
                }
            }
        }

        // Inline Deep Editors
        item {
            AnimatedVisibility(visible = showFlatEditor) {
                FlatColorEditorCard(
                    config = flatConfig,
                    onChange = onUpdateFlat,
                    onClose = { showFlatEditor = false }
                )
            }
        }

        item {
            AnimatedVisibility(visible = showCustomEditor) {
                CustomStudioEditorCard(
                    config = customConfig,
                    onChange = onUpdateCustom,
                    onPickSlotImage = onPickSlotImage,
                    onClearSlotImage = onClearSlotImage,
                    onResetAll = onResetThemes,
                    onClose = { showCustomEditor = false }
                )
            }
        }

        // Theme cards (all standard + 8 PRO themes)
        items(AppThemeId.entries.filter { !it.isComingSoon }, key = { it.name }) { item ->
            val overrideForCard = themeBgOverrides[item.name]
                ?: if (item == AppThemeId.CUSTOM_STUDIO) customConfig.backgroundImagePath else null
            val isAllowed = premiumConfig.isThemeAllowed(item)
            ThemeShowcaseCard(
                themeId = item,
                isActive = activeTheme == item,
                isLockedByAdmin = item.isPremium && !isAllowed,
                customBgPath = overrideForCard,
                onClick = {
                    if (item.isPremium && !isAllowed) {
                        onOpenPremiumAdmin()
                    } else {
                        onSelectTheme(item)
                        if (item == AppThemeId.FLAT_COLOR) {
                            showFlatEditor = true
                            showCustomEditor = false
                        } else if (item == AppThemeId.CUSTOM_STUDIO) {
                            showCustomEditor = true
                            showFlatEditor = false
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun ThemeShowcaseCard(
    themeId: AppThemeId,
    isActive: Boolean,
    isLockedByAdmin: Boolean = false,
    customBgPath: String?,
    onClick: () -> Unit
) {
    val activeSpec = LocalPrismTheme.current

    val previewBrush = remember(themeId) {
        when (themeId) {
            AppThemeId.FLAT_COLOR -> Brush.linearGradient(listOf(Color(0xFF00D4FF), Color(0xFF7B61FF)))
            AppThemeId.NEON_GLOW -> Brush.linearGradient(listOf(Color(0xFF00FFF0), Color(0xFFFF00E6), Color(0xFF39FF14)))
            AppThemeId.FROSTY_GLASS -> Brush.linearGradient(listOf(Color(0xFF7BE8FF), Color(0xFFE6FAFF), Color(0xFF184E77)))
            AppThemeId.ANIMATED_UI -> Brush.linearGradient(listOf(Color(0xFFB366FF), Color(0xFFFF3D9A), Color(0xFF00F0FF)))
            AppThemeId.LIQUID_GLASS -> Brush.linearGradient(listOf(Color(0xFFF3EBE2), Color(0xFF917BFF), Color(0xFF4CEAE0)))
            AppThemeId.LAVA_HOT -> Brush.linearGradient(listOf(Color(0xFF2B0802), Color(0xFFFF5E1A), Color(0xFFFFD54F)))
            AppThemeId.CUSTOM_STUDIO -> Brush.linearGradient(listOf(Color(0xFFFF6EC4), Color(0xFF7873F5), Color(0xFF42E695)))
            AppThemeId.AMBIENT_SYNC -> Brush.linearGradient(listOf(Color(0xFF00F5D4), Color(0xFF9B5DE5), Color(0xFFF15BB5)))
            AppThemeId.SUNSET_TROPICAL -> Brush.linearGradient(listOf(Color(0xFFFF6B9D), Color(0xFFFFB347), Color(0xFF2CE3D6)))
            AppThemeId.COMING_SOON -> Brush.linearGradient(listOf(Color(0xFF242B3D), Color(0xFF3E4A68), Color(0xFF191F2E)))
            AppThemeId.THUNDERSTORM -> Brush.linearGradient(listOf(Color(0xFF0B1C36), Color(0xFF1F4E7A), Color(0xFF9EE4FF)))
            AppThemeId.FERROFLUID -> Brush.linearGradient(listOf(Color(0xFF030508), Color(0xFF283447), Color(0xFFC6D4E6)))
            AppThemeId.MERCURY_METAL -> Brush.linearGradient(listOf(Color(0xFF232C38), Color(0xFFB5C7DB), Color(0xFFFFFFFF)))
            AppThemeId.PHOENIX_EMBER -> Brush.linearGradient(listOf(Color(0xFF1A0502), Color(0xFFFF5500), Color(0xFFFFD84D)))
            AppThemeId.LIVING_MOSS -> Brush.linearGradient(listOf(Color(0xFF062113), Color(0xFF1D6E43), Color(0xFF5AE89C)))
        }
    }

    val previewModel: Any? = if (!customBgPath.isNullOrBlank()) {
        File(customBgPath)
    } else {
        defaultBgResFor(themeId)
    }

    PrismSurfaceCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_card_${themeId.number}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Theme live preview swatch (real default wallpaper OR user custom photo!)
            Box(
                modifier = Modifier
                    .size(width = 78.dp, height = 60.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(previewBrush)
                    .border(
                        width = if (isActive) 2.dp else 1.dp,
                        color = if (isActive) activeSpec.accent else Color.White.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (previewModel != null) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = themeId.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                if (themeId == AppThemeId.LIQUID_GLASS && customBgPath.isNullOrBlank()) Color(0x28FFFFFF)
                                else Color(0x44000000)
                            )
                    )
                }
                if (themeId.isComingSoon) {
                    Icon(Icons.Rounded.LockClock, contentDescription = "Coming soon", tint = Color.White)
                } else {
                    Text(
                        text = "#${themeId.number}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (themeId == AppThemeId.LIQUID_GLASS && customBgPath.isNullOrBlank()) Color(0xFF121621) else Color.White
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PrismText(text = themeId.title, style = MaterialTheme.typography.titleMedium)
                    if (themeId.isComingSoon) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = activeSpec.secondary.copy(alpha = 0.22f)
                        ) {
                            Text(
                                "SOON",
                                style = MaterialTheme.typography.labelSmall,
                                color = activeSpec.secondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (themeId.isPremium) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = (if (isLockedByAdmin) Color(0xFFFF5252) else activeSpec.primary).copy(alpha = 0.22f)
                        ) {
                            Text(
                                if (isLockedByAdmin) "OFF" else "PRO",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isLockedByAdmin) Color(0xFFFF5252) else activeSpec.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (!customBgPath.isNullOrBlank()) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = activeSpec.primary.copy(alpha = 0.20f)
                        ) {
                            Text(
                                "CUSTOM BG",
                                style = MaterialTheme.typography.labelSmall,
                                color = activeSpec.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (themeId == AppThemeId.FLAT_COLOR || themeId == AppThemeId.CUSTOM_STUDIO) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = "Editable",
                            tint = activeSpec.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = themeId.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = activeSpec.textSecondary,
                    maxLines = 2
                )
            }

            if (isActive) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Active theme",
                    tint = activeSpec.primary,
                    modifier = Modifier.size(26.dp)
                )
            } else if (!themeId.isComingSoon) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = "Apply theme",
                    tint = activeSpec.textSecondary.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
