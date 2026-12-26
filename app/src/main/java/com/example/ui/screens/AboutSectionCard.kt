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
                label = "Programming Language",
                value = "Kotlin (Android SDK • Gradle Kotlin DSL • Version Catalog TOML)",
                onClick = null,
                testTag = "about_language_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.Info,
                label = "UI & Architecture",
                value = "Jetpack Compose • Material Design 3 • MVVM • Coroutines & StateFlow • GPU Canvas Shaders",
                onClick = null,
                testTag = "about_ui_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.PlayCircle,
                label = "Media, Codecs & Storage",
                value = "Media3 ExoPlayer 1.5 • FFmpeg Audio Decoder (AC3 / E-AC3 / AC-4 / AAC3 / DTS / TrueHD) • DataStore • MediaStore & SAF • Coil LruCache • JSON Cold-Start Cache",
                onClick = null,
                testTag = "about_engine_row"
            )
            AboutInfoRow(
                icon = Icons.Rounded.AutoAwesome,
                label = "Security & Sensors",
                value = "AndroidX BiometricPrompt (Fingerprint) • SHA-256 Admin & Vault Hashing • Accelerometer/Gravity Sensor Parallax & Physics Engine",
                onClick = null,
                testTag = "about_ai_row"
            )

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Expandable Features Overview
            ExpandableAboutHeader(
                icon = Icons.Rounded.AutoAwesome,
                title = "All Features, Themes & Buttons in Mr Player 2.0",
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
                        "Fast 2-Phase Library Engine: Instant cold-start JSON cache (<15ms) followed by Phase-1 MediaStore scan and Phase-2 deep .dot hidden folder scan (.secret, .nomedia, SD cards & SAF).",
                        "Multi-Select File Manager: Long-hold any folder/file (with haptic feedback) or tap Checklist icon to reveal floating Copy, Move (with inline New Folder), and Delete bar.",
                        "Universal Audio & Video Codec Engine: Hardware 4K video decoding paired with bundled Jellyfin Media3 FFmpeg audio decoder for AC3, E-AC3 (Dolby Digital Plus / Atmos core), AC-4, AAC/HE-AAC/AAC3, ADTS, DTS, DTS-HD, TrueHD, WMA, ALAC, FLAC, and Opus with codec/channel track badges.",
                        "Separate Folder & File View Modes (List, Compact List, 2-Grid, 3-Grid) plus customizable metadata toggles (Size, Count, Types, Created Date, 48h NEW badge, Last Opened, full Path).",
                        "14 Live HDR Themes Studio: Flat Color Pro, Neon Glow, Frosty Freeze, Custom Studio, Ambient Music Beat Sync, Sunset Tropical + 8 PRO Themes (Fully Animated, Liquid Glass, Lava Hot, Live Thunderstorm UI, Magnetic Ferrofluid, Mercury Liquid Metal, Phoenix Ember Ash, Living Moss Raindrop) — all with per-theme custom wallpaper overrides.",
                        "Premium Features Admin Panel: Protected by Admin credentials and Android Fingerprint (BiometricPrompt) so only the owner can enable/disable any PRO theme or feature and tune live intensity sliders.",
                        "PRO Interactive & Physics Tools: Gyroscope Parallax Depth (#25), Tactile Gravity Folder Pile (#26), X-Ray Folder Peek (#28), Color-Bleed Edge Lighting (#29), Elastic Scroll Squish (#30), and Two-Finger Pinch-to-Morph Layout (#32).",
                        "PRO Playback & Security Tools: One-tap Boost Clarity HDR (#39), Smart Volume Overload Slider 0–300% using LoudnessEnhancer (#40), Biometric Stealth Vault with real & Decoy PIN (#49), Gesture Macro Studio (#59), and Time-Line Calendar Wall (#60).",
                        "Core Player Controls: Auto-Rotate by Video Orientation (overrides phone Auto-Rotate OFF), Background Play Service, Auto Floating PiP, Seek Watermark Delta, Brightness/Volume swipes, Speed (0.25x–4.0x), A-B Loop, Sleep Timer, 5-Band EQ & Bass Boost, Stream URLs, and GitHub APK Update Checker."
                    )
                    features.forEach { line ->
                        BulletLine(text = line)
                    }
                }
            }

            HorizontalDivider(color = theme.borderColor.copy(alpha = 0.35f))

            // Expandable How to Operate Guide
            ExpandableAboutHeader(
                icon = Icons.Rounded.MenuBook,
                title = "How to Operate (Quick Guide)",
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
                        "Library & Hidden Folders: Grant Media & All Files Access once so .dot folders and AC3/EAC3/AAC3 files appear automatically. Use View Mode & Tune icons to customize layout and visible metadata.",
                        "Copy / Move / Delete: Long-hold any folder or file (or tap the Select Checklist button) to activate the bottom Copy / Move / Delete action bar.",
                        "Quick Tools (+ Menu): Tap + at top-right to open files (including AC3/EAC3/AAC3), add SAF folders, play live streams, or launch X-Ray Peek, Calendar Wall, Gravity Folder Pile, and Stealth Vault.",
                        "Pinch-to-Morph Layout: Use two fingers inside the Library to smoothly switch between List, 2-Column Grid, and 3-Column Grid.",
                        "Video Player Controls: Double-tap left/right or long-press (customizable in Gesture Macro Studio), swipe horizontally for watermark seek, swipe left/right sides for brightness/volume, tap Clarity for HDR boost, or Vol+ for 0–300% Overload Boost.",
                        "Themes & Premium Admin: Open Settings → Themes Studio to switch live themes & custom wallpapers. Open Settings → Premium Features and verify with Admin credentials or Fingerprint to enable/disable PRO themes, adjust parallax/edge glow/overload sliders, configure Vault PINs, and customize Gesture Macros."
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
