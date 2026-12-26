# Mr Player 2.0

A modern **Kotlin + Jetpack Compose (Material 3)** 4K HDR media player for Android with bundled **FFmpeg software audio decoding (AC3, E-AC3, AC-4, AAC/AAC3, DTS, TrueHD)**, hidden `.dot` folder scanning, **14 live GPU-Canvas themes**, multi-select file management, and a **Biometric-protected Premium Features Admin Panel**.

- **Creator:** Sajan Rana
- **Email:** sajanrana602@gmail.com
- **Phone:** +91 7449689173
- **GitHub Repository:** https://github.com/rihtikroy-ops/Mr-player-2.0.git
- **Live Dev App URL:** https://ais-dev-v6w2wdn63e6kob3l3xm5pv-727876561245.asia-southeast1.run.app
- **Shared App URL:** https://ais-pre-v6w2wdn63e6kob3l3xm5pv-727876561245.asia-southeast1.run.app

## Clone & Open in Android Studio

```bash
git clone https://github.com/rihtikroy-ops/Mr-player-2.0.git
cd Mr-player-2.0
```

1. Open **Android Studio** (Meerkat / Ladybug or newer with JDK 17+ / Gradle Kotlin DSL support).
2. Click **File → Open** and select the cloned `Mr-player-2.0` root directory.
3. Let Gradle sync automatically (uses `gradle/libs.versions.toml` Version Catalog — no manual `local.properties` secrets required to build).
4. Click **Run** on any Android 7.0+ (`minSdk 24`) device or emulator.

## Core Architecture & Dependencies

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3, GPU Canvas Shaders (zero heavy full-screen blur)
- **State & Storage:** MVVM, `ViewModel` + `StateFlow`, `DataStore Preferences`, `MediaStore` + `SAF` (`DocumentFile`), `MANAGE_EXTERNAL_STORAGE` (optional for `.dot` hidden folders), instant JSON cold-start cache
- **Media Engine:** `androidx.media3:media3-exoplayer:1.5.1` + `org.jellyfin.media3:media3-ffmpeg-decoder:1.5.0+1` (software decoding for **AC3, E-AC3 / Dolby Digital Plus, AC-4, AAC / HE-AAC / AAC3 / ADTS, DTS, DTS-HD, TrueHD, WMA, ALAC, FLAC, Opus**)
- **Thumbnails:** Coil Compose + `LruCache` video frame & album art loader
- **Security & Sensors:** `androidx.biometric:biometric:1.1.0` (`BiometricPrompt`), SHA-256 hashed Admin & Vault gates, `SensorManager` accelerometer/gravity tilt engine

## Key Features

- **Fast 2-Phase Library Scanning:** Instant JSON disk cache + MediaStore Phase-1 + deep `.dot` hidden folders / SD card Phase-2.
- **Multi-Select File Operations:** Long-hold (haptic) or Select Checklist icon enables floating **Copy / Move (with inline New Folder) / Delete** bar.
- **Customizable View Modes & Info Fields:** List, Compact List, 2-Grid, 3-Grid with independent Folder/File toggles for size, file count, extensions, created date, 48h `NEW` badge, last opened, and full path.
- **14 Live HDR Themes:**
  - *Standard:* Flat Color Pro, Neon Glow, Frosty Freeze, Custom Studio, Ambient Music Beat Sync, Sunset Tropical
  - *Premium (Admin Controlled):* Fully Animated, Liquid Glass, Lava Hot, Live Thunderstorm UI (#4), Magnetic Ferrofluid (#5), Mercury Liquid Metal (#8), Phoenix Ember Ash (#9), Living Moss Raindrop (#11)
- **Premium Features (Admin Panel Protected via Credentials / Fingerprint):**
  - `#25` Gyroscope Parallax Depth Cards (live tilt intensity slider)
  - `#26` Tactile Gravity Folder Pile physics sandbox
  - `#28` X-Ray Folder Peek filmstrip preview
  - `#29` Color-Bleed Edge Lighting HDR halo (live intensity slider)
  - `#30` Elastic Scroll Squish feedback
  - `#32` Two-Finger Pinch-to-Morph Layout (`List ↔ 2-Grid ↔ 3-Grid`)
  - `#39` One-Tap Boost Clarity HDR toggle inside Player
  - `#40` Smart Volume Overload Slider (`0–300%` blue → molten red via Android `LoudnessEnhancer`)
  - `#49` Biometric Stealth Vault (real Primary PIN + Fingerprint + empty Decoy PIN)
  - `#59` Gesture Macro Studio (remap Double-Tap Left/Right & Long-Press actions)
  - `#60` Time-Line Calendar Wall (media grouped by Year & Month)
