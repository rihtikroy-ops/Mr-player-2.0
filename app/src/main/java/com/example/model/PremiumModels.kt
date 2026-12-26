package com.example.model

import java.security.MessageDigest

enum class PremiumCategory(val title: String) {
    THEMES("Premium Live Themes"),
    INTERACTION("UI Physics & Effects"),
    PLAYBACK("Pro Playback & Audio"),
    SECURITY_MENUS("Vault, Macros & Wall"),
    NEXT_GEN_VISUALS("Next-Gen Shaders & 144fps"),
    NEXT_GEN_CONTROLS("Next-Gen Player, Search & UI")
}

enum class PremiumFeatureId(
    val number: Int,
    val title: String,
    val subtitle: String,
    val category: PremiumCategory,
    val codeBadge: String? = null,
    val defaultOff: Boolean = false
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
    ),

    // Next-Gen Visual Shaders & 144fps Pipeline (default OFF — manually enable in Admin Panel)
    AGSL_LIQUID_REFRACTION(
        number = 201,
        title = "AGSL Liquid Glass Refraction",
        subtitle = "True SDF rounded-lens refraction shader on Liquid Glass (API 33+)",
        category = PremiumCategory.NEXT_GEN_VISUALS,
        codeBadge = "V1",
        defaultOff = true
    ),
    CHROMATIC_DISPERSION(
        number = 202,
        title = "Physical Chromatic Dispersion",
        subtitle = "RGB prism color edge fringing across glass optics (API 33+)",
        category = PremiumCategory.NEXT_GEN_VISUALS,
        codeBadge = "V2",
        defaultOff = true
    ),
    PIPELINE_144FPS_LAYERS(
        number = 204,
        title = "144fps Zero-Jank Pipeline",
        subtitle = "Optimized LazyColumn contentType recycling & GPU layer tuning",
        category = PremiumCategory.NEXT_GEN_VISUALS,
        codeBadge = "V4",
        defaultOff = true
    ),
    NATIVE_REFRESH_RATE_LOCK(
        number = 205,
        title = "Native Display Refresh-Rate Lock",
        subtitle = "Requests highest 90/120/144Hz mode supported by your display",
        category = PremiumCategory.NEXT_GEN_VISUALS,
        codeBadge = "V5",
        defaultOff = true
    ),
    LAVA_HEAT_DISTORTION(
        number = 207,
        title = "Lava Magma Heat Distortion",
        subtitle = "Per-pixel rising thermal shimmer shader on Lava Hot theme (API 33+)",
        category = PremiumCategory.NEXT_GEN_VISUALS,
        codeBadge = "V7",
        defaultOff = true
    ),
    ANIMATED_ICON_MORPHING(
        number = 215,
        title = "Animated Vector Icon Morphing",
        subtitle = "Spring morph transitions on Play/Pause, Lock, Expand & FAB icons",
        category = PremiumCategory.NEXT_GEN_VISUALS,
        codeBadge = "V15",
        defaultOff = true
    ),

    // Next-Gen Playback, Search & UI Controls (default OFF — manually enable in Admin Panel)
    SEEKBAR_FRAME_PREVIEW(
        number = 301,
        title = "Seekbar Hover Frame Preview",
        subtitle = "Floating LRU-cached video frame thumbnail while scrubbing",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "F1",
        defaultOff = true
    ),
    SMART_RESUME_PROGRESS(
        number = 311,
        title = "Smart Resume & Progress Bar",
        subtitle = "Auto-saves playback position & shows Resume bar on media cards",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "F11",
        defaultOff = true
    ),
    HOLD_2X_TURBO_SPEED(
        number = 313,
        title = "Hold Right Side 2.0x Turbo",
        subtitle = "Press & hold right 35% of player for instant 2.0x turbo speed",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "F13",
        defaultOff = true
    ),
    UNIFIED_SEARCH_HISTORY(
        number = 324,
        title = "Unified Search + Recent History",
        subtitle = "Floating search card with persistent clearable history chips",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "C4",
        defaultOff = true
    ),
    MORPHING_LIQUID_PILL_MENU(
        number = 331,
        title = "Morphing Liquid Pill Menu",
        subtitle = "Animated liquid glass pill actions inside the expanding FAB menu",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "U1",
        defaultOff = true
    ),
    RADIAL_THUMB_ARC_MENU(
        number = 334,
        title = "Radial Thumb-Arc Quick Menu",
        subtitle = "Curved one-handed fan menu in the video player overlay",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "U4",
        defaultOff = true
    ),
    SLIDING_GLASS_TABS(
        number = 337,
        title = "Segmented Sliding Glass Tabs",
        subtitle = "Fluid spring blob gliding across Folders / Videos / Music / Streams",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "U7",
        defaultOff = true
    ),
    EXPANDING_FAB_FAN(
        number = 341,
        title = "Expanding Floating Action Fan",
        subtitle = "Bottom-right floating + menu for folders, files, streams & tools",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "U11",
        defaultOff = true
    ),
    HOLD_TO_DELETE_BUTTON(
        number = 344,
        title = "Hold-to-Delete Safety Button",
        subtitle = "1-second circular progress ring button prevents accidental deletes",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "U14",
        defaultOff = true
    ),
    THEME_TACTILE_CHIPS(
        number = 345,
        title = "Theme-Shaped Tactile Chips",
        subtitle = "Lava, liquid crystal & neon shaped option chips in Settings",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "U15",
        defaultOff = true
    ),
    INLINE_EXPANDABLE_DRAWERS(
        number = 346,
        title = "Inline Expandable Settings Drawers",
        subtitle = "Collapsible spring drawers organizing Player Settings cleanly",
        category = PremiumCategory.NEXT_GEN_CONTROLS,
        codeBadge = "U16",
        defaultOff = true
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
            get() = entries.filterNot { it.defaultOff }.map { it.name }.toSet()

        val allNames: Set<String>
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

    fun missingRequirementsFor(feature: PremiumFeatureId): List<PremiumFeatureId> =
        feature.guide().requiresFeatures.filterNot { isEnabled(it) }

    fun activeConflictsFor(feature: PremiumFeatureId): List<PremiumFeatureId> =
        feature.guide().conflictsWith.filter { isEnabled(it) }
}

