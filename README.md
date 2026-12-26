# Mr Player 2.0

A modern **Kotlin + Jetpack Compose (Material 3)** 4K HDR media player for Android with bundled **FFmpeg software audio decoding (AC3, E-AC3, AC-4, AAC/AAC3, DTS, TrueHD)**, deep hidden `.dot` folder scanning, **14 live GPU-Canvas themes**, optional **API 33+ AGSL shaders**, multi-select file management, and a **Biometric-protected Premium Features Admin Panel (36 toggleable features)**.

- **Creator:** Sajan Rana
- **Email:** `sajanrana602@gmail.com`
- **Phone:** `+91 7449689173`
- **Version:** `1.0` (`versionCode = 1`, `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`)
- **Application ID:** `com.aistudio.mrcoder.kxmpzq` (`namespace = com.example`)
- **GitHub Repository:** https://github.com/rihtikroy-ops/Mr-player-2.0.git
- **Live Dev App URL:** https://ais-dev-v6w2wdn63e6kob3l3xm5pv-727876561245.asia-southeast1.run.app
- **Shared App URL:** https://ais-pre-v6w2wdn63e6kob3l3xm5pv-727876561245.asia-southeast1.run.app

---

## Clone & Rebuild Identically in Android Studio

```bash
git clone https://github.com/rihtikroy-ops/Mr-player-2.0.git
cd Mr-player-2.0
```

