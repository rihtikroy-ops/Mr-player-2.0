package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeId
import com.example.model.CustomSlot
import com.example.model.CustomThemeConfig
import com.example.model.EqPreset
import com.example.model.FlatColorConfig
import com.example.model.LibraryDisplayOptions
import com.example.model.LibraryViewMode
import com.example.model.PlayerSettings
import com.example.model.PremiumConfig
import com.example.model.PremiumFeatureId
import com.example.model.GestureMacroSlot
import com.example.model.AdminAuthHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.prismDataStore by preferencesDataStore(name = "prismx_preferences")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ACTIVE_THEME = stringPreferencesKey("active_theme")

        // Player settings (Hidden folders ON by default per user spec!)
        val SHOW_HIDDEN = booleanPreferencesKey("show_hidden_folders")
        val BACKGROUND_PLAY = booleanPreferencesKey("background_play_enabled")
        val AUTO_PIP = booleanPreferencesKey("auto_pip_enabled")
        val AUTO_ROTATE_VIDEO = booleanPreferencesKey("auto_rotate_by_video")
        val AMBIENT_VIS = booleanPreferencesKey("ambient_visualizer_enabled")
        val SEEK_WATERMARK = booleanPreferencesKey("seek_watermark_enabled")
        val SWIPE_GESTURES = booleanPreferencesKey("swipe_gestures_enabled")
        val DOUBLE_TAP_SEC = intPreferencesKey("double_tap_seek_sec")
        val DEFAULT_SPEED = floatPreferencesKey("default_speed")
        val RESUME_PLAY = booleanPreferencesKey("resume_playback")
        val HDR_BOOST = booleanPreferencesKey("hdr_boost_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val BASS_BOOST = intPreferencesKey("bass_boost_strength")
        val LOUDNESS_BOOST = intPreferencesKey("loudness_boost_mb")

        // Library view modes & metadata display toggles
        val FOLDER_VIEW_MODE = stringPreferencesKey("folder_view_mode")
        val FILE_VIEW_MODE = stringPreferencesKey("file_view_mode")
        val DISP_SIZE = booleanPreferencesKey("disp_show_size")
        val DISP_COUNT = booleanPreferencesKey("disp_show_count")
        val DISP_TYPES = booleanPreferencesKey("disp_show_types")
        val DISP_CREATED = booleanPreferencesKey("disp_show_created")
        val DISP_NEW_BADGE = booleanPreferencesKey("disp_show_new_badge")
        val DISP_LAST_OPENED = booleanPreferencesKey("disp_show_last_opened")
        val DISP_PATH = booleanPreferencesKey("disp_show_path")
        val LAST_OPENED_ENTRIES = stringSetPreferencesKey("last_opened_entries")

        // Flat color studio
        val FLAT_PRIMARY = longPreferencesKey("flat_primary")
        val FLAT_SECONDARY = longPreferencesKey("flat_secondary")
        val FLAT_BG = longPreferencesKey("flat_bg")
        val FLAT_SURFACE = longPreferencesKey("flat_surface")
        val FLAT_CARD = longPreferencesKey("flat_card")
        val FLAT_TEXT = longPreferencesKey("flat_text")
        val FLAT_SUBTEXT = longPreferencesKey("flat_subtext")
        val FLAT_FOLDER = longPreferencesKey("flat_folder")
        val FLAT_SLIDER_ACTIVE = longPreferencesKey("flat_slider_active")
        val FLAT_SLIDER_TRACK = longPreferencesKey("flat_slider_track")
        val FLAT_GRAD_START = longPreferencesKey("flat_grad_start")
        val FLAT_GRAD_END = longPreferencesKey("flat_grad_end")
        val FLAT_USE_GRAD = booleanPreferencesKey("flat_use_grad")
        val FLAT_GRAD_ANGLE = floatPreferencesKey("flat_grad_angle")
        val FLAT_DEPTH = floatPreferencesKey("flat_depth")
        val FLAT_RADIUS = floatPreferencesKey("flat_radius")

        // Custom studio
        val CUST_BG_IMG = stringPreferencesKey("cust_bg_img")
        val CUST_BG_TINT = longPreferencesKey("cust_bg_tint")
        val CUST_HEADER_IMG = stringPreferencesKey("cust_header_img")
        val CUST_HEADER_COLOR = longPreferencesKey("cust_header_color")
        val CUST_FOOTER_IMG = stringPreferencesKey("cust_footer_img")
        val CUST_FOOTER_COLOR = longPreferencesKey("cust_footer_color")
        val CUST_BTN_IMG = stringPreferencesKey("cust_btn_img")
        val CUST_BTN_COLOR = longPreferencesKey("cust_btn_color")
        val CUST_FOLDER_IMG = stringPreferencesKey("cust_folder_img")
        val CUST_FOLDER_TINT = longPreferencesKey("cust_folder_tint")
        val CUST_MENU_IMG = stringPreferencesKey("cust_menu_img")
        val CUST_MENU_COLOR = longPreferencesKey("cust_menu_color")
        val CUST_SLIDER_ACTIVE = longPreferencesKey("cust_slider_active")
        val CUST_SLIDER_THUMB = longPreferencesKey("cust_slider_thumb")
        val CUST_SLIDER_TRACK = longPreferencesKey("cust_slider_track")
        val CUST_TEXT = longPreferencesKey("cust_text")

        // Saved folder trees & stream bookmarks
        val SAVED_FOLDERS = stringSetPreferencesKey("saved_folder_uris")
        val SAVED_STREAMS = stringSetPreferencesKey("saved_stream_entries")
        val UPDATE_REPO = stringPreferencesKey("update_github_repo")
        val THEME_BG_OVERRIDES = stringSetPreferencesKey("theme_bg_overrides")
        val RESUME_PREFIX = "resume_"
        val RESUME_MAP = stringSetPreferencesKey("resume_positions_map")
        val RECENT_SEARCHES = stringSetPreferencesKey("recent_search_history")

        // Premium Features & Admin Control Panel
        val PREM_ENABLED = stringSetPreferencesKey("prem_enabled_features")
        val PREM_PARALLAX = floatPreferencesKey("prem_parallax_intensity")
        val PREM_EDGE_LIGHT = floatPreferencesKey("prem_edge_light_intensity")
        val PREM_MAX_VOL_BOOST = intPreferencesKey("prem_max_vol_boost")
        val PREM_VAULT_PRIMARY_HASH = stringPreferencesKey("prem_vault_primary_hash")
        val PREM_VAULT_DECOY_HASH = stringPreferencesKey("prem_vault_decoy_hash")
        val PREM_VAULT_FOLDERS = stringSetPreferencesKey("prem_vault_folders")
        val PREM_MACROS = stringSetPreferencesKey("prem_gesture_macros")
        val PREM_BIOMETRIC_ADMIN = booleanPreferencesKey("prem_biometric_admin")
    }

    val activeThemeFlow: Flow<AppThemeId> = context.prismDataStore.data.map { prefs ->
        val raw = prefs[Keys.ACTIVE_THEME]
        AppThemeId.entries.firstOrNull { it.name == raw && !it.isComingSoon } ?: AppThemeId.FROSTY_GLASS
    }

    val settingsFlow: Flow<PlayerSettings> = context.prismDataStore.data.map { prefs ->
        PlayerSettings(
            showHiddenFolders = prefs[Keys.SHOW_HIDDEN] ?: true,
            backgroundPlayEnabled = prefs[Keys.BACKGROUND_PLAY] ?: true,
            autoPipEnabled = prefs[Keys.AUTO_PIP] ?: true,
            autoRotateByVideo = prefs[Keys.AUTO_ROTATE_VIDEO] ?: true,
            ambientVisualizerEnabled = prefs[Keys.AMBIENT_VIS] ?: true,
            seekWatermarkEnabled = prefs[Keys.SEEK_WATERMARK] ?: true,
            swipeGesturesEnabled = prefs[Keys.SWIPE_GESTURES] ?: true,
            doubleTapSeekSeconds = prefs[Keys.DOUBLE_TAP_SEC] ?: 10,
            defaultSpeed = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
            resumePlayback = prefs[Keys.RESUME_PLAY] ?: true,
            hdrBoostEnabled = prefs[Keys.HDR_BOOST] ?: true,
            eqPreset = EqPreset.entries.firstOrNull { it.name == prefs[Keys.EQ_PRESET] } ?: EqPreset.HDR_CINEMA,
            bassBoostStrength = prefs[Keys.BASS_BOOST] ?: 350,
            loudnessBoostMb = prefs[Keys.LOUDNESS_BOOST] ?: 0,
            folderViewMode = LibraryViewMode.entries.firstOrNull { it.name == prefs[Keys.FOLDER_VIEW_MODE] }
                ?: LibraryViewMode.LIST,
            fileViewMode = LibraryViewMode.entries.firstOrNull { it.name == prefs[Keys.FILE_VIEW_MODE] }
                ?: LibraryViewMode.LIST,
            displayOptions = LibraryDisplayOptions(
                showSize = prefs[Keys.DISP_SIZE] ?: true,
                showFileCount = prefs[Keys.DISP_COUNT] ?: true,
                showFileTypes = prefs[Keys.DISP_TYPES] ?: true,
                showCreatedDate = prefs[Keys.DISP_CREATED] ?: true,
                showNewBadge = prefs[Keys.DISP_NEW_BADGE] ?: true,
                showLastOpened = prefs[Keys.DISP_LAST_OPENED] ?: true,
                showPath = prefs[Keys.DISP_PATH] ?: true
            )
        )
    }

    val resumePositionsFlow: Flow<Map<String, Long>> = context.prismDataStore.data.map { prefs ->
        val rawSet = prefs[Keys.RESUME_MAP] ?: emptySet()
        buildMap {
            rawSet.forEach { entry ->
                val idx = entry.lastIndexOf('|')
                if (idx > 0) {
                    val id = entry.substring(0, idx)
                    val pos = entry.substring(idx + 1).toLongOrNull() ?: 0L
                    if (pos > 0L) put(id, pos)
                }
            }
        }
    }

    val recentSearchesFlow: Flow<List<String>> = context.prismDataStore.data.map { prefs ->
        val rawSet = prefs[Keys.RECENT_SEARCHES] ?: emptySet()
        rawSet.mapNotNull { entry ->
            val idx = entry.lastIndexOf('|')
            if (idx > 0) entry.substring(0, idx) to (entry.substring(idx + 1).toLongOrNull() ?: 0L)
            else null
        }.sortedByDescending { it.second }.map { it.first }.take(12)
    }

    val lastOpenedFlow: Flow<Map<String, Long>> = context.prismDataStore.data.map { prefs ->
        val rawSet = prefs[Keys.LAST_OPENED_ENTRIES] ?: emptySet()
        buildMap {
            rawSet.forEach { entry ->
                val idx = entry.lastIndexOf('|')
                if (idx > 0) {
                    val key = entry.substring(0, idx)
                    val ts = entry.substring(idx + 1).toLongOrNull() ?: 0L
                    if (ts > 0L) put(key, ts)
                }
            }
        }
    }

    val flatColorFlow: Flow<FlatColorConfig> = context.prismDataStore.data.map { p ->
        val d = FlatColorConfig()
        FlatColorConfig(
            primaryHex = p[Keys.FLAT_PRIMARY] ?: d.primaryHex,
            secondaryHex = p[Keys.FLAT_SECONDARY] ?: d.secondaryHex,
            backgroundHex = p[Keys.FLAT_BG] ?: d.backgroundHex,
            surfaceHex = p[Keys.FLAT_SURFACE] ?: d.surfaceHex,
            cardHex = p[Keys.FLAT_CARD] ?: d.cardHex,
            textHex = p[Keys.FLAT_TEXT] ?: d.textHex,
            subTextHex = p[Keys.FLAT_SUBTEXT] ?: d.subTextHex,
            folderHex = p[Keys.FLAT_FOLDER] ?: d.folderHex,
            sliderActiveHex = p[Keys.FLAT_SLIDER_ACTIVE] ?: d.sliderActiveHex,
            sliderTrackHex = p[Keys.FLAT_SLIDER_TRACK] ?: d.sliderTrackHex,
            gradientStartHex = p[Keys.FLAT_GRAD_START] ?: d.gradientStartHex,
            gradientEndHex = p[Keys.FLAT_GRAD_END] ?: d.gradientEndHex,
            useGradient = p[Keys.FLAT_USE_GRAD] ?: d.useGradient,
            gradientAngleDeg = p[Keys.FLAT_GRAD_ANGLE] ?: d.gradientAngleDeg,
            shadeDepthDp = p[Keys.FLAT_DEPTH] ?: d.shadeDepthDp,
            cornerRadiusDp = p[Keys.FLAT_RADIUS] ?: d.cornerRadiusDp
        )
    }

    val customThemeFlow: Flow<CustomThemeConfig> = context.prismDataStore.data.map { p ->
        val d = CustomThemeConfig()
        CustomThemeConfig(
            backgroundImagePath = p[Keys.CUST_BG_IMG],
            backgroundTintHex = p[Keys.CUST_BG_TINT] ?: d.backgroundTintHex,
            headerImagePath = p[Keys.CUST_HEADER_IMG],
            headerColorHex = p[Keys.CUST_HEADER_COLOR] ?: d.headerColorHex,
            footerImagePath = p[Keys.CUST_FOOTER_IMG],
            footerColorHex = p[Keys.CUST_FOOTER_COLOR] ?: d.footerColorHex,
            buttonImagePath = p[Keys.CUST_BTN_IMG],
            buttonColorHex = p[Keys.CUST_BTN_COLOR] ?: d.buttonColorHex,
            folderImagePath = p[Keys.CUST_FOLDER_IMG],
            folderTintHex = p[Keys.CUST_FOLDER_TINT] ?: d.folderTintHex,
            menuImagePath = p[Keys.CUST_MENU_IMG],
            menuColorHex = p[Keys.CUST_MENU_COLOR] ?: d.menuColorHex,
            sliderActiveHex = p[Keys.CUST_SLIDER_ACTIVE] ?: d.sliderActiveHex,
            sliderThumbHex = p[Keys.CUST_SLIDER_THUMB] ?: d.sliderThumbHex,
            sliderTrackHex = p[Keys.CUST_SLIDER_TRACK] ?: d.sliderTrackHex,
            textHex = p[Keys.CUST_TEXT] ?: d.textHex
        )
    }

    val savedFoldersFlow: Flow<Set<String>> = context.prismDataStore.data.map {
        it[Keys.SAVED_FOLDERS] ?: emptySet()
    }

    val savedStreamsFlow: Flow<Set<String>> = context.prismDataStore.data.map {
        it[Keys.SAVED_STREAMS] ?: emptySet()
    }

    val updateRepoFlow: Flow<String> = context.prismDataStore.data.map {
        it[Keys.UPDATE_REPO] ?: ""
    }

    val themeBgOverridesFlow: Flow<Map<String, String>> = context.prismDataStore.data.map { prefs ->
        val rawSet = prefs[Keys.THEME_BG_OVERRIDES] ?: emptySet()
        buildMap {
            rawSet.forEach { entry ->
                val idx = entry.indexOf('|')
                if (idx > 0) {
                    val k = entry.substring(0, idx)
                    val path = entry.substring(idx + 1)
                    if (path.isNotBlank() && File(path).exists()) put(k, path)
                }
            }
        }
    }

    val premiumConfigFlow: Flow<PremiumConfig> = context.prismDataStore.data.map { p ->
        val rawMacros = p[Keys.PREM_MACROS] ?: emptySet()
        val macroMap = GestureMacroSlot.entries.associate { it.name to it.defaultAction.name }.toMutableMap()
        rawMacros.forEach { entry ->
            val idx = entry.indexOf('|')
            if (idx > 0) {
                macroMap[entry.substring(0, idx)] = entry.substring(idx + 1)
            }
        }
        PremiumConfig(
            enabledFeatures = p[Keys.PREM_ENABLED] ?: PremiumFeatureId.defaultEnabledNames,
            parallaxIntensity = p[Keys.PREM_PARALLAX] ?: 0.65f,
            edgeLightIntensity = p[Keys.PREM_EDGE_LIGHT] ?: 0.68f,
            maxVolumeBoostPercent = p[Keys.PREM_MAX_VOL_BOOST] ?: 300,
            vaultPrimaryPinHash = p[Keys.PREM_VAULT_PRIMARY_HASH] ?: AdminAuthHelper.sha256("2580"),
            vaultDecoyPinHash = p[Keys.PREM_VAULT_DECOY_HASH] ?: AdminAuthHelper.sha256("0000"),
            vaultLockedFolderPaths = p[Keys.PREM_VAULT_FOLDERS] ?: emptySet(),
            gestureMacros = macroMap,
            biometricAdminEnabled = p[Keys.PREM_BIOMETRIC_ADMIN] ?: true
        )
    }

    suspend fun updatePremiumConfig(transform: (PremiumConfig) -> PremiumConfig) {
        context.prismDataStore.edit { p ->
            val rawMacros = p[Keys.PREM_MACROS] ?: emptySet()
            val macroMap = GestureMacroSlot.entries.associate { it.name to it.defaultAction.name }.toMutableMap()
            rawMacros.forEach { entry ->
                val idx = entry.indexOf('|')
                if (idx > 0) macroMap[entry.substring(0, idx)] = entry.substring(idx + 1)
            }
            val current = PremiumConfig(
                enabledFeatures = p[Keys.PREM_ENABLED] ?: PremiumFeatureId.defaultEnabledNames,
                parallaxIntensity = p[Keys.PREM_PARALLAX] ?: 0.65f,
                edgeLightIntensity = p[Keys.PREM_EDGE_LIGHT] ?: 0.68f,
                maxVolumeBoostPercent = p[Keys.PREM_MAX_VOL_BOOST] ?: 300,
                vaultPrimaryPinHash = p[Keys.PREM_VAULT_PRIMARY_HASH] ?: AdminAuthHelper.sha256("2580"),
                vaultDecoyPinHash = p[Keys.PREM_VAULT_DECOY_HASH] ?: AdminAuthHelper.sha256("0000"),
                vaultLockedFolderPaths = p[Keys.PREM_VAULT_FOLDERS] ?: emptySet(),
                gestureMacros = macroMap,
                biometricAdminEnabled = p[Keys.PREM_BIOMETRIC_ADMIN] ?: true
            )
            val next = transform(current)
            p[Keys.PREM_ENABLED] = next.enabledFeatures
            p[Keys.PREM_PARALLAX] = next.parallaxIntensity.coerceIn(0f, 1f)
            p[Keys.PREM_EDGE_LIGHT] = next.edgeLightIntensity.coerceIn(0f, 1f)
            p[Keys.PREM_MAX_VOL_BOOST] = next.maxVolumeBoostPercent.coerceIn(100, 300)
            p[Keys.PREM_VAULT_PRIMARY_HASH] = next.vaultPrimaryPinHash
            p[Keys.PREM_VAULT_DECOY_HASH] = next.vaultDecoyPinHash
            p[Keys.PREM_VAULT_FOLDERS] = next.vaultLockedFolderPaths
            p[Keys.PREM_MACROS] = next.gestureMacros.entries.map { "${it.key}|${it.value}" }.toSet()
            p[Keys.PREM_BIOMETRIC_ADMIN] = next.biometricAdminEnabled
        }
    }

    suspend fun setActiveTheme(themeId: AppThemeId) {
        if (themeId.isComingSoon) return
        context.prismDataStore.edit { it[Keys.ACTIVE_THEME] = themeId.name }
    }

    suspend fun updateSettings(transform: (PlayerSettings) -> PlayerSettings) {
        context.prismDataStore.edit { p ->
            val current = PlayerSettings(
                showHiddenFolders = p[Keys.SHOW_HIDDEN] ?: true,
                backgroundPlayEnabled = p[Keys.BACKGROUND_PLAY] ?: true,
                autoPipEnabled = p[Keys.AUTO_PIP] ?: true,
                autoRotateByVideo = p[Keys.AUTO_ROTATE_VIDEO] ?: true,
                ambientVisualizerEnabled = p[Keys.AMBIENT_VIS] ?: true,
                seekWatermarkEnabled = p[Keys.SEEK_WATERMARK] ?: true,
                swipeGesturesEnabled = p[Keys.SWIPE_GESTURES] ?: true,
                doubleTapSeekSeconds = p[Keys.DOUBLE_TAP_SEC] ?: 10,
                defaultSpeed = p[Keys.DEFAULT_SPEED] ?: 1.0f,
                resumePlayback = p[Keys.RESUME_PLAY] ?: true,
                hdrBoostEnabled = p[Keys.HDR_BOOST] ?: true,
                eqPreset = EqPreset.entries.firstOrNull { it.name == p[Keys.EQ_PRESET] } ?: EqPreset.HDR_CINEMA,
                bassBoostStrength = p[Keys.BASS_BOOST] ?: 350,
                loudnessBoostMb = p[Keys.LOUDNESS_BOOST] ?: 0,
                folderViewMode = LibraryViewMode.entries.firstOrNull { it.name == p[Keys.FOLDER_VIEW_MODE] }
                    ?: LibraryViewMode.LIST,
                fileViewMode = LibraryViewMode.entries.firstOrNull { it.name == p[Keys.FILE_VIEW_MODE] }
                    ?: LibraryViewMode.LIST,
                displayOptions = LibraryDisplayOptions(
                    showSize = p[Keys.DISP_SIZE] ?: true,
                    showFileCount = p[Keys.DISP_COUNT] ?: true,
                    showFileTypes = p[Keys.DISP_TYPES] ?: true,
                    showCreatedDate = p[Keys.DISP_CREATED] ?: true,
                    showNewBadge = p[Keys.DISP_NEW_BADGE] ?: true,
                    showLastOpened = p[Keys.DISP_LAST_OPENED] ?: true,
                    showPath = p[Keys.DISP_PATH] ?: true
                )
            )
            val next = transform(current)
            p[Keys.SHOW_HIDDEN] = next.showHiddenFolders
            p[Keys.BACKGROUND_PLAY] = next.backgroundPlayEnabled
            p[Keys.AUTO_PIP] = next.autoPipEnabled
            p[Keys.AUTO_ROTATE_VIDEO] = next.autoRotateByVideo
            p[Keys.AMBIENT_VIS] = next.ambientVisualizerEnabled
            p[Keys.SEEK_WATERMARK] = next.seekWatermarkEnabled
            p[Keys.SWIPE_GESTURES] = next.swipeGesturesEnabled
            p[Keys.DOUBLE_TAP_SEC] = next.doubleTapSeekSeconds
            p[Keys.DEFAULT_SPEED] = next.defaultSpeed
            p[Keys.RESUME_PLAY] = next.resumePlayback
            p[Keys.HDR_BOOST] = next.hdrBoostEnabled
            p[Keys.EQ_PRESET] = next.eqPreset.name
            p[Keys.BASS_BOOST] = next.bassBoostStrength
            p[Keys.LOUDNESS_BOOST] = next.loudnessBoostMb
            p[Keys.FOLDER_VIEW_MODE] = next.folderViewMode.name
            p[Keys.FILE_VIEW_MODE] = next.fileViewMode.name
            p[Keys.DISP_SIZE] = next.displayOptions.showSize
            p[Keys.DISP_COUNT] = next.displayOptions.showFileCount
            p[Keys.DISP_TYPES] = next.displayOptions.showFileTypes
            p[Keys.DISP_CREATED] = next.displayOptions.showCreatedDate
            p[Keys.DISP_NEW_BADGE] = next.displayOptions.showNewBadge
            p[Keys.DISP_LAST_OPENED] = next.displayOptions.showLastOpened
            p[Keys.DISP_PATH] = next.displayOptions.showPath
        }
    }

    suspend fun markOpened(vararg keys: String, timestampMs: Long = System.currentTimeMillis()) {
        val validKeys = keys.filter { it.isNotBlank() }.toSet()
        if (validKeys.isEmpty()) return
        context.prismDataStore.edit { p ->
            val currentMap = mutableMapOf<String, Long>()
            (p[Keys.LAST_OPENED_ENTRIES] ?: emptySet()).forEach { entry ->
                val idx = entry.lastIndexOf('|')
                if (idx > 0) {
                    val k = entry.substring(0, idx)
                    val ts = entry.substring(idx + 1).toLongOrNull() ?: 0L
                    if (ts > 0L) currentMap[k] = ts
                }
            }
            validKeys.forEach { currentMap[it] = timestampMs }
            val trimmed = currentMap.entries
                .sortedByDescending { it.value }
                .take(300)
                .map { "${it.key}|${it.value}" }
                .toSet()
            p[Keys.LAST_OPENED_ENTRIES] = trimmed
        }
    }

    suspend fun saveFlatColor(config: FlatColorConfig) {
        context.prismDataStore.edit { p ->
            p[Keys.FLAT_PRIMARY] = config.primaryHex
            p[Keys.FLAT_SECONDARY] = config.secondaryHex
            p[Keys.FLAT_BG] = config.backgroundHex
            p[Keys.FLAT_SURFACE] = config.surfaceHex
            p[Keys.FLAT_CARD] = config.cardHex
            p[Keys.FLAT_TEXT] = config.textHex
            p[Keys.FLAT_SUBTEXT] = config.subTextHex
            p[Keys.FLAT_FOLDER] = config.folderHex
            p[Keys.FLAT_SLIDER_ACTIVE] = config.sliderActiveHex
            p[Keys.FLAT_SLIDER_TRACK] = config.sliderTrackHex
            p[Keys.FLAT_GRAD_START] = config.gradientStartHex
            p[Keys.FLAT_GRAD_END] = config.gradientEndHex
            p[Keys.FLAT_USE_GRAD] = config.useGradient
            p[Keys.FLAT_GRAD_ANGLE] = config.gradientAngleDeg
            p[Keys.FLAT_DEPTH] = config.shadeDepthDp
            p[Keys.FLAT_RADIUS] = config.cornerRadiusDp
        }
    }

    suspend fun saveCustomTheme(config: CustomThemeConfig) {
        context.prismDataStore.edit { p ->
            setOrRemove(p, Keys.CUST_BG_IMG, config.backgroundImagePath)
            p[Keys.CUST_BG_TINT] = config.backgroundTintHex
            setOrRemove(p, Keys.CUST_HEADER_IMG, config.headerImagePath)
            p[Keys.CUST_HEADER_COLOR] = config.headerColorHex
            setOrRemove(p, Keys.CUST_FOOTER_IMG, config.footerImagePath)
            p[Keys.CUST_FOOTER_COLOR] = config.footerColorHex
            setOrRemove(p, Keys.CUST_BTN_IMG, config.buttonImagePath)
            p[Keys.CUST_BTN_COLOR] = config.buttonColorHex
            setOrRemove(p, Keys.CUST_FOLDER_IMG, config.folderImagePath)
            p[Keys.CUST_FOLDER_TINT] = config.folderTintHex
            setOrRemove(p, Keys.CUST_MENU_IMG, config.menuImagePath)
            p[Keys.CUST_MENU_COLOR] = config.menuColorHex
            p[Keys.CUST_SLIDER_ACTIVE] = config.sliderActiveHex
            p[Keys.CUST_SLIDER_THUMB] = config.sliderThumbHex
            p[Keys.CUST_SLIDER_TRACK] = config.sliderTrackHex
            p[Keys.CUST_TEXT] = config.textHex
        }
    }

    private fun setOrRemove(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        key: androidx.datastore.preferences.core.Preferences.Key<String>,
        value: String?
    ) {
        if (value.isNullOrBlank()) prefs.remove(key) else prefs[key] = value
    }

    suspend fun copyCustomImageToInternal(slot: CustomSlot, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "custom_themes").apply { mkdirs() }
                val dest = File(dir, "slot_${slot.name.lowercase()}_${System.currentTimeMillis()}.jpg")
                // Remove old files for this slot to keep storage clean
                dir.listFiles()?.filter { it.name.startsWith("slot_${slot.name.lowercase()}_") }
                    ?.forEach { it.delete() }
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                dest.absolutePath
            }.getOrNull()
        }

    suspend fun addSavedFolder(uriString: String) {
        context.prismDataStore.edit { p ->
            p[Keys.SAVED_FOLDERS] = (p[Keys.SAVED_FOLDERS] ?: emptySet()) + uriString
        }
    }

    suspend fun removeSavedFolder(uriString: String) {
        context.prismDataStore.edit { p ->
            p[Keys.SAVED_FOLDERS] = (p[Keys.SAVED_FOLDERS] ?: emptySet()) - uriString
        }
    }

    suspend fun addSavedStream(title: String, url: String) {
        val entry = "${title.trim().replace("|", " ")}|${url.trim()}"
        context.prismDataStore.edit { p ->
            p[Keys.SAVED_STREAMS] = (p[Keys.SAVED_STREAMS] ?: emptySet()) + entry
        }
    }

    suspend fun setUpdateRepo(repo: String) {
        context.prismDataStore.edit { p ->
            val cleaned = repo.trim()
            if (cleaned.isEmpty()) p.remove(Keys.UPDATE_REPO) else p[Keys.UPDATE_REPO] = cleaned
        }
    }

    suspend fun saveResumePosition(mediaId: String, positionMs: Long, durationMs: Long = 0L) {
        val cleanId = mediaId.trim().replace("|", "_")
        if (cleanId.isBlank()) return
        val completed = durationMs > 0L && positionMs >= (durationMs * 0.94f).toLong()
        val key = longPreferencesKey("${Keys.RESUME_PREFIX}${cleanId.hashCode()}")
        context.prismDataStore.edit { p ->
            val current = (p[Keys.RESUME_MAP] ?: emptySet())
                .filterNot { it.startsWith("$cleanId|") }
                .toMutableSet()
            if (completed || positionMs < 5_000L) {
                p.remove(key)
            } else {
                p[key] = positionMs
                current.add("$cleanId|$positionMs")
                // Keep bounded to latest 160 items for fast disk I/O
                val trimmed = if (current.size > 160) current.toList().takeLast(160).toSet() else current
                p[Keys.RESUME_MAP] = trimmed
                return@edit
            }
            p[Keys.RESUME_MAP] = current
        }
    }

    suspend fun getResumePosition(mediaId: String): Long {
        val key = longPreferencesKey("${Keys.RESUME_PREFIX}${mediaId.hashCode()}")
        return context.prismDataStore.data.first()[key] ?: 0L
    }

    suspend fun addRecentSearch(query: String) {
        val clean = query.trim().replace("|", " ")
        if (clean.length < 2) return
        val now = System.currentTimeMillis()
        context.prismDataStore.edit { p ->
            val next = (p[Keys.RECENT_SEARCHES] ?: emptySet())
                .filterNot { it.substringBeforeLast('|').equals(clean, ignoreCase = true) }
                .toMutableList()
            next.add("$clean|$now")
            val trimmed = next.sortedByDescending { it.substringAfterLast('|').toLongOrNull() ?: 0L }
                .take(12).toSet()
            p[Keys.RECENT_SEARCHES] = trimmed
        }
    }

    suspend fun removeRecentSearch(query: String) {
        val clean = query.trim()
        context.prismDataStore.edit { p ->
            p[Keys.RECENT_SEARCHES] = (p[Keys.RECENT_SEARCHES] ?: emptySet())
                .filterNot { it.substringBeforeLast('|').equals(clean, ignoreCase = true) }
                .toSet()
        }
    }

    suspend fun clearRecentSearches() {
        context.prismDataStore.edit { it.remove(Keys.RECENT_SEARCHES) }
    }

    suspend fun copyThemeBgImageToInternal(themeId: AppThemeId, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "theme_bg_overrides").apply { mkdirs() }
                val prefix = "bg_${themeId.name.lowercase()}_"
                val dest = File(dir, "${prefix}${System.currentTimeMillis()}.jpg")
                dir.listFiles()?.filter { it.name.startsWith(prefix) }?.forEach { it.delete() }
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                } ?: return@withContext null
                dest.absolutePath
            }.getOrNull()
        }

    suspend fun setThemeBgOverride(themeId: AppThemeId, path: String?) {
        context.prismDataStore.edit { p ->
            val current = (p[Keys.THEME_BG_OVERRIDES] ?: emptySet())
                .filterNot { it.startsWith("${themeId.name}|") }
                .toMutableSet()
            if (!path.isNullOrBlank()) {
                current.add("${themeId.name}|$path")
            }
            p[Keys.THEME_BG_OVERRIDES] = current
        }
    }

    suspend fun resetAllCustomizations() {
        saveFlatColor(FlatColorConfig())
        saveCustomTheme(CustomThemeConfig())
        context.prismDataStore.edit { it.remove(Keys.THEME_BG_OVERRIDES) }
        File(context.filesDir, "custom_themes").deleteRecursively()
        File(context.filesDir, "theme_bg_overrides").deleteRecursively()
    }
}
