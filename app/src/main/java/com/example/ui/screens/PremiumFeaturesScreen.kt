package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.model.AdminAuthHelper
import com.example.model.AppThemeId
import com.example.model.PremiumCategory
import com.example.model.PremiumConfig
import com.example.model.PremiumFeatureGuide
import com.example.model.PremiumFeatureId
import com.example.model.guide
import com.example.ui.components.BiometricHelper
import com.example.ui.components.PrismActionButton
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.theme.LocalPrismTheme

@Composable
fun PremiumFeaturesScreen(
    isAdminUnlocked: Boolean,
    config: PremiumConfig,
    activeTheme: AppThemeId,
    onUnlockAdmin: () -> Unit,
    onLockAdmin: () -> Unit,
    onUpdateConfig: ((PremiumConfig) -> PremiumConfig) -> Unit,
    onApplyTheme: (AppThemeId) -> Unit,
    onOpenVault: () -> Unit,
    onOpenMacroStudio: () -> Unit,
    onOpenCalendarWall: () -> Unit,
    onOpenGravityPile: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    BackHandler { onBack() }

    if (!isAdminUnlocked) {
        AdminLoginGate(
            biometricAllowed = config.biometricAdminEnabled,
            onUnlocked = onUnlockAdmin,
            onShowMessage = onShowMessage,
            onBack = onBack,
            modifier = modifier
        )
        return
    }

    var showPinDialog by remember { mutableStateOf(false) }
    var noticeFeature by remember { mutableStateOf<PremiumFeatureId?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("premium_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    PrismText(
                        text = "Premium Admin Panel",
                        style = MaterialTheme.typography.headlineSmall,
                        isHeroTitle = true
                    )
                    Text(
                        text = "${config.enabledCount}/${PremiumFeatureId.entries.size} features enabled • Live controls",
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textSecondary
                    )
                }
                IconButton(
                    onClick = {
                        onLockAdmin()
                        onShowMessage("Admin Panel locked")
                    },
                    modifier = Modifier.testTag("premium_lock_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Lock Admin Panel",
                        tint = theme.primary
                    )
                }
            }
        }

        // Quick launch cards for interactive tools
        item {
            PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = theme.primary)
                        Spacer(Modifier.width(8.dp))
                        PrismText("Quick Launch Studios", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PrismActionButton(
                            label = "Vault",
                            icon = Icons.Rounded.Security,
                            onClick = {
                                if (config.isEnabled(PremiumFeatureId.BIOMETRIC_STEALTH_VAULT)) onOpenVault()
                                else onShowMessage("Enable Biometric Stealth Vault below first")
                            },
                            filled = config.isEnabled(PremiumFeatureId.BIOMETRIC_STEALTH_VAULT),
                            modifier = Modifier.weight(1f).testTag("premium_launch_vault_btn")
                        )
                        PrismActionButton(
                            label = "Macros",
                            icon = Icons.Rounded.Gesture,
                            onClick = {
                                if (config.isEnabled(PremiumFeatureId.GESTURE_MACRO_STUDIO)) onOpenMacroStudio()
                                else onShowMessage("Enable Gesture Macro Studio below first")
                            },
                            filled = config.isEnabled(PremiumFeatureId.GESTURE_MACRO_STUDIO),
                            modifier = Modifier.weight(1f).testTag("premium_launch_macro_btn")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PrismActionButton(
                            label = "Calendar",
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = {
                                if (config.isEnabled(PremiumFeatureId.TIMELINE_CALENDAR_WALL)) onOpenCalendarWall()
                                else onShowMessage("Enable Time-Line Calendar Wall below first")
                            },
                            filled = config.isEnabled(PremiumFeatureId.TIMELINE_CALENDAR_WALL),
                            modifier = Modifier.weight(1f).testTag("premium_launch_calendar_btn")
                        )
                        PrismActionButton(
                            label = "Gravity",
                            icon = Icons.Rounded.SportsEsports,
                            onClick = {
                                if (config.isEnabled(PremiumFeatureId.GRAVITY_FOLDER_PILE)) onOpenGravityPile()
                                else onShowMessage("Enable Gravity Folder Pile below first")
                            },
                            filled = config.isEnabled(PremiumFeatureId.GRAVITY_FOLDER_PILE),
                            modifier = Modifier.weight(1f).testTag("premium_launch_gravity_btn")
                        )
                    }
                }
            }
        }

        // All categories with live ON/OFF admin switches
        PremiumCategory.entries.forEach { category ->
            val itemsInCat = PremiumFeatureId.entries.filter { it.category == category }
            item {
                Text(
                    text = category.title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = theme.primary,
                    modifier = Modifier.padding(start = 6.dp, top = 6.dp)
                )
            }
            items(itemsInCat, key = { it.name }) { feature ->
                val enabled = config.isEnabled(feature)
                val matchedTheme = AppThemeId.entries.firstOrNull { feature.matchesTheme(it) }
                val missingReqs = remember(enabled, config.enabledFeatures, feature) {
                    if (enabled) config.missingRequirementsFor(feature) else emptyList()
                }
                val activeConflicts = remember(enabled, config.enabledFeatures, feature) {
                    if (enabled) config.activeConflictsFor(feature) else emptyList()
                }
                val needsApi33 = enabled && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU && (
                    feature == PremiumFeatureId.AGSL_LIQUID_REFRACTION ||
                        feature == PremiumFeatureId.CHROMATIC_DISPERSION ||
                        feature == PremiumFeatureId.LAVA_HEAT_DISTORTION
                    )
                val needsThemeSelect = enabled && (
                    ((feature == PremiumFeatureId.AGSL_LIQUID_REFRACTION || feature == PremiumFeatureId.CHROMATIC_DISPERSION) &&
                        activeTheme != AppThemeId.LIQUID_GLASS) ||
                        (feature == PremiumFeatureId.LAVA_HEAT_DISTORTION && activeTheme != AppThemeId.LAVA_HOT)
                    )
                PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val badge = feature.codeBadge
                                        ?: if (feature.number < 100) "#${feature.number}" else "PRO"
                                    Surface(
                                        shape = CircleShape,
                                        color = theme.primary.copy(alpha = if (enabled) 0.22f else 0.10f)
                                    ) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (enabled) theme.primary else theme.textSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    PrismText(feature.title, style = MaterialTheme.typography.titleSmall)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = feature.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = theme.textSecondary
                                )
                            }
                            IconButton(
                                onClick = { noticeFeature = feature },
                                modifier = Modifier.testTag("prem_info_${feature.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "How ${feature.title} works",
                                    tint = if (missingReqs.isNotEmpty() || activeConflicts.isNotEmpty() || needsApi33 || needsThemeSelect) {
                                        Color(0xFFFFB74D)
                                    } else {
                                        theme.textSecondary
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { on ->
                                    onUpdateConfig { cur ->
                                        val nextSet = cur.enabledFeatures.toMutableSet()
                                        if (on) nextSet.add(feature.name) else nextSet.remove(feature.name)
                                        cur.copy(enabledFeatures = nextSet)
                                    }
                                    if (on) {
                                        noticeFeature = feature
                                        val miss = feature.guide().requiresFeatures.filterNot { it.name in config.enabledFeatures }
                                        val conf = feature.guide().conflictsWith.filter { it.name in config.enabledFeatures }
                                        when {
                                            miss.isNotEmpty() -> onShowMessage("Turn ON ${miss.joinToString { it.title }} for ${feature.title} to work")
                                            conf.isNotEmpty() -> onShowMessage("Note: ${feature.title} shares controls with ${conf.joinToString { it.title }}")
                                        }
                                    } else if (matchedTheme != null && activeTheme == matchedTheme) {
                                        onApplyTheme(AppThemeId.FROSTY_GLASS)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = theme.primary
                                ),
                                modifier = Modifier.testTag("prem_toggle_${feature.name.lowercase()}")
                            )
                        }

                        // Inline live requirement / conflict warnings
                        if (missingReqs.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color(0xFFFFB74D), modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Requires ON: ${missingReqs.joinToString { it.title }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFB74D)
                                )
                            }
                        } else if (needsApi33) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFFFFB74D), modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Requires Android 13+ (API 33+) — skipped on this OS version",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFB74D)
                                )
                            }
                        } else if (needsThemeSelect) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color(0xFFFFB74D), modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (feature == PremiumFeatureId.LAVA_HEAT_DISTORTION) {
                                        "Apply Lava Hot theme to see this shader"
                                    } else {
                                        "Apply Liquid Glass theme to see this shader"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFB74D)
                                )
                            }
                        }
                        if (activeConflicts.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color(0xFFFF8A80), modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Overlap with: ${activeConflicts.joinToString { it.title }} (tap ⓘ)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFF8A80)
                                )
                            }
                        }

                        // Quick Apply button for enabled themes
                        if (matchedTheme != null && enabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { onApplyTheme(matchedTheme) }) {
                                    Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp), tint = theme.primary)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (activeTheme == matchedTheme) "Active" else "Apply Theme",
                                        color = theme.primary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        // Per-feature live customization sliders
                        AnimatedVisibility(visible = enabled && feature == PremiumFeatureId.GYRO_PARALLAX) {
                            Column(modifier = Modifier.padding(top = 6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Tilt Depth Intensity", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                                    Text("${(config.parallaxIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = theme.primary)
                                }
                                Slider(
                                    value = config.parallaxIntensity,
                                    onValueChange = { v -> onUpdateConfig { it.copy(parallaxIntensity = v) } },
                                    valueRange = 0.1f..1f,
                                    colors = SliderDefaults.colors(thumbColor = theme.sliderThumb, activeTrackColor = theme.sliderActive)
                                )
                            }
                        }
                        AnimatedVisibility(visible = enabled && feature == PremiumFeatureId.COLOR_BLEED_EDGE) {
                            Column(modifier = Modifier.padding(top = 6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Edge Glow Intensity", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                                    Text("${(config.edgeLightIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = theme.primary)
                                }
                                Slider(
                                    value = config.edgeLightIntensity,
                                    onValueChange = { v -> onUpdateConfig { it.copy(edgeLightIntensity = v) } },
                                    valueRange = 0.15f..1f,
                                    colors = SliderDefaults.colors(thumbColor = theme.sliderThumb, activeTrackColor = theme.sliderActive)
                                )
                            }
                        }
                        AnimatedVisibility(visible = enabled && feature == PremiumFeatureId.VOLUME_OVERLOAD_300) {
                            Column(modifier = Modifier.padding(top = 6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Max Overload Ceiling", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                                    Text("${config.maxVolumeBoostPercent}%", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF5252))
                                }
                                Slider(
                                    value = config.maxVolumeBoostPercent.toFloat(),
                                    onValueChange = { v -> onUpdateConfig { it.copy(maxVolumeBoostPercent = v.toInt()) } },
                                    valueRange = 120f..300f,
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFFFF5252), activeTrackColor = Color(0xFFFF5252))
                                )
                            }
                        }
                        AnimatedVisibility(visible = enabled && feature == PremiumFeatureId.BIOMETRIC_STEALTH_VAULT) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showPinDialog = true }) {
                                    Text("Change Vault / Decoy PINs", color = theme.primary, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Admin security preferences
        item {
            Text(
                text = "ADMIN SECURITY",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = theme.primary,
                modifier = Modifier.padding(start = 6.dp, top = 6.dp)
            )
            Spacer(Modifier.height(8.dp))
            PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = theme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            PrismText("Fingerprint Admin Unlock", style = MaterialTheme.typography.titleSmall)
                            Text("Allow biometric unlock into Premium Features", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                        }
                        Switch(
                            checked = config.biometricAdminEnabled,
                            onCheckedChange = { on -> onUpdateConfig { it.copy(biometricAdminEnabled = on) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedTrackColor = theme.primary)
                        )
                    }
                    HorizontalDivider(color = theme.borderColor.copy(alpha = 0.25f))
                    PrismActionButton(
                        label = "Enable All Premium Features",
                        icon = Icons.Rounded.LockOpen,
                        onClick = {
                            onUpdateConfig { it.copy(enabledFeatures = PremiumFeatureId.allNames) }
                            onShowMessage("All ${PremiumFeatureId.entries.size} premium features enabled!")
                        },
                        filled = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PrismActionButton(
                        label = "Disable Next-Gen (V/F/C/U)",
                        icon = Icons.Rounded.Lock,
                        onClick = {
                            onUpdateConfig { cur ->
                                val filtered = cur.enabledFeatures.filterNot { name ->
                                    PremiumFeatureId.entries.firstOrNull { it.name == name }?.defaultOff == true
                                }.toSet()
                                cur.copy(enabledFeatures = filtered)
                            }
                            onShowMessage("All 17 Next-Gen features disabled")
                        },
                        filled = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showPinDialog) {
        VaultPinConfigDialog(
            onSave = { primaryPin, decoyPin ->
                onUpdateConfig { cur ->
                    cur.copy(
                        vaultPrimaryPinHash = if (primaryPin.isNotBlank()) AdminAuthHelper.sha256(primaryPin) else cur.vaultPrimaryPinHash,
                        vaultDecoyPinHash = if (decoyPin.isNotBlank()) AdminAuthHelper.sha256(decoyPin) else cur.vaultDecoyPinHash
                    )
                }
                showPinDialog = false
                onShowMessage("Vault PIN settings updated securely")
            },
            onDismiss = { showPinDialog = false }
        )
    }

    noticeFeature?.let { feature ->
        FeatureNoticeDialog(
            feature = feature,
            guide = feature.guide(),
            config = config,
            activeTheme = activeTheme,
            onEnableFeature = { req ->
                onUpdateConfig { cur ->
                    cur.copy(enabledFeatures = cur.enabledFeatures + req.name)
                }
                onShowMessage("${req.title} enabled")
            },
            onDisableFeature = { conflict ->
                onUpdateConfig { cur ->
                    cur.copy(enabledFeatures = cur.enabledFeatures - conflict.name)
                }
                onShowMessage("${conflict.title} disabled")
            },
            onApplyTheme = { targetTheme ->
                onApplyTheme(targetTheme)
                onShowMessage("Applied ${targetTheme.title}")
            },
            onDismiss = { noticeFeature = null }
        )
    }
}

@Composable
private fun FeatureNoticeDialog(
    feature: PremiumFeatureId,
    guide: PremiumFeatureGuide,
    config: PremiumConfig,
    activeTheme: AppThemeId,
    onEnableFeature: (PremiumFeatureId) -> Unit,
    onDisableFeature: (PremiumFeatureId) -> Unit,
    onApplyTheme: (AppThemeId) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    val badge = feature.codeBadge ?: if (feature.number < 100) "#${feature.number}" else "PRO"
    val missingReqs = guide.requiresFeatures.filterNot { config.isEnabled(it) }
    val activeConflicts = guide.conflictsWith.filter { config.isEnabled(it) }
    val targetTheme = when (feature) {
        PremiumFeatureId.AGSL_LIQUID_REFRACTION,
        PremiumFeatureId.CHROMATIC_DISPERSION -> AppThemeId.LIQUID_GLASS
        PremiumFeatureId.LAVA_HEAT_DISTORTION -> AppThemeId.LAVA_HOT
        else -> AppThemeId.entries.firstOrNull { feature.matchesTheme(it) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        icon = {
            Icon(
                imageVector = if (missingReqs.isNotEmpty() || activeConflicts.isNotEmpty()) Icons.Rounded.WarningAmber else Icons.Rounded.Info,
                contentDescription = null,
                tint = if (missingReqs.isNotEmpty() || activeConflicts.isNotEmpty()) Color(0xFFFFB74D) else theme.primary
            )
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = CircleShape, color = theme.primary.copy(alpha = 0.2f)) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = theme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                PrismText(feature.title, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "HOW IT WORKS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = theme.primary
                )
                Text(
                    text = guide.howItWorks,
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textPrimary
                )

                if (guide.requiresFeatures.isNotEmpty() || !guide.requiresNote.isNullOrBlank()) {
                    HorizontalDivider(color = theme.borderColor.copy(alpha = 0.3f))
                    Text(
                        text = "REQUIREMENTS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (missingReqs.isNotEmpty()) Color(0xFFFFB74D) else theme.accent
                    )
                    guide.requiresFeatures.forEach { req ->
                        val isOn = config.isEnabled(req)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isOn) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = if (isOn) Color(0xFF69F0AE) else Color(0xFFFFB74D),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${req.title} (${if (isOn) "ON" else "OFF"})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = theme.textPrimary
                                )
                            }
                            if (!isOn) {
                                TextButton(onClick = { onEnableFeature(req) }) {
                                    Text("Turn ON", color = theme.primary, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    guide.requiresNote?.let { note ->
                        Text(text = note, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                    }
                    if (targetTheme != null && activeTheme != targetTheme && config.isThemeAllowed(targetTheme)) {
                        TextButton(
                            onClick = { onApplyTheme(targetTheme) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp), tint = theme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("Apply ${targetTheme.title}", color = theme.primary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (guide.conflictsWith.isNotEmpty() || !guide.conflictNote.isNullOrBlank()) {
                    HorizontalDivider(color = theme.borderColor.copy(alpha = 0.3f))
                    Text(
                        text = "CONFLICTS / OVERLAP",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (activeConflicts.isNotEmpty()) Color(0xFFFF8A80) else theme.textSecondary
                    )
                    guide.conflictNote?.let { note ->
                        Text(text = note, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                    }
                    activeConflicts.forEach { conflict ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${conflict.title} is ON",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF8A80),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { onDisableFeature(conflict) }) {
                                Text("Turn OFF", color = Color(0xFFFF8A80), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("feature_notice_close_btn")
            ) {
                Text("Close", color = theme.primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun AdminLoginGate(
    biometricAllowed: Boolean,
    onUnlocked: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val bioAvailable = remember(context) { BiometricHelper.canUseBiometric(context) }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .testTag("admin_gate_back_btn")
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
        }

        PrismSurfaceCard(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(theme.primary.copy(alpha = 0.20f))
                        .border(1.4.dp, theme.borderColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Admin Gate",
                        tint = theme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                PrismText(
                    text = "Premium Features Admin",
                    style = MaterialTheme.typography.titleLarge,
                    isHeroTitle = true
                )
                Text(
                    text = "Enter Admin credentials or unlock with Fingerprint to customize all premium themes & features.",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textSecondary
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; errorText = null },
                    label = { Text("Admin Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_username_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorText = null },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )

                errorText?.let { err ->
                    Text(
                        text = err,
                        color = Color(0xFFFF5252),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                PrismActionButton(
                    label = "Unlock Admin Panel",
                    icon = Icons.Rounded.LockOpen,
                    onClick = {
                        if (AdminAuthHelper.verifyAdminCredentials(username, password)) {
                            errorText = null
                            onUnlocked()
                        } else {
                            errorText = "Invalid username or password. Please try again."
                        }
                    },
                    filled = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_login_submit_btn")
                )

                if (biometricAllowed) {
                    PrismActionButton(
                        label = if (bioAvailable) "Unlock with Fingerprint" else "Fingerprint Unavailable",
                        icon = Icons.Rounded.Fingerprint,
                        onClick = {
                            if (activity == null || !bioAvailable) {
                                onShowMessage("No fingerprint/biometric enrolled on this device — use email & password.")
                            } else {
                                BiometricHelper.authenticate(
                                    activity = activity,
                                    title = "Mr Player 2.0 Admin",
                                    subtitle = "Verify fingerprint to enter Premium Features",
                                    negativeButtonText = "Use Password",
                                    onSuccess = {
                                        onShowMessage("Admin unlocked via fingerprint")
                                        onUnlocked()
                                    },
                                    onError = { msg -> errorText = msg }
                                )
                            }
                        },
                        filled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_fingerprint_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultPinConfigDialog(
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    var primaryPin by remember { mutableStateOf("") }
    var decoyPin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        icon = { Icon(Icons.Rounded.Security, contentDescription = null, tint = theme.primary) },
        title = { PrismText("Vault & Decoy PINs", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Leave blank to keep existing PIN. Primary opens real hidden vault folders; Decoy opens an empty safe vault.",
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textSecondary
                )
                OutlinedTextField(
                    value = primaryPin,
                    onValueChange = { if (it.length <= 8) primaryPin = it.filter { c -> c.isDigit() } },
                    label = { Text("New Primary PIN (digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = decoyPin,
                    onValueChange = { if (it.length <= 8) decoyPin = it.filter { c -> c.isDigit() } },
                    label = { Text("New Decoy PIN (digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(primaryPin, decoyPin) }) {
                Text("Save", color = theme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = theme.textSecondary)
            }
        }
    )
}