1. Open **Android Studio** (Meerkat / Ladybug or newer with **JDK 17+**).
2. Click **File → Open** and select the cloned `Mr-player-2.0` root directory.
3. Let Gradle sync automatically using `gradle/libs.versions.toml` (Version Catalog) — **no manual secrets or `local.properties` edits are required to build**.
4. Connect any Android 7.0+ (`minSdk 24`) device or emulator and click **Run** (or run `./gradlew :app:assembleDebug`).
5. **Release Note:** For your own Play Store / production APK, configure `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables (never commit private keystores or plaintext passwords).

---

## Build Stack & Exact Dependency Versions

| Layer | Technology / Version |
|---|---|
| Language & Gradle | Kotlin `2.4.21`, AGP `9.1.1`, KSP `2.3.14`, Gradle Kotlin DSL, Version Catalog TOML |
| UI Framework | Jetpack Compose (`BOM 2024.09.00`), Material 3, Adaptive Navigation Bar / Rail |
| State & Persistence | MVVM (`ViewModel` + `StateFlow`), Coroutines `1.10.2`, DataStore Preferences `1.1.7`, JSON Cold-Start Cache |
| Media & Codecs | Media3 ExoPlayer `1.5.1` (HLS/Session/UI/Common) + Jellyfin `media3-ffmpeg-decoder:1.5.0+1` |
| Audio Formats | **AC3, E-AC3 (Dolby Digital Plus / Atmos core), AC-4, AAC / HE-AAC / AAC3 / ADTS, DTS, DTS-HD, TrueHD, WMA, ALAC, FLAC, Opus** |
| Images & Files | Coil Compose `2.7.0`, `LruCache` frame preview & thumbnail cache, `MediaStore`, `DocumentFile` (SAF), optional `MANAGE_EXTERNAL_STORAGE` |
| Security & Sensors | AndroidX `biometric:1.1.0` (`BiometricPrompt`), SHA-256 constant-time hash gates, `SensorManager` tilt/gravity physics |
| Graphics & Shaders | Zero-blur GPU Canvas engine + API 33+ AGSL `RuntimeShader` (Liquid Refraction, Chromatic Dispersion, Lava Heat Shimmer) |

---

## Project Structure (36 Kotlin Modules + 12 Drawable Assets)

```text
app/src/main/
├── AndroidManifest.xml
├── res/
│   ├── values/strings.xml                     # app_name = "Mr Player 2.0"
│   └── drawable/                              # Adaptive icon + 9 HDR theme wallpapers + hero art
└── java/com/example/
    ├── PrismXApp.kt                           # Application entry
    ├── MainActivity.kt                        # Edge-to-edge host, permissions, V5 refresh lock, V15 morph provider, nav bar/rail
    ├── model/
    │   ├── PrismModels.kt                     # AppThemeId (14 live + 1 slot), settings, view modes, EQ, aspect ratios
    │   └── PremiumModels.kt                   # All 36 PremiumFeatureId toggles, AdminAuthHelper (SHA-256), macros, vault config
    ├── data/
    │   ├── PreferencesRepository.kt           # DataStore persistence (themes, settings, resume map, recent searches, premium config)
    │   ├── MediaScannerRepository.kt          # 2-phase scanner (JSON cache + MediaStore + deep .dot hidden folders + SAF)
    │   ├── MediaFileOpsRepository.kt          # Real Copy / Move / Create Folder / Delete file operations
    │   └── AppUpdateChecker.kt                # GitHub release update checker
    ├── player/
    │   ├── SharedPlayerBridge.kt              # Single shared ExoPlayer bridge, optimistic seek guard, A-B loop, sleep timer
    │   ├── PrismPlaybackService.kt            # Foreground MediaSession background playback service
    │   └── AudioFxController.kt               # 5-band Equalizer, BassBoost, LoudnessEnhancer (0–300% boost)
    └── ui/
        ├── MainViewModel.kt                   # App state, 2-phase refresh, F11 smart resume, search history, theme/admin actions
        ├── theme/
        │   ├── PrismThemeEngine.kt            # Theme specs, colors, brushes, custom slot & wallpaper overrides
        │   └── Typography.kt
        ├── components/
        │   ├── AgslShaderEngine.kt            # V1, V2, V5, V7, V15 (API 33+ RuntimeShaders, refresh-rate lock, MorphingIcon)
        │   ├── FramePreviewHelper.kt          # F1 LRU-cached video frame preview card
        │   ├── NextGenControls.kt             # U1, U4, U7, U11, U14, U15, U16, C4 reusable UI controls
        │   ├── PrismEffects.kt                # PrismBackdrop zero-blur GPU Canvas + optional AGSL shader modifiers
        │   ├── ThemedControls.kt              # PrismSurfaceCard, PrismText, PrismMediaProgressBar (48dp target, optimistic seek)
        │   ├── FolderTransitionOverlay.kt     # Animated lava crack / liquid glass / aurora folder enter transitions
        │   ├── BiometricHelper.kt             # AndroidX BiometricPrompt wrapper
        │   ├── MediaThumbnailView.kt          # Video/audio thumbnail loader
        │   └── FormatUtils.kt                 # Duration, size, date & display path formatting
        └── screens/
            ├── LibraryScreen.kt               # Folders/Videos/Music/Streams, C4/U7/U11/U1/U14/V4 gated controls, pinch-to-morph
            ├── LibraryCards.kt                # Folder/Media List & Grid cards + F11 watch progress bar & Resume label
            ├── LibrarySelectionBar.kt         # Floating Copy/Move/Delete bar, Destination dialog, DeleteConfirmDialog (U14)
            ├── LibraryViewMenus.kt            # View mode & display field customization dialogs
            ├── PlayerScreen.kt                # Hardware video surface, gestures, F1/F13/U4/V15, PiP, auto-rotate, overload boost
            ├── PlayerOverlays.kt              # Watermark seek HUD, brightness/volume gauges, audio visualizer, track/EQ dialogs
            ├── SettingsScreen.kt              # Drawers (U16), tactile chips (U15), hidden folders, audio FX, themes, updates, about
            ├── ThemesScreen.kt                # 14 live themes grid + per-theme custom wallpaper picker
            ├── ThemeEditors.kt                # Flat Color Pro & Custom Studio slot editors
            ├── PremiumFeaturesScreen.kt       # Biometric/SHA-256 Admin Login Gate + all 36 ON/OFF toggles & sliders
            ├── PremiumToolsScreens.kt         # Biometric Stealth Vault, Gesture Macro Studio, Calendar Wall, Gravity Folder Pile
            ├── UpdatesSectionCard.kt          # GitHub releases checker UI
            └── AboutSectionCard.kt            # Complete creator, tech stack, themes, controls, 36 premium features & guide
