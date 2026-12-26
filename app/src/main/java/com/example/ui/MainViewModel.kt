package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.PrismXApp
import com.example.data.AppUpdateChecker
import com.example.data.MediaFileOpsRepository
import com.example.data.UpdateCheckState
import com.example.model.AppThemeId
import com.example.model.CustomSlot
import com.example.model.CustomThemeConfig
import com.example.model.FlatColorConfig
import com.example.model.MediaFolder
import com.example.model.MediaItemModel
import com.example.model.PlaybackUiState
import com.example.model.PlayerSettings
import com.example.model.PremiumConfig
import com.example.player.SharedPlayerBridge
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.sin

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PrismXApp
    private val prefs = app.preferencesRepository
    private val scanner = app.mediaScannerRepository
    private val fileOps = MediaFileOpsRepository(app)
    private var scanJob: Job? = null

    val activeTheme: StateFlow<AppThemeId> = prefs.activeThemeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppThemeId.FROSTY_GLASS)

    val settings: StateFlow<PlayerSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerSettings())

    val flatColorConfig: StateFlow<FlatColorConfig> = prefs.flatColorFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, FlatColorConfig())

    val customThemeConfig: StateFlow<CustomThemeConfig> = prefs.customThemeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, CustomThemeConfig())

    val savedFolders: StateFlow<Set<String>> = prefs.savedFoldersFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val savedStreams: StateFlow<Set<String>> = prefs.savedStreamsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val updateRepo: StateFlow<String> = prefs.updateRepoFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val lastOpenedMap: StateFlow<Map<String, Long>> = prefs.lastOpenedFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val themeBgOverrides: StateFlow<Map<String, String>> = prefs.themeBgOverridesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val premiumConfig: StateFlow<PremiumConfig> = prefs.premiumConfigFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PremiumConfig())

    val resumePositions: StateFlow<Map<String, Long>> = prefs.resumePositionsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val recentSearches: StateFlow<List<String>> = prefs.recentSearchesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _updateCheckState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateCheckState: StateFlow<UpdateCheckState> = _updateCheckState.asStateFlow()

    val playbackState: StateFlow<PlaybackUiState> = SharedPlayerBridge.state

    private val _folders = MutableStateFlow<List<MediaFolder>>(emptyList())
    val folders: StateFlow<List<MediaFolder>> = _folders.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _ambientHue = MutableStateFlow(195f)
    val ambientHue: StateFlow<Float> = _ambientHue.asStateFlow()

    private val _ambientPulse = MutableStateFlow(0f)
    val ambientPulse: StateFlow<Float> = _ambientPulse.asStateFlow()

    private val _isPlayerScreenOpen = MutableStateFlow(false)
    val isPlayerScreenOpen: StateFlow<Boolean> = _isPlayerScreenOpen.asStateFlow()

    init {
        // Instant 0ms cold-start hydration from disk cache so folders appear immediately!
        viewModelScope.launch {
            val cached = scanner.loadCachedFolders(settings.value.showHiddenFolders)
            if (cached.isNotEmpty() && _folders.value.isEmpty()) {
                _folders.value = applyLastOpened(cached, lastOpenedMap.value)
            }
        }

        // Re-scan library ONLY when saved folders, streams, or hidden folder toggle actually changes!
        viewModelScope.launch {
            combine(
                savedFolders,
                savedStreams,
                settings.map { it.showHiddenFolders }.distinctUntilChanged()
            ) { f, s, showHidden ->
                Triple(f, s, showHidden)
            }.distinctUntilChanged().collect { (treeUris, streams, showHidden) ->
                refreshLibrary(treeUris, streams, showHidden)
            }
        }

        // Apply AudioFx/EQ settings instantly without touching storage scan
        viewModelScope.launch {
            settings.collect { cfg ->
                SharedPlayerBridge.applySettings(cfg)
            }
        }

        // Merge lastOpened timestamps whenever DataStore finishes loading them
        viewModelScope.launch {
            lastOpenedMap.collect { opened ->
                if (opened.isEmpty() || _folders.value.isEmpty()) return@collect
                _folders.value = _folders.value.map { folder ->
                    val mappedItems = folder.items.map { item ->
                        val ts = opened[item.id] ?: 0L
                        if (ts > item.lastOpenedMs) item.copy(lastOpenedMs = ts) else item
                    }
                    val folderTs = maxOf(
                        folder.lastOpenedMs,
                        opened[folder.path] ?: 0L,
                        mappedItems.maxOfOrNull { it.lastOpenedMs } ?: 0L
                    )
                    folder.copy(items = mappedItems, lastOpenedMs = folderTs)
                }
            }
        }

        // Lightweight playback progress poll + F11 periodic smart resume save
        viewModelScope.launch {
            var tick = 0
            while (true) {
                SharedPlayerBridge.syncProgress()
                tick++
                if (tick % 4 == 0) {
                    SharedPlayerBridge.tickSleepTimer()
                }
                if (tick % 20 == 0 && premiumConfig.value.isEnabled(com.example.model.PremiumFeatureId.SMART_RESUME_PROGRESS)) { // every ~5 seconds while playing
                    val st = SharedPlayerBridge.state.value
                    val cur = st.currentItem
                    if (cur != null && !cur.isStream && st.isPlaying && st.durationMs > 10_000L) {
                        prefs.saveResumePosition(cur.id, st.positionMs, st.durationMs)
                    }
                }
                delay(250L)
            }
        }

        // Ambient Theme beat/color engine — ONLY updates while AMBIENT_SYNC is active & playing!
        viewModelScope.launch {
            var phase = 0f
            while (true) {
                val pState = playbackState.value
                val theme = activeTheme.value
                if (theme == AppThemeId.AMBIENT_SYNC && pState.isPlaying) {
                    val realEnergy = SharedPlayerBridge.audioFx.energyLevel.value
                    phase += 0.35f
                    val synthetic = (sin(phase * 2.1f) * 0.35f + sin(phase * 4.3f) * 0.25f + 0.55f).coerceIn(0f, 1f)
                    val energy = if (realEnergy > 0.04f) (realEnergy * 0.8f + synthetic * 0.2f) else synthetic
                    _ambientPulse.value = energy
                    _ambientHue.value = (_ambientHue.value + 3.0f + energy * 4.5f) % 360f
                    delay(120L)
                } else {
                    if (_ambientPulse.value != 0f) _ambientPulse.value = 0f
                    delay(400L)
                }
            }
        }
    }

    fun refreshLibrary(
        treeUris: Set<String> = savedFolders.value,
        streams: Set<String> = savedStreams.value,
        showHidden: Boolean = settings.value.showHiddenFolders
    ) {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _isScanning.value = true
            // Phase 1: ultra-fast MediaStore pass when nothing is displayed yet (~80ms)
            if (_folders.value.isEmpty()) {
                val quick = scanner.scanQuickFolders(streams, showHidden)
                if (quick.isNotEmpty() && _folders.value.isEmpty()) {
                    _folders.value = applyLastOpened(quick, lastOpenedMap.value)
                }
            }
            // Phase 2: full deep scan (.dot hidden folders, SD card, SAF) + updates disk cache
            val scanned = scanner.scanAllFolders(treeUris, streams, showHidden)
            _folders.value = applyLastOpened(scanned, lastOpenedMap.value)
            _isScanning.value = false
        }
    }

    private fun applyLastOpened(
        list: List<MediaFolder>,
        opened: Map<String, Long>
    ): List<MediaFolder> {
        if (opened.isEmpty()) return list
        return list.map { folder ->
            val mappedItems = folder.items.map { item ->
                val ts = opened[item.id] ?: 0L
                if (ts > 0L) item.copy(lastOpenedMs = maxOf(item.lastOpenedMs, ts)) else item
            }
            val folderTs = maxOf(
                folder.lastOpenedMs,
                opened[folder.path] ?: 0L,
                mappedItems.maxOfOrNull { it.lastOpenedMs } ?: 0L
            )
            folder.copy(items = mappedItems, lastOpenedMs = folderTs)
        }
    }

    fun deleteSelection(foldersToDelete: List<MediaFolder>, itemsToDelete: List<MediaItemModel>) {
        if (foldersToDelete.isEmpty() && itemsToDelete.isEmpty()) return
        viewModelScope.launch {
            val result = fileOps.deleteSelection(foldersToDelete, itemsToDelete)
            postMessage(result.message)
            if (result.succeeded > 0) {
                refreshLibrary()
            }
        }
    }

    fun transferSelection(
        foldersToTransfer: List<MediaFolder>,
        itemsToTransfer: List<MediaItemModel>,
        destDirPath: String,
        move: Boolean
    ) {
        if (foldersToTransfer.isEmpty() && itemsToTransfer.isEmpty()) return
        viewModelScope.launch {
            val result = fileOps.transferSelection(foldersToTransfer, itemsToTransfer, destDirPath, move)
            postMessage(result.message)
            if (result.succeeded > 0) {
                refreshLibrary()
            }
        }
    }

    fun createFolderAndTransfer(
        folderName: String,
        foldersToTransfer: List<MediaFolder>,
        itemsToTransfer: List<MediaItemModel>,
        move: Boolean
    ) {
        viewModelScope.launch {
            val parent = fileOps.getDefaultParentDirectory().absolutePath
            val created = fileOps.createNewFolder(parent, folderName)
            if (created == null) {
                postMessage("Could not create folder '$folderName' (enable All Files Access)")
                return@launch
            }
            val result = fileOps.transferSelection(foldersToTransfer, itemsToTransfer, created.absolutePath, move)
            postMessage(result.message)
            if (result.succeeded > 0) {
                refreshLibrary()
            }
        }
    }

    fun onFolderOpened(folder: MediaFolder) {
        val now = System.currentTimeMillis()
        _folders.value = _folders.value.map {
            if (it.path == folder.path) it.copy(lastOpenedMs = now) else it
        }
        viewModelScope.launch {
            prefs.markOpened(folder.path, timestampMs = now)
        }
    }

    fun onFolderPicked(uri: Uri) {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            app.contentResolver.takePersistableUriPermission(uri, flags)
        }
        viewModelScope.launch {
            prefs.addSavedFolder(uri.toString())
            postMessage("Folder added and scanned (hidden dot-folders respected)")
        }
    }

    fun removeFolder(uriString: String) {
        viewModelScope.launch {
            prefs.removeSavedFolder(uriString)
            postMessage("Folder removed from library")
        }
    }

    fun onSingleFilePicked(uri: Uri) {
        runCatching {
            app.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val item = scanner.resolveSingleDocument(uri) ?: return
        playMedia(listOf(item), 0)
    }

    fun addAndPlayStream(title: String, url: String) {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank() || (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://"))) {
            postMessage("Please enter a valid http(s) stream URL")
            return
        }
        val finalTitle = title.trim().ifBlank { cleanUrl.substringAfterLast('/').ifBlank { "Live Stream" } }
        viewModelScope.launch {
            prefs.addSavedStream(finalTitle, cleanUrl)
        }
        val item = MediaItemModel(
            id = "stream_${cleanUrl.hashCode()}",
            title = finalTitle,
            uriString = cleanUrl,
            folderName = "My Streams",
            folderPath = "streams://saved",
            isHidden = false,
            kind = if (cleanUrl.lowercase().endsWith(".mp3") || cleanUrl.lowercase().endsWith(".m4a") || cleanUrl.lowercase().endsWith(".flac")) {
                com.example.model.MediaKind.AUDIO
            } else {
                com.example.model.MediaKind.VIDEO
            },
            resolutionLabel = "Stream",
            isStream = true
        )
        playMedia(listOf(item), 0)
    }

    fun playMedia(items: List<MediaItemModel>, startIndex: Int) {
        if (items.isEmpty()) return
        val active = items.getOrNull(startIndex.coerceIn(0, items.lastIndex))
        if (active != null) {
            val now = System.currentTimeMillis()
            _folders.value = _folders.value.map { folder ->
                if (folder.path == active.folderPath || folder.items.any { it.id == active.id }) {
                    folder.copy(
                        lastOpenedMs = now,
                        items = folder.items.map { if (it.id == active.id) it.copy(lastOpenedMs = now) else it }
                    )
                } else folder
            }
            viewModelScope.launch {
                prefs.markOpened(active.id, active.folderPath, timestampMs = now)
            }
        }
        val smartResumeOn = premiumConfig.value.isEnabled(com.example.model.PremiumFeatureId.SMART_RESUME_PROGRESS)
        val savedStartPos = if (smartResumeOn && active != null && !active.isStream && settings.value.resumePlayback) {
            val saved = resumePositions.value[active.id] ?: 0L
            val dur = active.durationMs
            if (saved > 5_000L && (dur <= 0L || saved < (dur * 0.94f).toLong())) saved else 0L
        } else 0L
        SharedPlayerBridge.playList(
            context = app,
            items = items,
            startIndex = startIndex,
            startPosMs = savedStartPos,
            settings = settings.value
        )
        if (savedStartPos > 5_000L) {
            postMessage("Resumed from ${com.example.ui.components.formatDuration(savedStartPos)}")
        }
        _isPlayerScreenOpen.value = true
    }

    fun addRecentSearch(query: String) {
        viewModelScope.launch { prefs.addRecentSearch(query) }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { prefs.removeRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { prefs.clearRecentSearches() }
    }

    fun setPlayerScreenOpen(open: Boolean) {
        _isPlayerScreenOpen.value = open
    }

    fun selectTheme(themeId: AppThemeId) {
        if (themeId.isComingSoon) {
            postMessage("Theme 10 is Coming Soon!")
            return
        }
        if (!premiumConfig.value.isThemeAllowed(themeId)) {
            postMessage("${themeId.title} is disabled in Premium Features Admin Panel")
            return
        }
        viewModelScope.launch {
            prefs.setActiveTheme(themeId)
            postMessage("${themeId.title} applied across the entire app")
        }
    }

    fun unlockAdmin() {
        _isAdminUnlocked.value = true
    }

    fun lockAdmin() {
        _isAdminUnlocked.value = false
    }

    fun updatePremiumConfig(transform: (PremiumConfig) -> PremiumConfig) {
        viewModelScope.launch {
            prefs.updatePremiumConfig(transform)
        }
    }

    fun updateFlatColor(config: FlatColorConfig) {
        viewModelScope.launch { prefs.saveFlatColor(config) }
    }

    fun updateCustomTheme(config: CustomThemeConfig) {
        viewModelScope.launch { prefs.saveCustomTheme(config) }
    }

    fun setCustomSlotImage(slot: CustomSlot, uri: Uri) {
        viewModelScope.launch {
            val savedPath = prefs.copyCustomImageToInternal(slot, uri)
            if (savedPath != null) {
                val cur = customThemeConfig.value
                val next = when (slot) {
                    CustomSlot.BACKGROUND -> cur.copy(backgroundImagePath = savedPath)
                    CustomSlot.HEADER -> cur.copy(headerImagePath = savedPath)
                    CustomSlot.FOOTER -> cur.copy(footerImagePath = savedPath)
                    CustomSlot.BUTTON -> cur.copy(buttonImagePath = savedPath)
                    CustomSlot.FOLDER -> cur.copy(folderImagePath = savedPath)
                    CustomSlot.MENU -> cur.copy(menuImagePath = savedPath)
                }
                prefs.saveCustomTheme(next)
                postMessage("${slot.label} image updated")
            } else {
                postMessage("Could not load selected image")
            }
        }
    }

    fun clearCustomSlotImage(slot: CustomSlot) {
        viewModelScope.launch {
            val cur = customThemeConfig.value
            val next = when (slot) {
                CustomSlot.BACKGROUND -> cur.copy(backgroundImagePath = null)
                CustomSlot.HEADER -> cur.copy(headerImagePath = null)
                CustomSlot.FOOTER -> cur.copy(footerImagePath = null)
                CustomSlot.BUTTON -> cur.copy(buttonImagePath = null)
                CustomSlot.FOLDER -> cur.copy(folderImagePath = null)
                CustomSlot.MENU -> cur.copy(menuImagePath = null)
            }
            prefs.saveCustomTheme(next)
        }
    }

    fun setThemeCustomBackground(themeId: AppThemeId, uri: Uri) {
        viewModelScope.launch {
            val savedPath = prefs.copyThemeBgImageToInternal(themeId, uri)
            if (savedPath != null) {
                prefs.setThemeBgOverride(themeId, savedPath)
                if (themeId == AppThemeId.CUSTOM_STUDIO) {
                    prefs.saveCustomTheme(customThemeConfig.value.copy(backgroundImagePath = savedPath))
                }
                postMessage("Custom background applied to ${themeId.title}")
            } else {
                postMessage("Could not load selected image")
            }
        }
    }

    fun clearThemeCustomBackground(themeId: AppThemeId) {
        viewModelScope.launch {
            prefs.setThemeBgOverride(themeId, null)
            if (themeId == AppThemeId.CUSTOM_STUDIO) {
                prefs.saveCustomTheme(customThemeConfig.value.copy(backgroundImagePath = null))
            }
            postMessage("${themeId.title} reset to default background")
        }
    }

    fun updateSettings(transform: (PlayerSettings) -> PlayerSettings) {
        viewModelScope.launch {
            prefs.updateSettings(transform)
        }
    }

    fun resetCustomThemes() {
        viewModelScope.launch {
            prefs.resetAllCustomizations()
            postMessage("Theme customizations reset to default")
        }
    }

    fun saveUpdateRepo(repo: String) {
        val normalized = AppUpdateChecker.normalizeRepo(repo)
        viewModelScope.launch {
            prefs.setUpdateRepo(normalized)
        }
    }

    fun checkForUpdates(repoOverride: String? = null) {
        if (_updateCheckState.value is UpdateCheckState.Checking) return
        val raw = repoOverride ?: updateRepo.value
        val normalized = AppUpdateChecker.normalizeRepo(raw)
        viewModelScope.launch {
            if (normalized.isBlank()) {
                _updateCheckState.value = UpdateCheckState.Checking
                kotlinx.coroutines.delay(350L)
                _updateCheckState.value = UpdateCheckState.LiveAppReady(
                    currentVersion = BuildConfig.VERSION_NAME,
                    appUrl = AppUpdateChecker.DEFAULT_APP_UPDATE_URL,
                    message = "Latest build link is pre-configured. Every fix & feature updates automatically on this live link."
                )
                postMessage("Latest build is ready to open!")
                return@launch
            }
            prefs.setUpdateRepo(normalized)
            _updateCheckState.value = UpdateCheckState.Checking
            val result = AppUpdateChecker.checkLatestRelease(
                rawRepo = normalized,
                currentVersionName = BuildConfig.VERSION_NAME
            )
            _updateCheckState.value = result
            when (result) {
                is UpdateCheckState.UpdateAvailable -> {
                    postMessage("New update ${result.latestTag} is ready to install!")
                }
                is UpdateCheckState.UpToDate -> {
                    postMessage("You're already on the latest version (v${result.currentVersion})")
                }
                is UpdateCheckState.Error -> {
                    postMessage(result.message)
                }
                else -> Unit
            }
        }
    }

    fun dismissUpdateState() {
        _updateCheckState.value = UpdateCheckState.Idle
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun clearMessage() {
        _statusMessage.value = null
    }
}
