package com.example

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Rational
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppThemeId
import com.example.model.MediaKind
import com.example.model.PremiumFeatureId
import com.example.player.SharedPlayerBridge
import com.example.ui.MainViewModel
import com.example.ui.components.AgslShaderEngine
import com.example.ui.components.ColorBleedEdgeOverlay
import com.example.ui.components.DeviceTiltProvider
import com.example.ui.components.LocalMorphIconsEnabled
import com.example.ui.components.LocalPrismAnimPhase
import com.example.ui.components.PrismBackdrop
import com.example.ui.screens.BiometricVaultScreen
import com.example.ui.screens.GestureMacroStudioScreen
import com.example.ui.screens.GravityFolderPileScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.PremiumFeaturesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.screens.TimelineCalendarWallScreen
import com.example.ui.theme.LocalPrismTheme
import com.example.ui.theme.PrismXTheme
import kotlin.math.cos
import kotlin.math.sin

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LIBRARY("Library", Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

private enum class OverlayPage {
    NONE, THEMES, PREMIUM, VAULT, MACROS, CALENDAR, GRAVITY
}

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val isInPipState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingMediaIntent(intent)

        setContent {
            val activeTheme by viewModel.activeTheme.collectAsStateWithLifecycle()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val flatConfig by viewModel.flatColorConfig.collectAsStateWithLifecycle()
            val customConfig by viewModel.customThemeConfig.collectAsStateWithLifecycle()
            val ambientHue by viewModel.ambientHue.collectAsStateWithLifecycle()
            val ambientPulse by viewModel.ambientPulse.collectAsStateWithLifecycle()
            val folders by viewModel.folders.collectAsStateWithLifecycle()
            val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
            val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
            val isPlayerOpen by viewModel.isPlayerScreenOpen.collectAsStateWithLifecycle()
            val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
            val updateRepo by viewModel.updateRepo.collectAsStateWithLifecycle()
            val updateCheckState by viewModel.updateCheckState.collectAsStateWithLifecycle()
            val themeBgOverrides by viewModel.themeBgOverrides.collectAsStateWithLifecycle()
            val resumePositions by viewModel.resumePositions.collectAsStateWithLifecycle()
            val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
            val isInPip by isInPipState

            val mediaPermGranted = remember {
                mutableStateOf(hasMediaPermission(this@MainActivity))
            }
            val allFilesGranted = remember {
                mutableStateOf(hasAllFilesAccess())
            }

            val permissionsLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { result ->
                val granted = hasMediaPermission(this@MainActivity) || result.values.any { it }
                mediaPermGranted.value = hasMediaPermission(this@MainActivity)
                if (granted) {
                    viewModel.refreshLibrary()
                }
            }

            val micLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    val sid = playbackState.audioSessionId
                    if (sid > 0) SharedPlayerBridge.audioFx.tryEnableVisualizer(this@MainActivity.applicationContext, sid)
                }
            }

            val requestMediaPermissions: () -> Unit = {
                val perms = buildList {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.READ_MEDIA_VIDEO)
                        add(Manifest.permission.READ_MEDIA_AUDIO)
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        add(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }.toTypedArray()
                permissionsLauncher.launch(perms)
            }

            val requestAllFilesAccess: () -> Unit = {
                openAllFilesAccessSettings()
            }

            // Re-check permissions & auto-refresh when returning from System Settings (e.g. All Files Access!)
            val lifecycleOwner = LocalLifecycleOwner.current
            androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        val prevAll = allFilesGranted.value
                        val nowAll = hasAllFilesAccess()
                        val nowMedia = hasMediaPermission(this@MainActivity)
                        allFilesGranted.value = nowAll
                        mediaPermGranted.value = nowMedia
                        if (nowAll && !prevAll) {
                            viewModel.refreshLibrary()
                            viewModel.postMessage("All Files Access enabled — scanning .dot hidden folders!")
                        }
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(Unit) {
                if (!hasMediaPermission(this@MainActivity)) {
                    requestMediaPermissions()
                }
            }

            val snackbarHostState = remember { SnackbarHostState() }
            LaunchedEffect(statusMessage) {
                statusMessage?.let {
                    snackbarHostState.showSnackbar(it)
                    viewModel.clearMessage()
                }
            }

            PrismXTheme(
                themeId = activeTheme,
                flatConfig = flatConfig,
                customConfig = customConfig,
                ambientHue = ambientHue,
                ambientPulse = ambientPulse,
                themeBgOverrides = themeBgOverrides
            ) {
                val premiumConfig by viewModel.premiumConfig.collectAsStateWithLifecycle()
                val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
                var currentTab by remember { mutableStateOf(AppTab.LIBRARY) }
                var overlayPage by remember { mutableStateOf(OverlayPage.NONE) }

                BackHandler(enabled = overlayPage != OverlayPage.NONE && !isPlayerOpen) {
                    overlayPage = when (overlayPage) {
                        OverlayPage.VAULT, OverlayPage.MACROS, OverlayPage.CALENDAR, OverlayPage.GRAVITY ->
                            if (isAdminUnlocked) OverlayPage.PREMIUM else OverlayPage.NONE
                        else -> OverlayPage.NONE
                    }
                }

                val isLightSystemBars = !isPlayerOpen && activeTheme == AppThemeId.LIQUID_GLASS
                val view = androidx.compose.ui.platform.LocalView.current
                androidx.compose.runtime.SideEffect {
                    val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = isLightSystemBars
                    controller.isAppearanceLightNavigationBars = isLightSystemBars
                }

                val refreshLockOn = premiumConfig.isEnabled(PremiumFeatureId.NATIVE_REFRESH_RATE_LOCK)
                LaunchedEffect(refreshLockOn) {
                    if (refreshLockOn) AgslShaderEngine.lockHighestRefreshRate(this@MainActivity)
                    else AgslShaderEngine.resetDefaultRefreshRate(this@MainActivity)
                }

                androidx.compose.runtime.CompositionLocalProvider(
                    LocalMorphIconsEnabled provides premiumConfig.isEnabled(PremiumFeatureId.ANIMATED_ICON_MORPHING)
                ) {
                DeviceTiltProvider(
                    enabled = premiumConfig.isEnabled(PremiumFeatureId.GYRO_PARALLAX) ||
                        overlayPage == OverlayPage.GRAVITY,
                    intensity = premiumConfig.parallaxIntensity
                ) {
                    if (isPlayerOpen && playbackState.currentItem != null) {
                        PlayerScreen(
                            playbackState = playbackState,
                            settings = settings,
                            isInPipMode = isInPip,
                            ambientPulse = ambientPulse,
                            onBack = { viewModel.setPlayerScreenOpen(false) },
                            onEnterPip = { enterFloatingPip() },
                            onUpdateSettings = viewModel::updateSettings,
                            premiumConfig = premiumConfig
                        )
                    } else {
                        PrismBackdrop(
                            refractionEnabled = premiumConfig.isEnabled(PremiumFeatureId.AGSL_LIQUID_REFRACTION),
                            dispersionEnabled = premiumConfig.isEnabled(PremiumFeatureId.CHROMATIC_DISPERSION),
                            lavaHeatEnabled = premiumConfig.isEnabled(PremiumFeatureId.LAVA_HEAT_DISTORTION)
                        ) {
                            val activeSpec = LocalPrismTheme.current
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val isWide = maxWidth >= 600.dp

                                Scaffold(
                                    containerColor = Color.Transparent,
                                    contentWindowInsets = WindowInsets.safeDrawing,
                                    snackbarHost = { SnackbarHost(snackbarHostState) },
                                    bottomBar = {
                                        if (!isWide && overlayPage == OverlayPage.NONE) {
                                            ThemedBottomNavBar(
                                                currentTab = currentTab,
                                                onSelect = { currentTab = it }
                                            )
                                        }
                                    }
                                ) { innerPadding ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                                        if (isWide && overlayPage == OverlayPage.NONE) {
                                            ThemedNavRail(
                                                currentTab = currentTab,
                                                onSelect = { currentTab = it }
                                            )
                                        }
                                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                            when (overlayPage) {
                                                OverlayPage.THEMES -> ThemesScreen(
                                                    activeTheme = activeTheme,
                                                    flatConfig = flatConfig,
                                                    customConfig = customConfig,
                                                    themeBgOverrides = themeBgOverrides,
                                                    onSelectTheme = viewModel::selectTheme,
                                                    onUpdateFlat = viewModel::updateFlatColor,
                                                    onUpdateCustom = viewModel::updateCustomTheme,
                                                    onPickSlotImage = viewModel::setCustomSlotImage,
                                                    onClearSlotImage = viewModel::clearCustomSlotImage,
                                                    onPickThemeBg = viewModel::setThemeCustomBackground,
                                                    onClearThemeBg = viewModel::clearThemeCustomBackground,
                                                    onResetThemes = viewModel::resetCustomThemes,
                                                    premiumConfig = premiumConfig,
                                                    onOpenPremiumAdmin = { overlayPage = OverlayPage.PREMIUM },
                                                    onBack = { overlayPage = OverlayPage.NONE }
                                                )

                                                OverlayPage.PREMIUM -> PremiumFeaturesScreen(
                                                    isAdminUnlocked = isAdminUnlocked,
                                                    config = premiumConfig,
                                                    activeTheme = activeTheme,
                                                    onUnlockAdmin = viewModel::unlockAdmin,
                                                    onLockAdmin = viewModel::lockAdmin,
                                                    onUpdateConfig = viewModel::updatePremiumConfig,
                                                    onApplyTheme = viewModel::selectTheme,
                                                    onOpenVault = { overlayPage = OverlayPage.VAULT },
                                                    onOpenMacroStudio = { overlayPage = OverlayPage.MACROS },
                                                    onOpenCalendarWall = { overlayPage = OverlayPage.CALENDAR },
                                                    onOpenGravityPile = { overlayPage = OverlayPage.GRAVITY },
                                                    onShowMessage = viewModel::postMessage,
                                                    onBack = { overlayPage = OverlayPage.NONE }
                                                )

                                                OverlayPage.VAULT -> BiometricVaultScreen(
                                                    folders = folders,
                                                    config = premiumConfig,
                                                    onUpdateConfig = viewModel::updatePremiumConfig,
                                                    onPlayMedia = viewModel::playMedia,
                                                    onShowMessage = viewModel::postMessage,
                                                    onBack = {
                                                        overlayPage = if (isAdminUnlocked) OverlayPage.PREMIUM else OverlayPage.NONE
                                                    }
                                                )

                                                OverlayPage.MACROS -> GestureMacroStudioScreen(
                                                    config = premiumConfig,
                                                    onUpdateConfig = viewModel::updatePremiumConfig,
                                                    onBack = {
                                                        overlayPage = if (isAdminUnlocked) OverlayPage.PREMIUM else OverlayPage.NONE
                                                    }
                                                )

                                                OverlayPage.CALENDAR -> TimelineCalendarWallScreen(
                                                    folders = folders,
                                                    onPlayMedia = viewModel::playMedia,
                                                    onBack = {
                                                        overlayPage = if (isAdminUnlocked) OverlayPage.PREMIUM else OverlayPage.NONE
                                                    }
                                                )

                                                OverlayPage.GRAVITY -> GravityFolderPileScreen(
                                                    folders = folders,
                                                    onOpenFolder = { f ->
                                                        viewModel.onFolderOpened(f)
                                                        if (f.items.isNotEmpty()) viewModel.playMedia(f.items, 0)
                                                    },
                                                    onBack = {
                                                        overlayPage = if (isAdminUnlocked) OverlayPage.PREMIUM else OverlayPage.NONE
                                                    }
                                                )

                                                OverlayPage.NONE -> AnimatedContent(
                                                    targetState = currentTab,
                                                    transitionSpec = {
                                                        fadeIn(androidx.compose.animation.core.tween(110)) togetherWith
                                                            fadeOut(androidx.compose.animation.core.tween(90))
                                                    },
                                                    label = "tab_content"
                                                ) { tab ->
                                                    when (tab) {
                                                        AppTab.LIBRARY -> LibraryScreen(
                                                            folders = folders,
                                                            isScanning = isScanning,
                                                            settings = settings,
                                                            playbackState = playbackState,
                                                            hasMediaPermission = mediaPermGranted.value,
                                                            hasAllFilesAccess = allFilesGranted.value,
                                                            onRequestMediaPermission = requestMediaPermissions,
                                                            onRequestAllFilesAccess = requestAllFilesAccess,
                                                            onFolderPicked = viewModel::onFolderPicked,
                                                            onSingleFilePicked = viewModel::onSingleFilePicked,
                                                            onFolderOpened = viewModel::onFolderOpened,
                                                            onRemoveFolder = viewModel::removeFolder,
                                                            onPlayMedia = viewModel::playMedia,
                                                            onAddAndPlayStream = viewModel::addAndPlayStream,
                                                            onOpenFullPlayer = { viewModel.setPlayerScreenOpen(true) },
                                                            onToggleHiddenFolders = {
                                                                viewModel.updateSettings {
                                                                    it.copy(showHiddenFolders = !it.showHiddenFolders)
                                                                }
                                                            },
                                                            onUpdateSettings = viewModel::updateSettings,
                                                            onNavigateThemes = { overlayPage = OverlayPage.THEMES },
                                                            onTogglePlayPause = { SharedPlayerBridge.togglePlayPause() },
                                                            onSeek = { SharedPlayerBridge.seekTo(it) },
                                                            onDeleteSelection = viewModel::deleteSelection,
                                                            onTransferSelection = viewModel::transferSelection,
                                                            onCreateFolderAndTransfer = viewModel::createFolderAndTransfer,
                                                            premiumConfig = premiumConfig,
                                                            onOpenCalendarWall = { overlayPage = OverlayPage.CALENDAR },
                                                            onOpenGravityPile = { overlayPage = OverlayPage.GRAVITY },
                                                            onOpenVault = { overlayPage = OverlayPage.VAULT },
                                                            resumePositions = if (premiumConfig.isEnabled(PremiumFeatureId.SMART_RESUME_PROGRESS)) resumePositions else emptyMap(),
                                                            recentSearches = recentSearches,
                                                            onAddRecentSearch = viewModel::addRecentSearch,
                                                            onRemoveRecentSearch = viewModel::removeRecentSearch,
                                                            onClearRecentSearches = viewModel::clearRecentSearches
                                                        )

                                                        AppTab.SETTINGS -> SettingsScreen(
                                                            settings = settings,
                                                            updateRepo = updateRepo,
                                                            updateCheckState = updateCheckState,
                                                            hasAllFilesAccess = allFilesGranted.value,
                                                            onRequestAllFilesAccess = requestAllFilesAccess,
                                                            onUpdateSettings = viewModel::updateSettings,
                                                            onOpenThemes = { overlayPage = OverlayPage.THEMES },
                                                            onResetThemes = viewModel::resetCustomThemes,
                                                            onOpenPremiumFeatures = { overlayPage = OverlayPage.PREMIUM },
                                                            premiumEnabledCount = premiumConfig.enabledCount,
                                                            premiumTotalCount = PremiumFeatureId.entries.size,
                                                            onRequestVisualizerPermission = {
                                                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                            },
                                                            onSaveUpdateRepo = viewModel::saveUpdateRepo,
                                                            onCheckForUpdates = { repo -> viewModel.checkForUpdates(repo) },
                                                            onDismissUpdateState = viewModel::dismissUpdateState,
                                                            onShowMessage = viewModel::postMessage,
                                                            expandableDrawersEnabled = premiumConfig.isEnabled(PremiumFeatureId.INLINE_EXPANDABLE_DRAWERS),
                                                            tactileChipsEnabled = premiumConfig.isEnabled(PremiumFeatureId.THEME_TACTILE_CHIPS)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                ColorBleedEdgeOverlay(
                                    enabled = premiumConfig.isEnabled(PremiumFeatureId.COLOR_BLEED_EDGE),
                                    intensity = premiumConfig.edgeLightIntensity,
                                    primaryColor = activeSpec.primary,
                                    secondaryColor = activeSpec.secondary,
                                    pulse = ambientPulse
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingMediaIntent(intent)
    }

    private fun handleIncomingMediaIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            intent.data?.let { uri -> viewModel.onSingleFilePicked(uri) }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val settings = viewModel.settings.value
        val state = viewModel.playbackState.value
        val isVideoPlaying = viewModel.isPlayerScreenOpen.value &&
            state.currentItem?.kind == MediaKind.VIDEO &&
            state.isPlaying
        if (settings.autoPipEnabled && isVideoPlaying) {
            enterFloatingPip()
        }
    }

    override fun onStop() {
        super.onStop()
        val bgEnabled = viewModel.settings.value.backgroundPlayEnabled
        if (!bgEnabled && !isInPictureInPictureMode && !isChangingConfigurations) {
            SharedPlayerBridge.pause()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipState.value = isInPictureInPictureMode
    }

    private fun hasMediaPermission(context: android.content.Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, Manifest.permission.READ_MEDIA_VIDEO
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context, Manifest.permission.READ_MEDIA_AUDIO
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, Manifest.permission.READ_EXTERNAL_STORAGE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }

    private fun hasAllFilesAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            hasMediaPermission(this)
        }
    }

    private fun openAllFilesAccessSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val appIntent = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:$packageName")
            )
            val launched = runCatching { startActivity(appIntent) }.isSuccess
            if (!launched) {
                runCatching {
                    startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                }.onFailure {
                    viewModel.postMessage("Open System Settings → Special App Access → All Files Access")
                }
            }
        }
    }

    private fun enterFloatingPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            }
        }
    }
}

@Composable
private fun ThemedBottomNavBar(
    currentTab: AppTab,
    onSelect: (AppTab) -> Unit
) {
    val theme = LocalPrismTheme.current
    val animPhaseState = LocalPrismAnimPhase.current
    val isFloating = theme.liquidEnabled || theme.glassEnabled || theme.lavaEnabled

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                horizontal = if (isFloating) 16.dp else 0.dp,
                vertical = if (isFloating) 12.dp else 0.dp
            )
    ) {
        if (theme.liquidEnabled) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .align(Alignment.BottomCenter)
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x5AE46BFF), Color.Transparent),
                        center = Offset(size.width * 0.24f, size.height * 0.78f),
                        radius = size.width * 0.24f
                    ),
                    radius = size.width * 0.24f,
                    center = Offset(size.width * 0.24f, size.height * 0.78f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x667356FF), Color.Transparent),
                        center = Offset(size.width * 0.50f, size.height * 0.80f),
                        radius = size.width * 0.25f
                    ),
                    radius = size.width * 0.25f,
                    center = Offset(size.width * 0.50f, size.height * 0.80f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x5A30EDE3), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.78f),
                        radius = size.width * 0.24f
                    ),
                    radius = size.width * 0.24f,
                    center = Offset(size.width * 0.78f, size.height * 0.78f)
                )
            }
        }

        com.example.ui.components.PrismSurfaceCard(
            isFooter = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val pillScale by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = when {
                            selected && theme.liquidEnabled -> 1.07f
                            selected && theme.lavaEnabled -> 1.05f
                            selected && theme.id == AppThemeId.ANIMATED_UI -> 1.06f
                            else -> 1f
                        },
                        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.42f, stiffness = 340f),
                        label = "nav_pill_scale"
                    )
                    val activeBrush = when {
                        theme.liquidEnabled && selected -> Brush.verticalGradient(
                            listOf(Color(0xD8A88AFF), Color(0xCC6F4FF8), Color(0xD9593CEE))
                        )
                        theme.lavaEnabled && selected -> Brush.linearGradient(
                            listOf(Color(0xFF471608), Color(0xFF280B05), Color(0xFF5D1D08))
                        )
                        theme.id == AppThemeId.ANIMATED_UI && selected -> Brush.horizontalGradient(
                            listOf(Color(0xCCB366FF), Color(0xCC00D4FF), Color(0xCCFF3D9A))
                        )
                        selected -> Brush.horizontalGradient(
                            listOf(theme.primary.copy(alpha = 0.28f), theme.secondary.copy(alpha = 0.26f))
                        )
                        else -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    }
                    val activeContentColor = when {
                        selected && (theme.liquidEnabled || theme.id == AppThemeId.ANIMATED_UI) -> Color.White
                        selected && theme.lavaEnabled -> Color(0xFFFFEA66)
                        selected -> theme.primary
                        else -> theme.textSecondary
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelect(tab) }
                            .testTag("nav_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    val breath = if (selected && theme.id == AppThemeId.ANIMATED_UI) {
                                        1f + sin(animPhaseState.value * 2.4f) * 0.04f
                                    } else 1f
                                    scaleX = pillScale * breath
                                    scaleY = pillScale * breath
                                }
                                .clip(RoundedCornerShape(20.dp))
                                .background(activeBrush)
                                .drawWithContent {
                                    val p = animPhaseState.value
                                    if (theme.liquidEnabled && selected) {
                                        drawLine(
                                            brush = Brush.horizontalGradient(
                                                listOf(Color.Transparent, Color.White.copy(alpha = 0.94f), Color.Transparent)
                                            ),
                                            start = Offset(size.width * 0.16f, 1.8f),
                                            end = Offset(size.width * 0.84f, 1.8f),
                                            strokeWidth = 2.4f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    drawContent()
                                    // 4-pass live incandescent magma crack animation directly on active Lava Rock tab!
                                    when {
                                        theme.lavaEnabled && selected -> {
                                            val pulse = (sin(p * 3.0f) * 0.5f + 0.5f)
                                            val halo = Color(0xFFFF1F00).copy(alpha = 0.30f + pulse * 0.20f)
                                            val orange = Color(0xFFFF5500).copy(alpha = 0.72f + pulse * 0.24f)
                                            val amber = Color(0xFFFFB300).copy(alpha = 0.90f)
                                            val core = Color(0xFFFFF6A8).copy(alpha = 0.92f + pulse * 0.08f)
                                            val fissure = Path().apply {
                                                moveTo(size.width * 0.08f, size.height * 0.85f)
                                                lineTo(size.width * 0.24f, size.height * 0.52f)
                                                lineTo(size.width * 0.36f, size.height * 0.72f)
                                                lineTo(size.width * 0.52f, size.height * 0.22f)
                                            }
                                            val fissure2 = Path().apply {
                                                moveTo(size.width * 0.92f, size.height * 0.16f)
                                                lineTo(size.width * 0.78f, size.height * 0.50f)
                                                lineTo(size.width * 0.86f, size.height * 0.78f)
                                                lineTo(size.width * 0.66f, size.height * 0.92f)
                                            }
                                            drawPath(fissure, halo, style = Stroke(width = 9.0f, cap = StrokeCap.Round))
                                            drawPath(fissure, orange, style = Stroke(width = 4.6f, cap = StrokeCap.Round))
                                            drawPath(fissure, amber, style = Stroke(width = 2.2f, cap = StrokeCap.Round))
                                            drawPath(fissure, core, style = Stroke(width = 1.0f, cap = StrokeCap.Round))
                                            drawPath(fissure2, halo, style = Stroke(width = 8.0f, cap = StrokeCap.Round))
                                            drawPath(fissure2, orange, style = Stroke(width = 4.0f, cap = StrokeCap.Round))
                                            drawPath(fissure2, core, style = Stroke(width = 1.0f, cap = StrokeCap.Round))
                                            drawRoundRect(
                                                brush = Brush.linearGradient(
                                                    listOf(Color(0xFFFFF07A), Color(0xFFFF5500), Color(0xFFFFAA00))
                                                ),
                                                cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                                                style = Stroke(width = 2.4f + pulse * 1.2f)
                                            )
                                        }
                                        theme.id == AppThemeId.NEON_GLOW && selected -> {
                                            val cr = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                                            val sx = cos(p * 1.4f) * size.width * 0.5f + size.width * 0.5f
                                            val neon = Brush.linearGradient(
                                                listOf(Color(0xFF00FFF5), Color(0xFFFF00EE), Color(0xFF40FF1A)),
                                                start = Offset(sx, 0f),
                                                end = Offset(size.width - sx, size.height)
                                            )
                                            drawRoundRect(neon, cornerRadius = cr, alpha = 0.20f, style = Stroke(width = 10.0f))
                                            drawRoundRect(neon, cornerRadius = cr, alpha = 0.45f, style = Stroke(width = 4.8f))
                                            drawRoundRect(neon, cornerRadius = cr, alpha = 0.96f, style = Stroke(width = 2.2f))
                                            drawRoundRect(Color(0xFFE8FFFF), cornerRadius = cr, alpha = 0.90f, style = Stroke(width = 1.0f))
                                        }
                                        theme.id == AppThemeId.ANIMATED_UI && selected -> {
                                            val cr = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                                            val sx = cos(p * 1.8f) * size.width * 0.5f + size.width * 0.5f
                                            val aurora = Brush.linearGradient(
                                                listOf(Color.White, Color(0xFF00F6FF), Color(0xFFFF389C), Color(0xFFC266FF)),
                                                start = Offset(sx, 0f),
                                                end = Offset(size.width - sx, size.height)
                                            )
                                            drawRoundRect(aurora, cornerRadius = cr, alpha = 0.24f, style = Stroke(width = 7.5f))
                                            drawRoundRect(aurora, cornerRadius = cr, alpha = 0.98f, style = Stroke(width = 2.6f))
                                        }
                                    }
                                }
                                .then(
                                    if (theme.liquidEnabled && selected) {
                                        Modifier.border(
                                            1.3.dp,
                                            Color.White.copy(alpha = 0.96f),
                                            RoundedCornerShape(20.dp)
                                        )
                                    } else if (selected && theme.glassEnabled && !theme.lavaEnabled && theme.id != AppThemeId.ANIMATED_UI && theme.id != AppThemeId.NEON_GLOW) {
                                        Modifier.border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.45f),
                                            RoundedCornerShape(20.dp)
                                        )
                                    } else Modifier
                                )
                                .padding(horizontal = 24.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = activeContentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) {
                                if (theme.lavaEnabled) Color(0xFFFFC84D) else theme.primary
                            } else theme.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemedNavRail(
    currentTab: AppTab,
    onSelect: (AppTab) -> Unit
) {
    val theme = LocalPrismTheme.current
    NavigationRail(
        containerColor = theme.footerBg,
        modifier = Modifier
            .fillMaxHeight()
            .width(84.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        AppTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    Icon(
                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = if (theme.liquidEnabled) Color.White else theme.primary,
                    selectedTextColor = theme.primary,
                    unselectedIconColor = theme.textSecondary,
                    unselectedTextColor = theme.textSecondary,
                    indicatorColor = if (theme.liquidEnabled) theme.primary else theme.primary.copy(alpha = 0.22f)
                )
            )
        }
    }
}