```

---

## Complete Feature & Theme Catalog

### 14 Live HDR Themes (+ Slot 10 Coming Soon)
- **Standard:** `1. Flat Color Pro`, `2. Neon Glow`, `3. Frosty Freeze`, `7. Custom Studio`, `8. Ambient Music Beat Sync`, `9. Sunset Tropical`
- **PRO (Admin Panel Controlled):** `4. Fully Animated`, `5. Liquid Glass`, `6. Lava Hot`, `11. Thunderstorm UI (#4)`, `12. Magnetic Ferrofluid (#5)`, `13. Mercury Liquid Metal (#8)`, `14. Phoenix Ember Ash (#9)`, `15. Living Moss Raindrop (#11)`
- Every theme supports custom gallery **wallpaper overrides** per theme.

### Core Buttons, Menus & Player Options
- **Library:** `+` Quick Menu (Add Folder, Pick File, Stream URL, Vault, Calendar, Gravity, X-Ray Peek), Search, Checklist Multi-Select, View Mode (`List / Compact / 2-Grid / 3-Grid` separately for Folders & Files), Metadata Tune Sheet (`Size, Count, File Types, Created Date, 48h NEW Badge, Last Opened, Path`), Hidden `.dot` Folder Toggle, **Auto-Hiding MiniPlayer Dock** (hidden when paused so the folder list stays clean), Floating Copy / Move / Inline New Folder / Delete bar.
- **Clutter-Free Player (`⋮` 3-Dot Menu):** Clean top bar with Back, Title/HDR badges, and a single sleek **3-dot menu** containing Floating PiP, Audio/Subtitle Tracks, Manual Rotate, Speed (`0.25x–4.0x`), Aspect Ratio (`Fit/Fill/Zoom/16:9/4:3`), 5-Band EQ & Bass Boost, A-B Loop, Sleep Timer, HDR Boost, Clarity HDR (PRO), and Vol+ Overload `0–300%` (PRO). Bottom transport bar has independent F1 Seekbar Frame Preview, Lock/Prev/Play-Pause/Next/Repeat, and crash-safe vertical brightness/volume swipe gestures.
- **Settings:** Show Hidden `.dot` Folders, All Files Access prompt, Background Play, Auto PiP, Auto-Rotate by Video, Seek Watermark, Touch Slide Gestures, 4K HDR Vivid Boost, Double-Tap Seek Duration (`5s/10s/15s/30s`), Ambient Beat Sync, EQ Presets, Bass Boost Slider, Themes Studio, Reset Theme, Premium Features Admin Panel, GitHub Update Checker & About.

### Premium Features Admin Panel (All 36 Features + Live Notice & Conflict Checker)
Protected by **Admin Credentials (SHA-256 hash — no plaintext stored in UI/docs)** and **Android Fingerprint (`BiometricPrompt`)**. Enabling **any** feature automatically pops up a dismissible **Feature Notice Dialog** explaining how it works, required ON dependencies/themes/API levels, and any gesture overlaps (with one-tap **Turn ON / Turn OFF** fix buttons, plus an `ⓘ` info icon and inline amber/red warning badges on every row):
- **8 PRO Themes:** Liquid Glass, Lava Hot, Fully Animated, Thunderstorm (`#4`), Ferrofluid (`#5`), Mercury Metal (`#8`), Phoenix Ember (`#9`), Living Moss (`#11`)
- **11 Core PRO Tools:** Gyroscope Parallax (`#25`), Gravity Folder Pile (`#26`), X-Ray Folder Peek (`#28`), Color-Bleed Edge Lighting (`#29`), Elastic Scroll Squish (`#30`), Pinch-to-Morph Layout (`#32`), Boost Clarity HDR (`#39` in `⋮` menu), Volume Overload `0–300%` (`#40` in `⋮` menu), Biometric Stealth Vault (`#49` Primary + Decoy PIN), Gesture Macro Studio (`#59`), Time-Line Calendar Wall (`#60`)
- **17 Next-Gen Upgrades (ALL default OFF — manually enable in Admin Panel):**
  - `V1` AGSL Liquid Glass Refraction (API 33+ & Liquid Glass) • `V2` Physical Chromatic Dispersion (API 33+ & Liquid Glass) • `V4` 144fps `contentType` Recycling Pipeline • `V5` Native 90/120/144Hz `DisplayManager` Refresh Lock • `V7` Lava Magma Heat Distortion (API 33+ & Lava Hot) • `V15` Animated Vector Icon Morphing
  - `F1` Independent Seekbar Hover Frame Preview • `F11` Smart Resume & Watch Progress Bar • `F13` Hold Right Side 2.0x Turbo Speed (overlaps `#59` right-edge long-press)
  - `C4` Unified Floating Search + Recent History Chips
  - `U1` Morphing Liquid Pill Menu (requires `U11`) • `U4` Radial Thumb-Arc Quick Menu • `U7` Segmented Sliding Glass Tabs • `U11` Expanding Floating Action Fan • `U14` Hold-to-Delete 1s Safety Ring Button • `U15` Theme-Shaped Tactile Chips • `U16` Inline Expandable Settings Drawers

### Key UI / UX & Reliability Principles
- **Edge-to-Edge & Adaptive:** Full `WindowInsets.safeDrawing`, Navigation Bar on phones / Navigation Rail on wide screens (`≥600dp`), `48dp` minimum touch targets on every interactive control.
- **Zero-Blur Crystal Readability:** Pure GPU multi-stop Canvas rendering + optional API 33+ AGSL shaders — no hazy frosted borders behind text.
- **Crash-Hardened Playback & Gestures:** Volume swipe guarded against DND `SecurityException`, fixed-volume devices, `NaN` floats & Binder IPC spam (step-deduplicated); sensor listeners, `BiometricManager`, `DisplayManager`, AGSL uniforms, and ExoPlayer calls safely guarded; optimistic live seek prevents backward slider snap-back.
