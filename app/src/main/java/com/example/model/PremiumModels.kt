package com.example.model

import java.security.MessageDigest

enum class PremiumCategory(val title: String) {
    THEMES("Premium Live Themes"),
    INTERACTION("UI Physics & Effects"),
    PLAYBACK("Pro Playback & Audio"),
    SECURITY_MENUS("Vault, Macros & Wall")
}

enum class PremiumFeatureId(
    val number: Int,
    val title: String,
    val subtitle: String,
    val category: PremiumCategory
) {
    // 3 Existing Premium Themes moved into Premium Features control
    THEME_LIQUID_GLASS(
        number = 101,
        title = "Liquid Glass Theme",
        subtitle = "Crystal-clear transparent fluid glass reacting to touch",
        category = PremiumCategory.THEMES
    ),
    THEME_LAVA_HOT(
        number = 102,
        title = "Lava Hot Theme",
        subtitle = "Volcanic basalt cracks & molten magma glow",
        category = PremiumCategory.THEMES
    ),
    THEME_ANIMATED_UI(
        number = 103,
        title = "Fully Animated Theme",
        subtitle = "Living aurora ribbons & kinetic controls",
        category = PremiumCategory.THEMES
    ),

    // 5 New Ultra-Realistic Premium Themes (#4, #5, #8, #9, #11)
    THEME_THUNDERSTORM(
        number = 4,
        title = "Live Thunderstorm UI",
        subtitle = "Storm clouds, slanted raindrop streaks & lightning flashes",
        category = PremiumCategory.THEMES
    ),
    THEME_FERROFLUID(
        number = 5,
        title = "Magnetic Ferrofluid",
        subtitle = "Obsidian liquid chrome spikes pulsing with sound",
        category = PremiumCategory.THEMES
    ),
    THEME_MERCURY_METAL(
        number = 8,
        title = "Mercury Liquid Metal",
        subtitle = "T-1000 silver puddles & morphing metallic sheen",
        category = PremiumCategory.THEMES
    ),
    THEME_PHOENIX_EMBER(
        number = 9,
        title = "Phoenix Ember Ash",
        subtitle = "Charred basalt, rising golden embers & ash drift",
        category = PremiumCategory.THEMES
    ),
    THEME_LIVING_MOSS(
        number = 11,
        title = "Living Moss Raindrop",
        subtitle = "Emerald botanical glass with sliding water droplets",
        category = PremiumCategory.THEMES
    ),

    // UI Physics & Visuals (#25, #26, #28, #29, #30, #32)
    GYRO_PARALLAX(
        number = 25,
        title = "Gyroscope Parallax Depth",
        subtitle = "Tilt phone to shift cards in subtle 3D depth",
        category = PremiumCategory.INTERACTION
    ),
    GRAVITY_FOLDER_PILE(
        number = 26,
        title = "Gravity Folder Pile",
        subtitle = "Interactive physics sandbox where folders tumble & bounce",
        category = PremiumCategory.INTERACTION
    ),
    XRAY_HOVER_PREVIEW(
        number = 28,
        title = "X-Ray Folder Peek",
        subtitle = "Preview a folder's media filmstrip without opening it",
        category = PremiumCategory.INTERACTION
    ),
    COLOR_BLEED_EDGE(
        number = 29,
        title = "Color-Bleed Edge Lighting",
        subtitle = "Breathing HDR halo around screen edges matching media",
        category = PremiumCategory.INTERACTION
    ),
    ELASTIC_SCROLL_SQUISH(
        number = 30,
        title = "Elastic Scroll Squish",
        subtitle = "Springy jelly bounce on cards while scrolling lists",
        category = PremiumCategory.INTERACTION
    ),
    PINCH_TO_MORPH(
        number = 32,
        title = "Pinch-to-Morph Layout",
        subtitle = "Two-finger pinch morphs List ↔ 2-Grid ↔ 3-Grid",
        category = PremiumCategory.INTERACTION
    ),

    // Playback & Controls (#39, #40)
    BOOST_CLARITY_HDR(
        number = 39,
        title = "Boost Clarity HDR Button",
        subtitle = "One-tap live contrast, sharpness & vibrancy enhancer",
        category = PremiumCategory.PLAYBACK
    ),
    VOLUME_OVERLOAD_300(
        number = 40,
        title = "Volume Overload 0–300%",
        subtitle = "Cool blue to molten red boost with real LoudnessEnhancer",
        category = PremiumCategory.PLAYBACK
    ),

    // Rare Menus & Security (#49, #59, #60)
    BIOMETRIC_STEALTH_VAULT(
        number = 49,
        title = "Biometric Stealth Vault",
        subtitle = "Fingerprint + Primary PIN vault & empty Decoy PIN mode",
        category = PremiumCategory.SECURITY_MENUS
    ),
    GESTURE_MACRO_STUDIO(
        number = 59,
        title = "Gesture Macro Studio",
        subtitle = "Remap double-tap & long-press player gestures",
        category = PremiumCategory.SECURITY_MENUS
    ),
    TIMELINE_CALENDAR_WALL(
        number = 60,
        title = "Time-Line Calendar Wall",
        subtitle = "Browse videos & music grouped by Year & Month",
        category = PremiumCategory.SECURITY_MENUS
    );

    fun matchesTheme(themeId: AppThemeId): Boolean = when (this) {
        THEME_LIQUID_GLASS -> themeId == AppThemeId.LIQUID_GLASS
        THEME_LAVA_HOT -> themeId == AppThemeId.LAVA_HOT
        THEME_ANIMATED_UI -> themeId == AppThemeId.ANIMATED_UI
        THEME_THUNDERSTORM -> themeId == AppThemeId.THUNDERSTORM
        THEME_FERROFLUID -> themeId == AppThemeId.FERROFLUID
        THEME_MERCURY_METAL -> themeId == AppThemeId.MERCURY_METAL
        THEME_PHOENIX_EMBER -> themeId == AppThemeId.PHOENIX_EMBER
        THEME_LIVING_MOSS -> themeId == AppThemeId.LIVING_MOSS
        else -> false
    }

    companion object {
        fun forTheme(themeId: AppThemeId): PremiumFeatureId? =
            entries.firstOrNull { it.matchesTheme(themeId) }

        val defaultEnabledNames: Set<String>
            get() = entries.map { it.name }.toSet()
    }
}