data class PremiumFeatureGuide(
    val howItWorks: String,
    val requiresFeatures: List<PremiumFeatureId> = emptyList(),
    val requiresNote: String? = null,
    val conflictsWith: List<PremiumFeatureId> = emptyList(),
    val conflictNote: String? = null
)

fun PremiumFeatureId.guide(): PremiumFeatureGuide = when (this) {
    PremiumFeatureId.THEME_LIQUID_GLASS -> PremiumFeatureGuide(
        howItWorks = "Unlocks the Liquid Glass live theme (#5) in Themes Studio with transparent fluid glass surfaces reacting to touch.",
        requiresNote = "Tap 'Apply Theme' below or select #5 Liquid Glass in Themes Studio. Disabling switches active theme back to Frosty Freeze."
    )
    PremiumFeatureId.THEME_LAVA_HOT -> PremiumFeatureGuide(
        howItWorks = "Unlocks the Lava Hot live theme (#6) featuring volcanic basalt cracks and molten magma glow.",
        requiresNote = "Tap 'Apply Theme' below or select #6 Lava Hot in Themes Studio. Disabling switches active theme back to Frosty Freeze."
    )
    PremiumFeatureId.THEME_ANIMATED_UI -> PremiumFeatureGuide(
        howItWorks = "Unlocks the Fully Animated live theme (#4) with living aurora ribbons and kinetic card borders.",
        requiresNote = "Tap 'Apply Theme' below or select #4 Fully Animated in Themes Studio."
    )
    PremiumFeatureId.THEME_THUNDERSTORM -> PremiumFeatureGuide(
        howItWorks = "Unlocks Thunderstorm UI (#11) with storm clouds, slanted raindrops, and periodic lightning flashes.",
        requiresNote = "Tap 'Apply Theme' below or select it in Themes Studio."
    )
    PremiumFeatureId.THEME_FERROFLUID -> PremiumFeatureGuide(
        howItWorks = "Unlocks Magnetic Ferrofluid (#12) with obsidian liquid-chrome spikes that react to sound pulses.",
        requiresNote = "Optional: Enable Ambient Beat Sync in Settings (microphone permission) for live music spike pulsing."
    )
    PremiumFeatureId.THEME_MERCURY_METAL -> PremiumFeatureGuide(
        howItWorks = "Unlocks Mercury Liquid Metal (#13) with T-1000 silver puddles and morphing metallic sheen.",
        requiresNote = "Tap 'Apply Theme' below or select it in Themes Studio."
    )
    PremiumFeatureId.THEME_PHOENIX_EMBER -> PremiumFeatureGuide(
        howItWorks = "Unlocks Phoenix Ember Ash (#14) with charred basalt cracks, rising golden embers, and ash drift.",
        requiresNote = "Tap 'Apply Theme' below or select it in Themes Studio."
    )
    PremiumFeatureId.THEME_LIVING_MOSS -> PremiumFeatureGuide(
        howItWorks = "Unlocks Living Moss Raindrop (#15) with emerald botanical glass and sliding water droplets.",
        requiresNote = "Tap 'Apply Theme' below or select it in Themes Studio."
    )
    PremiumFeatureId.GYRO_PARALLAX -> PremiumFeatureGuide(
        howItWorks = "Uses your phone's real gravity/accelerometer sensor to shift and tilt Library/Settings cards in subtle 3D depth. Adjust intensity right below.",
        requiresNote = "Device must have a hardware gravity or accelerometer sensor. Runs in GPU layer phase with zero jank."
    )
    PremiumFeatureId.GRAVITY_FOLDER_PILE -> PremiumFeatureGuide(
        howItWorks = "Opens an interactive physics sandbox where your media folders tumble, collide, and bounce with phone tilt.",
        requiresNote = "Launch via Quick Launch 'Gravity' button above or the Library '+' / FAB menu."
    )
    PremiumFeatureId.XRAY_HOVER_PREVIEW -> PremiumFeatureGuide(
        howItWorks = "Previews a folder's media filmstrip without opening the folder. Launch from the Library '+' menu or U11 FAB Fan.",
        requiresNote = "Requires at least one media folder scanned in your Library."
    )
    PremiumFeatureId.COLOR_BLEED_EDGE -> PremiumFeatureGuide(
        howItWorks = "Draws a breathing HDR halo along screen borders matching your active theme colors and live music energy. Adjust intensity below.",
        requiresNote = "Shown on Library, Themes & Settings screens (hidden inside full-screen video player for clean cinema viewing)."
    )
    PremiumFeatureId.ELASTIC_SCROLL_SQUISH -> PremiumFeatureGuide(
        howItWorks = "Applies a springy jelly scale bounce to Library lists while scrolling.",
        requiresNote = "Scroll Folders, Videos, Music, or Streams to feel the elastic bounce."
    )
    PremiumFeatureId.PINCH_TO_MORPH -> PremiumFeatureGuide(
        howItWorks = "Two-finger pinch outward/inward on the Library smoothly switches List ↔ 2-Grid ↔ 3-Grid.",
        requiresNote = "Works on Folders, Videos & Music tabs with two-finger pinch gesture."
    )
    PremiumFeatureId.BOOST_CLARITY_HDR -> PremiumFeatureGuide(
        howItWorks = "Adds a 'Clarity HDR' toggle inside the Player 3-dot (⋮) menu for instant vibrancy and edge contrast sheen.",
        requiresNote = "Open any video and tap the top-right 3-dot menu (⋮) → Clarity HDR."
    )
    PremiumFeatureId.VOLUME_OVERLOAD_300 -> PremiumFeatureGuide(
        howItWorks = "Adds 'Vol+ Overload (0–300%)' inside the Player 3-dot (⋮) menu using Android's real LoudnessEnhancer. Set max ceiling slider below.",
        requiresNote = "Depends on device audiofx HAL support. Audio above 200% may distort small phone speakers."
    )
    PremiumFeatureId.BIOMETRIC_STEALTH_VAULT -> PremiumFeatureGuide(
        howItWorks = "Protects locked folders behind Fingerprint + Primary PIN. Entering the Decoy PIN opens an empty safe vault.",
        requiresNote = "Tap 'Change Vault / Decoy PINs' below to customize. Enrolled fingerprint is required for biometric unlock."
    )
    PremiumFeatureId.GESTURE_MACRO_STUDIO -> PremiumFeatureGuide(
        howItWorks = "Lets you remap Double-Tap Left, Double-Tap Right, and Long-Press actions in the Player. Launch via Quick Launch 'Macros'.",
        conflictsWith = listOf(PremiumFeatureId.HOLD_2X_TURBO_SPEED),
        conflictNote = "If F13 (Hold 2.0x Turbo) is ON, long-pressing the right 35% of the video triggers 2.0x speed instead of your Long-Press macro. Left/center still run your macro."
    )
    PremiumFeatureId.TIMELINE_CALENDAR_WALL -> PremiumFeatureGuide(
        howItWorks = "Groups all your videos and music chronologically by Year & Month for visual browsing.",
        requiresNote = "Launch via Quick Launch 'Calendar' button above or the Library '+' / FAB menu."
    )
    PremiumFeatureId.AGSL_LIQUID_REFRACTION -> PremiumFeatureGuide(
        howItWorks = "Runs a real GPU AGSL Signed-Distance-Field rounded-lens refraction shader across Liquid Glass backgrounds.",
        requiresFeatures = listOf(PremiumFeatureId.THEME_LIQUID_GLASS),
        requiresNote = "Requires Android 13+ (API 33+) AND active theme set to #5 Liquid Glass. Safely skipped on older Android versions."
    )
    PremiumFeatureId.CHROMATIC_DISPERSION -> PremiumFeatureGuide(
        howItWorks = "Splits Red/Green/Blue wavelengths along Liquid Glass lens rims for physical prism edge fringing.",
        requiresFeatures = listOf(PremiumFeatureId.THEME_LIQUID_GLASS),
        requiresNote = "Requires Android 13+ (API 33+) AND active theme set to #5 Liquid Glass. Safely skipped on older Android versions."
    )
    PremiumFeatureId.PIPELINE_144FPS_LAYERS -> PremiumFeatureGuide(
        howItWorks = "Enables typed LazyColumn contentType view recycling across Library tabs so scrolling stays silky-smooth at high refresh rates.",
        requiresNote = "Zero visual downside — safe to keep ON with all themes and features."
    )
    PremiumFeatureId.NATIVE_REFRESH_RATE_LOCK -> PremiumFeatureGuide(
        howItWorks = "Requests the highest native refresh rate (90Hz / 120Hz / 144Hz) supported by your phone's display via DisplayManager.",
        requiresNote = "Works only on displays supporting >60Hz modes. May slightly increase battery usage."
    )
    PremiumFeatureId.LAVA_HEAT_DISTORTION -> PremiumFeatureGuide(
        howItWorks = "Runs a per-pixel AGSL rising thermal heat-wave shader across Lava Hot basalt backgrounds.",
        requiresFeatures = listOf(PremiumFeatureId.THEME_LAVA_HOT),
        requiresNote = "Requires Android 13+ (API 33+) AND active theme set to #6 Lava Hot. Safely skipped on older Android versions."
    )
    PremiumFeatureId.ANIMATED_ICON_MORPHING -> PremiumFeatureGuide(
        howItWorks = "Adds spring rotation/scale morph transitions to Play/Pause, Lock, FAB, Radial menu & Expandable Drawer icons.",
        requiresNote = "Applies automatically across supported animated icons — works with every theme."
    )
    PremiumFeatureId.SEEKBAR_FRAME_PREVIEW -> PremiumFeatureGuide(
        howItWorks = "Shows a floating LRU-cached thumbnail frame right above the player seekbar whenever you scrub local videos.",
        requiresNote = "Works independently even if text Seek Watermark is OFF. Local videos only (remote HTTP streams do not expose offline frames)."
    )
    PremiumFeatureId.SMART_RESUME_PROGRESS -> PremiumFeatureGuide(
        howItWorks = "Saves playback position every ~5 seconds while playing and draws a subtle Resume progress bar on media cards.",
        requiresNote = "Keep 'Resume Playback' ON in Settings so videos automatically continue where you stopped."
    )
    PremiumFeatureId.HOLD_2X_TURBO_SPEED -> PremiumFeatureGuide(
        howItWorks = "Press and hold the right 35% of the video screen for instant 2.0x turbo speed; release to snap back to normal speed.",
        conflictsWith = listOf(PremiumFeatureId.GESTURE_MACRO_STUDIO),
        conflictNote = "Overrides Gesture Macro Studio (#59) Long-Press on the right 35% of the screen. Left/center areas still trigger your macro."
    )
    PremiumFeatureId.UNIFIED_SEARCH_HISTORY -> PremiumFeatureGuide(
        howItWorks = "Upgrades the Library search box into a floating unified card with persistent clearable Recent Search History chips.",
        requiresNote = "Tap the Search icon in Library header to see and manage recent searches."
    )
    PremiumFeatureId.MORPHING_LIQUID_PILL_MENU -> PremiumFeatureGuide(
        howItWorks = "Styles the Expanding FAB actions as morphing liquid glass pills.",
        requiresFeatures = listOf(PremiumFeatureId.EXPANDING_FAB_FAN),
        requiresNote = "REQUIRED: U11 (Expanding Floating Action Fan) must be ON, otherwise this pill menu will never be shown."
    )
    PremiumFeatureId.RADIAL_THUMB_ARC_MENU -> PremiumFeatureGuide(
        howItWorks = "Shows a curved one-handed fan button at bottom-right of the Player overlay for quick Speed, Rotate, HDR, Tracks & Lock access.",
        requiresNote = "Works alongside the clean 3-dot (⋮) player menu. Hidden automatically in PiP or locked mode."
    )
    PremiumFeatureId.SLIDING_GLASS_TABS -> PremiumFeatureGuide(
        howItWorks = "Replaces Library FilterChips with a spring-gliding liquid pill tab bar across Folders, Videos, Music & Streams.",
        requiresNote = "Visible on the main Library home screen (hidden while inside an opened folder)."
    )
    PremiumFeatureId.EXPANDING_FAB_FAN -> PremiumFeatureGuide(
        howItWorks = "Shows a bottom-right floating '+' fan menu on Library for Add Folder, Pick File, Stream URL, Vault, Calendar, Gravity & X-Ray Peek.",
        requiresNote = "Automatically lifts above the active MiniPlayer when playing, and hides during multi-select mode."
    )
    PremiumFeatureId.HOLD_TO_DELETE_BUTTON -> PremiumFeatureGuide(
        howItWorks = "Replaces the Delete confirmation button with a 1-second circular hold-ring button to prevent accidental deletions.",
        requiresNote = "Long-hold any file/folder (or tap Checklist icon) → select items → tap Delete to see it."
    )
    PremiumFeatureId.THEME_TACTILE_CHIPS -> PremiumFeatureGuide(
        howItWorks = "Upgrades Settings option chips into theme-shaped lava rock, crystal glass, or neon plasma tactile chips.",
        requiresNote = "Visible inside Settings (Double-Tap Seek, EQ Presets, etc.). Looks most dramatic on Lava Hot, Liquid Glass & Neon Glow."
    )
    PremiumFeatureId.INLINE_EXPANDABLE_DRAWERS -> PremiumFeatureGuide(
        howItWorks = "Organizes Player Settings into clean collapsible spring-animated drawers to reduce scrolling clutter.",
        requiresNote = "Open the Settings tab to expand/collapse each category drawer."
    )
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
