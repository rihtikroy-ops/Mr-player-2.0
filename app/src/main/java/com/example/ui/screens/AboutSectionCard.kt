package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.theme.LocalPrismTheme

private const val CREATOR_NAME = "Sajan Rana"
private const val CREATOR_EMAIL = "sajanrana602@gmail.com"
private const val CREATOR_PHONE = "+91 7449689173"

@Composable
fun AboutSectionCard(
    updateRepo: String,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val context = LocalContext.current
    var showFeatures by remember { mutableStateOf(true) }
    var showThemes by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(false) }
    var showPremium by remember { mutableStateOf(false) }
    var showUx by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }

    val cleanRepo = updateRepo.trim()
        .removePrefix("https://github.com/")
        .removePrefix("http://github.com/")
        .trim('/')
    val repoUrl = if (cleanRepo.contains('/') && !cleanRepo.contains(' ')) {
        "https://github.com/$cleanRepo"
    } else ""

    val launchSafe: (Intent, String) -> Unit = { intent, errorMsg ->
        val ok = runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
        if (!ok) onShowMessage(errorMsg)
    }

    PrismSurfaceCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("about_section_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // App Identity & Version Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.primary.copy(alpha = if (theme.liquidEnabled) 0.24f else 0.18f))
                        .border(1.2.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = "Mr Player 2.0",
                        tint = theme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    PrismText(
                        text = "Mr Player 2.0",
                        style = MaterialTheme.typography.titleLarge,
                        isHeroTitle = true
                    )
                    Text(
                        text = "4K HDR Media Studio • Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textSecondary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = theme.primary.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = theme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Creator Details
            Text(
                text = "CREATOR & CONTACT",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = theme.primary
            )

            AboutInfoRow(
                icon = Icons.Rounded.Person,
                label = "Creator",
                value = CREATOR_NAME,
                onClick = null,
                testTag = "about_creator_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.Email,
                label = "Email",
                value = CREATOR_EMAIL,
                trailingIcon = Icons.Rounded.OpenInNew,
                onClick = {
                    launchSafe(
                        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CREATOR_EMAIL")),
                        "No email app found on this device."
                    )
                },
                testTag = "about_email_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.Phone,
                label = "Phone",
                value = CREATOR_PHONE,
                trailingIcon = Icons.Rounded.OpenInNew,
                onClick = {
                    launchSafe(
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:+917449689173")),
                        "No dialer app found on this device."
                    )
                },
                testTag = "about_phone_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.Public,
                label = "GitHub Repository",
                value = if (repoUrl.isNotBlank()) repoUrl else "https://github.com/rihtikroy-ops/Mr-player-2.0",
                trailingIcon = Icons.Rounded.OpenInNew,
                onClick = {
                    val target = if (repoUrl.isNotBlank()) repoUrl else "https://github.com/rihtikroy-ops/Mr-player-2.0"
                    launchSafe(
                        Intent(Intent.ACTION_VIEW, Uri.parse(target)),
                        "Could not open GitHub repository link."
                    )
                },
                testTag = "about_github_row"
            )

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Languages, Engine & Build Stack
            Text(
                text = "BUILT WITH & TECHNOLOGY",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = theme.primary
            )

            AboutInfoRow(
                icon = Icons.Rounded.Code,
                label = "Language & Build Toolchain",
                value = "Kotlin 2.4.21 • AGP 9.1.1 • Gradle Kotlin DSL • Version Catalog TOML • minSdk 24 / targetSdk 36 / compileSdk 36",
                onClick = null,
                testTag = "about_language_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.Info,
                label = "UI, Shaders & Architecture",
                value = "Jetpack Compose (Material 3) • MVVM (ViewModel + StateFlow) • AGSL RuntimeShaders (API 33+) • GPU Canvas Shaders • 36 Kotlin Modules",
                onClick = null,
                testTag = "about_ui_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.PlayCircle,
                label = "Media, Codecs & Storage",
                value = "Media3 ExoPlayer 1.5.1 • Jellyfin FFmpeg Audio Decoder 1.5.0+1 (AC3 / E-AC3 / AC-4 / AAC3 / DTS / TrueHD / FLAC / Opus) • DataStore Preferences • MediaStore & SAF • Coil + LruCache • JSON Cold-Start Cache",
                onClick = null,
                testTag = "about_engine_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.AutoAwesome,
                label = "Security, Sensors & Refresh",
                value = "AndroidX BiometricPrompt (Fingerprint) • SHA-256 Constant-Time Hashing • SensorManager Parallax & Gravity Physics • Native 90/120/144Hz Display Mode Control",
                onClick = null,
                testTag = "about_ai_row"
            )

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Expandable Core Features Overview
            ExpandableAboutHeader(
                icon = Icons.Rounded.AutoAwesome,
                title = "Core Features & Codec Engine",
                expanded = showFeatures,
                onClick = { showFeatures = !showFeatures },
                testTag = "about_features_toggle"
            )
            AnimatedVisibility(visible = showFeatures) {
                Column(
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val features = listOf(
                        "Fast 2-Phase Library Engine: Instant cold-start JSON disk cache followed by Phase-1 MediaStore scan and Phase-2 deep .dot hidden folder scan (.secret, .nomedia, SD cards & SAF).",
                        "Multi-Select File Manager: Long-hold any folder/file (haptic feedback) or tap Checklist icon to open the floating Copy, Move (with inline New Folder creation), and Delete action bar.",
                        "Universal Audio & Video Codec Engine: Hardware 4K video decoding paired with bundled Jellyfin Media3 FFmpeg audio decoder for AC3, E-AC3 (Dolby Digital Plus / Atmos core), AC-4, AAC / HE-AAC / AAC3 / ADTS, DTS, DTS-HD, TrueHD, WMA, ALAC, FLAC, and Opus.",
                        "Audio FX & Playback Service: Foreground MediaSession background playback, 5-band Equalizer presets (Flat, HDR Cinema, Bass Turbo, Vocal Crisp, Concert, Night), Bass Boost, LoudnessEnhancer (up to 300% Overload), Sleep Timer & A-B Loop.",
                        "Network Streaming & Updates: Play HLS (.m3u8), MP4, MKV, MP3 live URLs and check GitHub releases directly inside Settings → Updates & Releases."
                    )
                    features.forEach { line -> BulletLine(text = line) }
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Expandable 14 Live Themes Catalog
            ExpandableAboutHeader(
                icon = Icons.Rounded.Info,
                title = "All 14 Live Themes (+1 Coming Soon)",
                expanded = showThemes,
                onClick = { showThemes = !showThemes },
                testTag = "about_themes_toggle"
            )
            AnimatedVisibility(visible = showThemes) {
                Column(
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val themes = listOf(
                        "Standard (Always Available): 1. Flat Color Pro (full color/gradient/depth/corner editor) • 2. Neon Glow (pitch-dark HDR electric cyan/magenta/lime) • 3. Frosty Freeze (glacial crystal glass) • 7. Custom Studio (gallery image & tint per UI slot) • 8. Ambient Music (beat-reactive color sync) • 9. Sunset Tropical (golden-hour coral glass).",
                        "PRO Themes (Admin Panel Controlled): 4. Fully Animated (living aurora ribbons & kinetic controls) • 5. Liquid Glass (clear fluid glass reacting to touch + optional AGSL refraction/dispersion) • 6. Lava Hot (cracked volcanic basalt rock tabs/folders + molten magma glow + optional heat distortion) • 11. Thunderstorm UI (#4) • 12. Magnetic Ferrofluid (#5) • 13. Mercury Liquid Metal (#8) • 14. Phoenix Ember Ash (#9) • 15. Living Moss Raindrop (#11).",
                        "Slot 10: Reserved holographic Coming Soon theme. Every theme supports custom per-theme wallpaper image overrides and instant Reset Theme."
                    )
                    themes.forEach { line -> BulletLine(text = line) }
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Expandable Buttons, Menus & Settings Options
            ExpandableAboutHeader(
                icon = Icons.Rounded.Code,
                title = "Buttons, Menus, Tabs & Settings Options",
                expanded = showControls,
                onClick = { showControls = !showControls },
                testTag = "about_controls_toggle"
            )
            AnimatedVisibility(visible = showControls) {
                Column(
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val controls = listOf(
                        "Navigation Chrome: Bottom Navigation Bar (phones) / Navigation Rail (tablets & foldables ≥600dp) with Library & Settings tabs — Themes Studio lives cleanly inside Settings.",
                        "Library Header & Quick Buttons: + Add Menu (Add Folder, Pick File, Stream URL, Vault, Calendar, Gravity, X-Ray Peek), Search Toggle, Select Mode Checklist, View Mode (List / Compact / 2-Grid / 3-Grid independently for Folders & Files), Info Fields Tune Sheet (Size, Count, File Types, Created Date, 48h NEW Badge, Last Opened, Full Path), and Hidden .dot Folder Eye Toggle.",
                        "Library Tabs & Dock: Folders, Videos, Music & Streams tabs (classic FilterChips or U7 Sliding Glass Blob when enabled), MiniPlayer Dock (shows only while actively playing in background & auto-hides when paused), and Floating Copy/Move/Delete Selection Bar.",
                        "Clutter-Free Player & 3-Dot (⋮) Menu: Clean cinema layout with Back, Title/HDR badges, and a single sleek 3-dot menu (PiP, Audio/Subtitles, Rotate, Speed 0.25x–4.0x, Aspect Ratio, EQ, A-B Loop, Sleep Timer, HDR Boost, Clarity HDR PRO, Vol+ Overload 0–300% PRO). Bottom bar holds Seekbar (+ independent F1 Frame Preview), Lock/Prev/Play-Pause/Next/Repeat.",
                        "Crash-Safe Player Gestures: Tap to toggle controls, Double-Tap Left/Right/Center (customizable seek 5s/10s/15s/30s or macros), Horizontal Swipe live seek with delta watermark, Left Brightness Swipe, Right Volume Swipe (guarded against DND SecurityException, fixed-volume devices, NaN values & IPC spam).",
                        "Settings Controls: Show Hidden .dot Folders, All Files Access prompt (Android 11+), Background Play, Auto Floating PiP, Auto-Rotate by Video, Seek Watermark, Touch Slide Gestures, 4K HDR Vivid Boost, Double-Tap Seek Chips, Ambient Beat Sync (MIC permission), EQ Preset Chips, Bass Boost Slider, Themes Studio, Reset Theme, Premium Features Admin, GitHub Update Checker & About."
                    )
                    controls.forEach { line -> BulletLine(text = line) }
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Expandable 36 Premium Features Admin Panel Catalog
            ExpandableAboutHeader(
                icon = Icons.Rounded.AutoAwesome,
                title = "Premium Admin Panel (All 36 Controlled Features)",
                expanded = showPremium,
                onClick = { showPremium = !showPremium },
                testTag = "about_premium_toggle"
            )
            AnimatedVisibility(visible = showPremium) {
                Column(
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val prem = listOf(
                        "Security Gate & Live Notice System: Protected by owner credentials (SHA-256 constant-time hash) and optional Fingerprint. Enabling ANY feature pops up a dismissible Notice dialog explaining how it works, required ON features/themes/API levels, and any gesture overlaps — with one-tap 'Turn ON / Turn OFF' buttons plus an ⓘ info button and inline warning badges on every row.",
                        "8 PRO Live Themes: Liquid Glass, Lava Hot, Fully Animated, Thunderstorm (#4), Ferrofluid (#5), Mercury Metal (#8), Phoenix Ember (#9), Living Moss (#11).",
                        "11 Interactive, Playback & Security PRO Tools: Gyroscope Parallax (#25 with slider), Gravity Folder Pile (#26 physics sandbox), X-Ray Folder Peek (#28 filmstrip), Color-Bleed Edge Lighting (#29 with slider), Elastic Scroll Squish (#30), Pinch-to-Morph Layout (#32), Boost Clarity HDR (#39 in ⋮ menu), Volume Overload 0–300% (#40 in ⋮ menu with ceiling slider), Biometric Stealth Vault (#49 with Primary & Decoy PINs), Gesture Macro Studio (#59), Time-Line Calendar Wall (#60).",
                        "17 Next-Gen Shaders, Playback & UI Upgrades (ALL default OFF — enable manually in Admin Panel): V1 AGSL Liquid Glass Refraction • V2 Physical Chromatic Dispersion • V4 144fps contentType Pipeline • V5 Native 90/120/144Hz DisplayManager Refresh Lock • V7 Lava Magma Heat Distortion • V15 Animated Vector Icon Morphing • F1 Independent Seekbar Hover Frame Preview • F11 Smart Resume & Progress Bar • F13 Hold Right-Side 2.0x Turbo Speed • C4 Unified Search + Recent History • U1 Morphing Liquid Pill Menu (requires U11) • U4 Radial Thumb-Arc Quick Menu • U7 Segmented Sliding Glass Tabs • U11 Expanding Floating Action Fan • U14 Hold-to-Delete 1s Ring Button • U15 Theme-Shaped Tactile Chips • U16 Inline Expandable Settings Drawers."
                    )
                    prem.forEach { line -> BulletLine(text = line) }
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Expandable UI / UX Architecture
            ExpandableAboutHeader(
                icon = Icons.Rounded.Info,
                title = "UI / UX Design & Performance Architecture",
                expanded = showUx,
                onClick = { showUx = !showUx },
                testTag = "about_ux_toggle"
            )
            AnimatedVisibility(visible = showUx) {
                Column(
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val ux = listOf(
                        "Edge-to-Edge Adaptive Layout: Full WindowInsets.safeDrawing support, fluid BoxWithConstraints sizing, NavigationRail on tablets/foldables, and minimum 48dp touch targets across buttons, icons & seekbars.",
                        "Zero-Blur Transparent Readability: Uses pure GPU multi-stop Canvas shaders and optional API 33+ AGSL RuntimeShaders (zero Modifier.blur() haze or frosted boxes around text) for razor-sharp contrast on every wallpaper.",
                        "Draw-Phase Animation Engine: Single shared LocalPrismAnimPhase driving live borders, molten cracks, liquid glints, lightning & aurora particles strictly in draw/graphicsLayer phase for butter-smooth frame pacing.",
                        "Clean Modular Codebase: 36 focused Kotlin files across model/, data/, player/, ui/theme/, ui/components/, and ui/screens/, paired with 12 drawable assets (adaptive icon + HDR theme wallpapers)."
                    )
                    ux.forEach { line -> BulletLine(text = line) }
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Expandable How to Operate & Rebuild Guide
            ExpandableAboutHeader(
                icon = Icons.Rounded.MenuBook,
                title = "How to Operate & Rebuild from GitHub",
                expanded = showGuide,
                onClick = { showGuide = !showGuide },
                testTag = "about_guide_toggle"
            )
            AnimatedVisibility(visible = showGuide) {
                Column(
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val steps = listOf(
                        "Permissions & Hidden Files: Allow Media & All Files Access once so .dot hidden folders and AC3/EAC3/AAC3 media load automatically.",
                        "Copy / Move / Delete: Long-hold any folder or file (or tap Checklist icon) to open Copy / Move / Delete. Enable U14 in Admin Panel for 1-second Hold-to-Delete protection.",
                        "Player & Gestures: Double-tap sides to seek, swipe horizontally for watermark seek, swipe left/right vertically for brightness/volume, enable F1/F13/U4 in Admin Panel for frame preview, right-side hold 2.0x turbo, and radial arc menu.",
                        "Admin Panel Control: Open Settings → Premium Features, verify with Admin credentials or Fingerprint, and manually toggle any of the 36 features (or tap Disable Next-Gen to reset all 17 V/F/C/U toggles).",
                        "Clone & Rebuild: git clone https://github.com/rihtikroy-ops/Mr-player-2.0.git → Open in Android Studio (JDK 17+, AGP 9.1.1) → Gradle Sync (Version Catalog libs.versions.toml) → Run on Android 7.0+ (minSdk 24)."
                    )
                    steps.forEachIndexed { idx, step ->
                        BulletLine(text = "${idx + 1}. $step")
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = "© Mr Player 2.0 • Created by $CREATOR_NAME",
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary
            )
        }
    }
}

@Composable
private fun AboutInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: (() -> Unit)?,
    testTag: String,
    trailingIcon: ImageVector? = null
) {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = theme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = theme.textPrimary
            )
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = "Open $label",
                tint = theme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ExpandableAboutHeader(
    icon: ImageVector,
    title: String,
    expanded: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = theme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        PrismText(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (expanded) "Collapse $title" else "Expand $title",
            tint = theme.textSecondary
        )
    }
}

@Composable
private fun BulletLine(text: String) {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = theme.primary,
            modifier = Modifier.padding(end = 8.dp, top = 1.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = theme.textSecondary
        )
    }
}