enum class GestureMacroSlot(val label: String, val defaultAction: MacroAction) {
    DOUBLE_TAP_LEFT("Double-Tap Left", MacroAction.SKIP_BACK),
    DOUBLE_TAP_RIGHT("Double-Tap Right", MacroAction.SKIP_FORWARD),
    LONG_PRESS_PLAYER("Long-Press Screen", MacroAction.PLAY_PAUSE)
}

enum class MacroAction(val label: String) {
    SKIP_BACK("Skip Back"),
    SKIP_FORWARD("Skip Forward"),
    PLAY_PAUSE("Play / Pause"),
    MUTE_TOGGLE("Mute Toggle"),
    LOCK_SCREEN("Lock Controls"),
    NEXT_TRACK("Next Track"),
    PREV_TRACK("Previous Track"),
    CYCLE_ASPECT("Switch Aspect Ratio"),
    CYCLE_REPEAT("Cycle Repeat Mode"),
    BOOST_CLARITY("Toggle Clarity HDR"),
    BOOST_300_TOGGLE("Toggle 200% Audio Boost")
}

data class PremiumConfig(
    val enabledFeatures: Set<String> = PremiumFeatureId.defaultEnabledNames,
    val parallaxIntensity: Float = 0.65f,
    val edgeLightIntensity: Float = 0.68f,
    val maxVolumeBoostPercent: Int = 300,
    val vaultPrimaryPinHash: String = AdminAuthHelper.sha256("2580"),
    val vaultDecoyPinHash: String = AdminAuthHelper.sha256("0000"),
    val vaultLockedFolderPaths: Set<String> = emptySet(),
    val gestureMacros: Map<String, String> = GestureMacroSlot.entries.associate {
        it.name to it.defaultAction.name
    },
    val biometricAdminEnabled: Boolean = true
) {
    fun isEnabled(feature: PremiumFeatureId): Boolean = feature.name in enabledFeatures

    fun isThemeAllowed(themeId: AppThemeId): Boolean {
        val gate = PremiumFeatureId.forTheme(themeId) ?: return true
        return isEnabled(gate)
    }

    fun macroFor(slot: GestureMacroSlot): MacroAction {
        val raw = gestureMacros[slot.name]
        return MacroAction.entries.firstOrNull { it.name == raw } ?: slot.defaultAction
    }

    val enabledCount: Int get() = PremiumFeatureId.entries.count { it.name in enabledFeatures }
}

/**
 * Local offline credential verification using SHA-256 digests so no plaintext
 * password is ever rendered in UI strings, logs, or About documentation.
 */
object AdminAuthHelper {
    const val ADMIN_USERNAME = "sajanrana602@gmail.com"
    private const val ADMIN_PASS_HASH =
        "cfaece144a22c8643ba0cb26f8dddd15edeb2544ba46f2bf9b618c28903c306b"

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyAdminCredentials(username: String, password: String): Boolean {
        val userOk = username.trim().equals(ADMIN_USERNAME, ignoreCase = true)
        val passHash = sha256(password)
        return userOk && constantTimeEquals(passHash, ADMIN_PASS_HASH)
    }

    fun verifyPin(pin: String, expectedHash: String): Boolean {
        if (pin.isBlank()) return false
        return constantTimeEquals(sha256(pin.trim()), expectedHash)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }
}
