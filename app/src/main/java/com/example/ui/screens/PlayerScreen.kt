package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.model.AspectRatioMode
import com.example.model.GestureMacroSlot
import com.example.model.MacroAction
import com.example.model.MediaKind
import com.example.model.PlaybackUiState
import com.example.model.PlayerSettings
import com.example.model.PremiumConfig
import com.example.model.PremiumFeatureId
import com.example.player.SharedPlayerBridge
import com.example.ui.components.MorphingIcon
import com.example.ui.components.PrismMediaProgressBar
import com.example.ui.components.PrismText
import com.example.ui.components.RadialActionItem
import com.example.ui.components.RadialThumbArcMenu
import com.example.ui.components.SeekbarFramePreviewCard
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalPrismTheme
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TextButton
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    playbackState: PlaybackUiState,
    settings: PlayerSettings,
    isInPipMode: Boolean,
    ambientPulse: Float,
    onBack: () -> Unit,
    onEnterPip: () -> Unit,
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit,
    premiumConfig: PremiumConfig = PremiumConfig(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val theme = LocalPrismTheme.current
    val player by SharedPlayerBridge.playerFlow.collectAsState()

    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var viewWidth by remember { mutableFloatStateOf(1f) }
    var viewHeight by remember { mutableFloatStateOf(1f) }

    // Horizontal swipe watermark seek state + separate F1 scrubbing flag
    var showSeekWatermark by remember { mutableStateOf(false) }
    var isScrubbingSeekbar by remember { mutableStateOf(false) }
    var seekStartMs by remember { mutableLongStateOf(0L) }
    var seekTargetMs by remember { mutableLongStateOf(0L) }

    // Vertical gesture state
    var showBrightnessHud by remember { mutableStateOf(false) }
    var showVolumeHud by remember { mutableStateOf(false) }
    var brightnessLevel by remember {
        val raw = runCatching { activity?.window?.attributes?.screenBrightness }.getOrNull()
        mutableFloatStateOf(if (raw != null && raw.isFinite() && raw >= 0f) raw.coerceIn(0.05f, 1f) else 0.65f)
    }
    var volumeLevel by remember {
        mutableFloatStateOf(safeGetMusicVolumeFraction(audioManager))
    }

    // Menu & Dialog toggles
    var showMoreMenu by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showEqDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showTracksDialog by remember { mutableStateOf(false) }
    var showOverloadDialog by remember { mutableStateOf(false) }
    var clarityBoostOn by remember { mutableStateOf(false) }
    var overloadPercent by remember {
        mutableFloatStateOf(
            ((volumeLevel * 100f) + (settings.loudnessBoostMb / 10f)).coerceIn(0f, premiumConfig.maxVolumeBoostPercent.toFloat())
        )
    }
    var isLandscape by remember { mutableStateOf(false) }
    var manualOrientationOverride by remember(playbackState.currentItem?.id) {
        mutableStateOf<Boolean?>(null)
    }

    // Double-tap visual feedback
    var doubleTapHint by remember { mutableStateOf<String?>(null) }

    // F13: Live Speed-Ramp (Hold right side for instant 2.0x turbo) + U4: Radial Arc Menu
    val coroutineScope = rememberCoroutineScope()
    var isTurbo2xActive by remember { mutableStateOf(false) }
    var speedBeforeTurbo by remember { mutableFloatStateOf(1.0f) }
    var turboHoldJob by remember { mutableStateOf<Job?>(null) }
    var showRadialMenu by remember { mutableStateOf(false) }

    val runMacro: (MacroAction) -> Unit = { action ->
        val deltaSec = settings.doubleTapSeekSeconds
        when (action) {
            MacroAction.SKIP_BACK -> { SharedPlayerBridge.seekBy(-deltaSec * 1000L); doubleTapHint = "-${deltaSec}s" }
            MacroAction.SKIP_FORWARD -> { SharedPlayerBridge.seekBy(deltaSec * 1000L); doubleTapHint = "+${deltaSec}s" }
            MacroAction.PLAY_PAUSE -> { SharedPlayerBridge.togglePlayPause(); doubleTapHint = if (playbackState.isPlaying) "Paused" else "Playing" }
            MacroAction.MUTE_TOGGLE -> { SharedPlayerBridge.toggleMute(); doubleTapHint = if (playbackState.isMuted) "Unmuted" else "Muted" }
            MacroAction.LOCK_SCREEN -> { isLocked = true; controlsVisible = true; doubleTapHint = "Locked" }
            MacroAction.NEXT_TRACK -> { SharedPlayerBridge.skipNext(); doubleTapHint = "Next" }
            MacroAction.PREV_TRACK -> { SharedPlayerBridge.skipPrevious(); doubleTapHint = "Previous" }
            MacroAction.CYCLE_ASPECT -> {
                val entries = AspectRatioMode.entries
                val next = entries[(entries.indexOf(playbackState.aspectRatio) + 1) % entries.size]
                SharedPlayerBridge.setAspectRatio(next)
                doubleTapHint = next.label
            }
            MacroAction.CYCLE_REPEAT -> { SharedPlayerBridge.cycleRepeatMode(); doubleTapHint = "Repeat" }
            MacroAction.BOOST_CLARITY -> { clarityBoostOn = !clarityBoostOn; doubleTapHint = if (clarityBoostOn) "Clarity ON" else "Clarity OFF" }
            MacroAction.BOOST_300_TOGGLE -> {
                val boosting = settings.loudnessBoostMb > 0
                val mb = if (boosting) 0 else 1000
                onUpdateSettings { it.copy(loudnessBoostMb = mb) }
                overloadPercent = if (boosting) (volumeLevel * 100f) else 200f
                doubleTapHint = if (boosting) "Boost OFF" else "200% Boost!"
            }
        }
    }

    val isAudioOnly = playbackState.currentItem?.kind == MediaKind.AUDIO

    // Restore normal system orientation when leaving the player screen
    DisposableEffect(activity) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Automatically rotate screen strictly based on video orientation (works even when system Auto-Rotate is OFF!)
    LaunchedEffect(
        playbackState.currentItem?.id,
        playbackState.videoWidth,
        playbackState.videoHeight,
        isAudioOnly,
        settings.autoRotateByVideo,
        isInPipMode,
        manualOrientationOverride
    ) {
        if (isInPipMode || activity == null) return@LaunchedEffect
        val override = manualOrientationOverride
        when {
            override != null -> {
                isLandscape = override
                activity.requestedOrientation = if (override) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
            }
            isAudioOnly -> {
                isLandscape = false
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            settings.autoRotateByVideo && playbackState.videoWidth > 0 && playbackState.videoHeight > 0 -> {
                val shouldLandscape = playbackState.videoWidth > playbackState.videoHeight
                isLandscape = shouldLandscape
                activity.requestedOrientation = if (shouldLandscape) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
            }
        }
    }

    BackHandler {
        if (isLocked) {
            controlsVisible = true
        } else {
            onBack()
        }
    }

    val anyDialogOpen = showSpeedDialog || showEqDialog || showSleepDialog || showTracksDialog || showOverloadDialog || showMoreMenu
    LaunchedEffect(controlsVisible, playbackState.isPlaying, isLocked, showSeekWatermark, isScrubbingSeekbar, anyDialogOpen, showRadialMenu) {
        if (controlsVisible && playbackState.isPlaying && !isLocked && !showSeekWatermark && !isScrubbingSeekbar && !anyDialogOpen && !showRadialMenu) {
            delay(4200L)
            controlsVisible = false
        }
    }

    LaunchedEffect(doubleTapHint) {
        if (doubleTapHint != null) {
            delay(650L)
            doubleTapHint = null
        }
    }

    val currentSettings by rememberUpdatedState(settings)
    val currentPremiumConfig by rememberUpdatedState(premiumConfig)
    val currentRunMacro by rememberUpdatedState(runMacro)
    val currentIsLocked by rememberUpdatedState(isLocked)
    val currentBrightness by rememberUpdatedState(brightnessLevel)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged {
                viewWidth = it.width.toFloat().coerceAtLeast(1f)
                viewHeight = it.height.toFloat().coerceAtLeast(1f)
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        val isRightEdge = offset.x > viewWidth * 0.65f
                        val turboEnabled = currentPremiumConfig.isEnabled(PremiumFeatureId.HOLD_2X_TURBO_SPEED)
                        if (isRightEdge && turboEnabled && !currentIsLocked) {
                            turboHoldJob?.cancel()
                            turboHoldJob = coroutineScope.launch {
                                delay(360L)
                                if (!showSeekWatermark && !showBrightnessHud && !showVolumeHud) {
                                    speedBeforeTurbo = SharedPlayerBridge.state.value.playbackSpeed
                                    SharedPlayerBridge.setSpeed(2.0f)
                                    isTurbo2xActive = true
                                }
                            }
                        }
                        try {
                            tryAwaitRelease()
                        } finally {
                            turboHoldJob?.cancel()
                            turboHoldJob = null
                            if (isTurbo2xActive) {
                                SharedPlayerBridge.setSpeed(speedBeforeTurbo)
                                isTurbo2xActive = false
                            }
                        }
                    },
                    onTap = { controlsVisible = !controlsVisible },
                    onLongPress = { offset ->
                        if (offset.x > viewWidth * 0.65f && currentPremiumConfig.isEnabled(PremiumFeatureId.HOLD_2X_TURBO_SPEED)) {
                            return@detectTapGestures // reserved for F13 2.0x turbo ramp
                        }
                        val macrosEnabled = currentPremiumConfig.isEnabled(PremiumFeatureId.GESTURE_MACRO_STUDIO)
                        if (currentIsLocked || !macrosEnabled) return@detectTapGestures
                        currentRunMacro(currentPremiumConfig.macroFor(GestureMacroSlot.LONG_PRESS_PLAYER))
                    },
                    onDoubleTap = { offset ->
                        if (currentIsLocked) return@detectTapGestures
                        val macrosEnabled = currentPremiumConfig.isEnabled(PremiumFeatureId.GESTURE_MACRO_STUDIO)
                        if (offset.x < viewWidth * 0.35f) {
                            if (macrosEnabled) currentRunMacro(currentPremiumConfig.macroFor(GestureMacroSlot.DOUBLE_TAP_LEFT))
                            else {
                                val deltaSec = currentSettings.doubleTapSeekSeconds
                                SharedPlayerBridge.seekBy(-deltaSec * 1000L)
                                doubleTapHint = "-${deltaSec}s"
                            }
                        } else if (offset.x > viewWidth * 0.65f) {
                            if (macrosEnabled) currentRunMacro(currentPremiumConfig.macroFor(GestureMacroSlot.DOUBLE_TAP_RIGHT))
                            else {
                                val deltaSec = currentSettings.doubleTapSeekSeconds
                                SharedPlayerBridge.seekBy(deltaSec * 1000L)
                                doubleTapHint = "+${deltaSec}s"
                            }
                        } else {
                            SharedPlayerBridge.togglePlayPause()
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                var gestureMode = 0 // 0=unknown, 1=horizontal seek, 2=brightness, 3=volume
                var dragAccumX = 0f
                var dragAccumY = 0f
                var startBright = 0.65f
                var startVol = 0.5f
                var lastAppliedVolStep = -1
                var dragActive = false
                detectDragGestures(
                    onDragStart = {
                        turboHoldJob?.cancel()
                        if (isTurbo2xActive) {
                            SharedPlayerBridge.setSpeed(speedBeforeTurbo)
                            isTurbo2xActive = false
                        }
                        if (!currentSettings.swipeGesturesEnabled || currentIsLocked) {
                            dragActive = false
                            return@detectDragGestures
                        }
                        dragActive = true
                        gestureMode = 0
                        dragAccumX = 0f
                        dragAccumY = 0f
                        lastAppliedVolStep = -1
                        // Read LIVE playback position (never stale closure snapshot!) so sliding forward ALWAYS moves forward!
                        val livePos = SharedPlayerBridge.state.value.positionMs.coerceAtLeast(0L)
                        seekStartMs = livePos
                        seekTargetMs = livePos
                        startBright = if (currentBrightness.isFinite()) currentBrightness.coerceIn(0.05f, 1f) else 0.65f
                        startVol = safeGetMusicVolumeFraction(audioManager)
                        volumeLevel = startVol
                    },
                    onDragEnd = {
                        if (dragActive && gestureMode == 1) {
                            SharedPlayerBridge.seekTo(seekTargetMs)
                        }
                        showSeekWatermark = false
                        showBrightnessHud = false
                        showVolumeHud = false
                        gestureMode = 0
                        dragActive = false
                        lastAppliedVolStep = -1
                    },
                    onDragCancel = {
                        showSeekWatermark = false
                        showBrightnessHud = false
                        showVolumeHud = false
                        gestureMode = 0
                        dragActive = false
                        lastAppliedVolStep = -1
                    },
                    onDrag = { change, dragAmount ->
                        if (!dragActive || !currentSettings.swipeGesturesEnabled || currentIsLocked) return@detectDragGestures
                        change.consume()
                        if (!dragAmount.x.isFinite() || !dragAmount.y.isFinite()) return@detectDragGestures
                        dragAccumX += dragAmount.x
                        dragAccumY += dragAmount.y
                        if (gestureMode == 0 && (abs(dragAccumX) > 14f || abs(dragAccumY) > 14f)) {
                            gestureMode = when {
                                abs(dragAccumX) > abs(dragAccumY) -> 1
                                change.position.x < viewWidth * 0.5f -> 2
                                else -> 3
                            }
                        }
                        when (gestureMode) {
                            1 -> {
                                val dur = SharedPlayerBridge.state.value.durationMs
                                if (dur > 0L) {
                                    val wSafe = viewWidth.takeIf { it.isFinite() && it > 1f } ?: 1f
                                    val sensitivityMs = (dur.coerceAtMost(600_000L) * 0.45f).coerceAtLeast(60_000f)
                                    val deltaMs = ((dragAccumX / wSafe) * sensitivityMs).toLong()
                                    seekTargetMs = (seekStartMs + deltaMs).coerceIn(0L, dur)
                                    showSeekWatermark = currentSettings.seekWatermarkEnabled
                                    controlsVisible = true
                                }
                            }
                            2 -> {
                                val hSafe = (viewHeight.takeIf { it.isFinite() && it > 1f } ?: 1f) * 0.65f
                                val rawB = startBright - (dragAccumY / hSafe)
                                val nextB = if (rawB.isFinite()) rawB.coerceIn(0.05f, 1f) else startBright
                                brightnessLevel = nextB
                                runCatching {
                                    activity?.window?.let { win ->
                                        val lp = win.attributes
                                        lp.screenBrightness = nextB
                                        win.attributes = lp
                                    }
                                }
                                showBrightnessHud = true
                            }
                            3 -> {
                                val hSafe = (viewHeight.takeIf { it.isFinite() && it > 1f } ?: 1f) * 0.65f
                                val rawV = startVol - (dragAccumY / hSafe)
                                val nextV = if (rawV.isFinite()) rawV.coerceIn(0f, 1f) else startVol
                                volumeLevel = nextV
                                lastAppliedVolStep = safeSetMusicVolumeStep(audioManager, nextV, lastAppliedVolStep)
                                showVolumeHud = true
                            }
                        }
                    }
                )
            }
    ) {
        // Real Hardware-Accelerated Media3 Video Surface
        if (player != null && !isAudioOnly) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    view.player = player
                    view.resizeMode = when (playbackState.aspectRatio) {
                        AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                        AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                        AspectRatioMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        AspectRatioMode.RATIO_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                        AspectRatioMode.RATIO_4_3 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            // Subtle HDR Vivid / #39 Boost Clarity edge glow sheen when enabled
            if ((settings.hdrBoostEnabled || clarityBoostOn) && !isInPipMode) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (clarityBoostOn) 0.055f else 0f),
                                    theme.primary.copy(alpha = if (clarityBoostOn) 0.11f else 0.05f)
                                ),
                                radius = 1400f
                            )
                        )
                )
            }
        } else {
            // Audio-only Ambient Visualizer Stage
            AudioVisualizerStage(
                title = playbackState.currentItem?.title ?: "Audio Player",
                subtitle = playbackState.currentItem?.folderName ?: "",
                isPlaying = playbackState.isPlaying,
                pulse = ambientPulse,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Buffering or Error Indicator
        if (playbackState.isBuffering && !isInPipMode) {
            CircularProgressIndicator(
                color = theme.primary,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        playbackState.errorMessage?.let { err ->
            if (!isInPipMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xDD1A080C))
                        .border(1.dp, Color(0xFFFF5252), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(err, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // WATERMARK SEEK OVERLAY (User Requirement: watermark showing exact move delta & timestamps)
        if (!isInPipMode) {
            SeekWatermarkOverlay(
                visible = showSeekWatermark,
                startMs = seekStartMs,
                targetMs = seekTargetMs,
                durationMs = playbackState.durationMs,
                modifier = Modifier.align(Alignment.Center)
            )

            // Double tap badge
            AnimatedVisibility(
                visible = doubleTapHint != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xBB070B14))
                        .border(1.5.dp, theme.primary, CircleShape)
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    Text(doubleTapHint ?: "", style = MaterialTheme.typography.titleLarge, color = theme.primary)
                }
            }

            // F13: Instant 2.0x Turbo Speed-Ramp pill indicator
            AnimatedVisibility(
                visible = isTurbo2xActive,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 66.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xDD080D1A))
                        .border(1.6.dp, theme.primary, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("turbo_2x_pill")
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = theme.primary, modifier = Modifier.size(18.dp))
                    Text("2.0x TURBO", color = theme.primary, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge)
                }
            }

            // Left / Right vertical gesture HUD gauges
            VerticalHudGauge(
                visible = showBrightnessHud,
                isBrightness = true,
                level = brightnessLevel,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp)
            )
            VerticalHudGauge(
                visible = showVolumeHud,
                isBrightness = false,
                level = volumeLevel,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp)
            )
        }

        // Hide all chrome when in Floating Picture-in-Picture window!
        if (!isInPipMode) {
            // Lock-screen floating unlock pill
            if (isLocked && controlsVisible) {
                Surface(
                    onClick = { isLocked = false },
                    shape = CircleShape,
                    color = Color(0xBB070B14),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, theme.primary),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 20.dp)
                        .testTag("player_unlock_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = "Unlock", tint = theme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text("Unlock", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Full Player Controls Overlay
            AnimatedVisibility(
                visible = controlsVisible && !isLocked,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xCC060912),
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color(0xE0060912)
                                )
                            )
                        )
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    // TOP BAR
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_btn")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            PrismText(
                                text = playbackState.currentItem?.title ?: "Mr Player 2.0",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                isHeroTitle = true
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = playbackState.currentItem?.folderName ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                if (settings.hdrBoostEnabled) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = theme.primary.copy(alpha = 0.25f)
                                    ) {
                                        Text("HDR", style = MaterialTheme.typography.labelSmall, color = theme.primary, modifier = Modifier.padding(horizontal = 4.dp))
                                    }
                                }
                                if (settings.backgroundPlayEnabled) {
                                    Icon(Icons.Rounded.Headphones, contentDescription = "Background Play On", tint = theme.accent, modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        // Clean 3-Dot Overflow Menu (declutters all secondary player tools into one sleek menu)
                        Box {
                            IconButton(
                                onClick = { showMoreMenu = true },
                                modifier = Modifier.testTag("player_more_menu_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Player options menu",
                                    tint = Color.White
                                )
                            }
                            DropdownMenu(
                                expanded = showMoreMenu,
                                onDismissRequest = { showMoreMenu = false },
                                containerColor = theme.menuBg
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Floating PiP Window", color = theme.textPrimary) },
                                    leadingIcon = { Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = null, tint = theme.primary) },
                                    onClick = { showMoreMenu = false; onEnterPip() },
                                    modifier = Modifier.testTag("player_pip_btn")
                                )
                                DropdownMenuItem(
                                    text = { Text("Audio & Subtitles", color = theme.textPrimary) },
                                    leadingIcon = { Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = theme.textPrimary) },
                                    onClick = { showMoreMenu = false; showTracksDialog = true },
                                    modifier = Modifier.testTag("player_tracks_btn")
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isLandscape) "Rotate: Portrait" else "Rotate: Landscape", color = theme.textPrimary) },
                                    leadingIcon = { Icon(Icons.Rounded.ScreenRotation, contentDescription = null, tint = theme.textPrimary) },
                                    onClick = {
                                        showMoreMenu = false
                                        val next = !isLandscape
                                        manualOrientationOverride = next
                                        isLandscape = next
                                        runCatching {
                                            activity?.requestedOrientation = if (next) {
                                                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                            } else {
                                                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("player_rotate_btn")
                                )
                                HorizontalDivider(color = theme.borderColor.copy(alpha = 0.25f))
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Playback Speed (${String.format(java.util.Locale.US, "%.2f", playbackState.playbackSpeed)}x)",
                                            color = theme.textPrimary
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Speed,
                                            contentDescription = null,
                                            tint = if (abs(playbackState.playbackSpeed - 1.0f) > 0.05f) theme.primary else theme.textPrimary
                                        )
                                    },
                                    onClick = { showMoreMenu = false; showSpeedDialog = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("Aspect Ratio (${playbackState.aspectRatio.label})", color = theme.textPrimary) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.AspectRatio,
                                            contentDescription = null,
                                            tint = if (playbackState.aspectRatio != AspectRatioMode.FIT) theme.primary else theme.textPrimary
                                        )
                                    },
                                    onClick = {
                                        val entries = AspectRatioMode.entries
                                        val next = entries[(entries.indexOf(playbackState.aspectRatio) + 1) % entries.size]
                                        SharedPlayerBridge.setAspectRatio(next)
                                        doubleTapHint = next.label
                                        showMoreMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Equalizer & Bass Boost", color = theme.textPrimary) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.GraphicEq,
                                            contentDescription = null,
                                            tint = if (settings.bassBoostStrength > 0) theme.primary else theme.textPrimary
                                        )
                                    },
                                    onClick = { showMoreMenu = false; showEqDialog = true }
                                )
                                val abLabel = when {
                                    playbackState.abLoopA != null && playbackState.abLoopB != null -> "A-B Loop (ON • Clear)"
                                    playbackState.abLoopA != null -> "A-B Loop (Set B)"
                                    else -> "A-B Loop (Set A)"
                                }
                                DropdownMenuItem(
                                    text = { Text(abLabel, color = theme.textPrimary) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Repeat,
                                            contentDescription = null,
                                            tint = if (playbackState.abLoopA != null) theme.primary else theme.textPrimary
                                        )
                                    },
                                    onClick = { SharedPlayerBridge.setAbLoopPoint(); showMoreMenu = false }
                                )
                                val timerLabel = if (playbackState.sleepTimerMinutes != null) {
                                    "Sleep Timer (${formatDuration(playbackState.sleepTimerRemainingSec * 1000L)})"
                                } else "Sleep Timer"
                                DropdownMenuItem(
                                    text = { Text(timerLabel, color = theme.textPrimary) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Timer,
                                            contentDescription = null,
                                            tint = if (playbackState.sleepTimerMinutes != null) theme.primary else theme.textPrimary
                                        )
                                    },
                                    onClick = { showMoreMenu = false; showSleepDialog = true }
                                )
                                HorizontalDivider(color = theme.borderColor.copy(alpha = 0.25f))
                                DropdownMenuItem(
                                    text = { Text(if (settings.hdrBoostEnabled) "HDR Boost: ON" else "HDR Boost: OFF", color = theme.textPrimary) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Hd,
                                            contentDescription = null,
                                            tint = if (settings.hdrBoostEnabled) theme.primary else theme.textPrimary
                                        )
                                    },
                                    onClick = {
                                        onUpdateSettings { it.copy(hdrBoostEnabled = !it.hdrBoostEnabled) }
                                        showMoreMenu = false
                                    }
                                )
                                if (premiumConfig.isEnabled(PremiumFeatureId.BOOST_CLARITY_HDR)) {
                                    DropdownMenuItem(
                                        text = { Text(if (clarityBoostOn) "Clarity HDR: ON" else "Clarity HDR: OFF", color = theme.textPrimary) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = if (clarityBoostOn) theme.primary else theme.textPrimary
                                            )
                                        },
                                        onClick = {
                                            clarityBoostOn = !clarityBoostOn
                                            doubleTapHint = if (clarityBoostOn) "Clarity HDR Boost ON" else "Clarity OFF"
                                            showMoreMenu = false
                                        }
                                    )
                                }
                                if (premiumConfig.isEnabled(PremiumFeatureId.VOLUME_OVERLOAD_300)) {
                                    val boostLabel = if (settings.loudnessBoostMb > 0) {
                                        "Volume Overload (${(100 + settings.loudnessBoostMb / 10).coerceAtMost(premiumConfig.maxVolumeBoostPercent)}%)"
                                    } else "Volume Overload (0–${premiumConfig.maxVolumeBoostPercent}%)"
                                    DropdownMenuItem(
                                        text = { Text(boostLabel, color = theme.textPrimary) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = if (settings.loudnessBoostMb > 0) Color(0xFFFF5252) else theme.textPrimary
                                            )
                                        },
                                        onClick = {
                                            showMoreMenu = false
                                            overloadPercent = ((volumeLevel * 100f) + (settings.loudnessBoostMb / 10f))
                                                .coerceIn(0f, premiumConfig.maxVolumeBoostPercent.toFloat())
                                            showOverloadDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // BOTTOM CONTROLS (Clutter-free seekbar + transport row)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // F1: Hover Frame Thumbnail Preview floating right above seekbar while scrubbing
                        if (premiumConfig.isEnabled(PremiumFeatureId.SEEKBAR_FRAME_PREVIEW)) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                SeekbarFramePreviewCard(
                                    visible = isScrubbingSeekbar,
                                    uriString = playbackState.currentItem?.uriString,
                                    previewMs = seekTargetMs,
                                    isVideo = !isAudioOnly
                                )
                            }
                        }

                        // Progress bar with small DOT indicator:
                        // LEFT = Remaining video time (-04:12)
                        // RIGHT = Actual total video length (12:45)
                        PrismMediaProgressBar(
                            positionMs = playbackState.positionMs,
                            durationMs = playbackState.durationMs,
                            bufferedMs = playbackState.bufferedMs,
                            onSeek = { SharedPlayerBridge.seekTo(it) },
                            onSeekPreview = { previewMs ->
                                if (!isScrubbingSeekbar) {
                                    seekStartMs = SharedPlayerBridge.state.value.positionMs.coerceAtLeast(0L)
                                }
                                isScrubbingSeekbar = true
                                seekTargetMs = previewMs
                                if (currentSettings.seekWatermarkEnabled) showSeekWatermark = true
                            },
                            onSeekEnd = {
                                isScrubbingSeekbar = false
                                showSeekWatermark = false
                            },
                            showTimes = true,
                            modifier = Modifier.testTag("player_progress_bar")
                        )

                        // Transport Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { isLocked = true; controlsVisible = true },
                                modifier = Modifier.testTag("player_lock_btn")
                            ) {
                                MorphingIcon(
                                    icon = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                    contentDescription = "Lock controls",
                                    tint = Color.White,
                                    rotateKey = isLocked
                                )
                            }

                            IconButton(onClick = { SharedPlayerBridge.skipPrevious() }) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(34.dp))
                            }

                            Surface(
                                onClick = { SharedPlayerBridge.togglePlayPause() },
                                shape = CircleShape,
                                color = theme.primary,
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .size(62.dp)
                                    .testTag("player_play_pause_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    MorphingIcon(
                                        icon = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        size = 36.dp,
                                        rotateKey = playbackState.isPlaying
                                    )
                                }
                            }

                            IconButton(onClick = { SharedPlayerBridge.skipNext() }) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(34.dp))
                            }

                            IconButton(onClick = { SharedPlayerBridge.cycleRepeatMode() }) {
                                Icon(
                                    imageVector = if (playbackState.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = "Repeat mode",
                                    tint = if (playbackState.repeatMode == Player.REPEAT_MODE_OFF) Color.White else theme.primary
                                )
                            }
                        }
                    }

                    // U4: Radial Thumb-Arc Quick Menu for one-handed speed/rotate/HDR/tracks/lock
                    if (premiumConfig.isEnabled(PremiumFeatureId.RADIAL_THUMB_ARC_MENU)) {
                        val radialActions = remember(isLandscape, settings.hdrBoostEnabled) {
                            listOf(
                                RadialActionItem("Speed", Icons.Rounded.Speed) { showSpeedDialog = true },
                                RadialActionItem("Rotate", Icons.Rounded.ScreenRotation, active = isLandscape) {
                                    val next = !isLandscape
                                    manualOrientationOverride = next
                                    isLandscape = next
                                    activity?.requestedOrientation = if (next) {
                                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                    } else {
                                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                    }
                                },
                                RadialActionItem("HDR", Icons.Rounded.Hd, active = settings.hdrBoostEnabled) {
                                    onUpdateSettings { it.copy(hdrBoostEnabled = !it.hdrBoostEnabled) }
                                },
                                RadialActionItem("Tracks", Icons.Rounded.Subtitles) { showTracksDialog = true },
                                RadialActionItem("Lock", Icons.Rounded.Lock) { isLocked = true; controlsVisible = true }
                            )
                        }
                        RadialThumbArcMenu(
                            expanded = showRadialMenu,
                            actions = radialActions,
                            onToggle = { showRadialMenu = !showRadialMenu },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 158.dp)
                        )
                    }
                }
            }
        }
    }

    if (showOverloadDialog) {
        val maxBoost = premiumConfig.maxVolumeBoostPercent.toFloat().coerceIn(100f, 300f)
        val isOverload = overloadPercent > 100f
        val barColor = if (isOverload) Color(0xFFFF3D3D) else Color(0xFF00D4FF)
        AlertDialog(
            onDismissRequest = { showOverloadDialog = false },
            containerColor = theme.menuBg,
            icon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = barColor) },
            title = {
                PrismText(
                    if (isOverload) "Overload Boost ${overloadPercent.toInt()}%" else "Volume ${overloadPercent.toInt()}%",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isOverload) "Warning: High loudness boost active via Android LoudnessEnhancer."
                        else "Slide past 100% to unlock molten-red audio overload boost up to ${maxBoost.toInt()}%.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOverload) Color(0xFFFF8A80) else theme.textSecondary
                    )
                    Slider(
                        value = overloadPercent.coerceIn(0f, maxBoost),
                        onValueChange = { nextPct ->
                            overloadPercent = nextPct
                            val sysFrac = if (nextPct.isFinite()) (nextPct / 100f).coerceIn(0f, 1f) else 0.5f
                            volumeLevel = sysFrac
                            safeSetMusicVolumeStep(audioManager, sysFrac, -1)
                            val extraMb = ((nextPct - 100f).coerceAtLeast(0f) * 10f).toInt().coerceIn(0, 2000)
                            onUpdateSettings { it.copy(loudnessBoostMb = extraMb) }
                        },
                        valueRange = 0f..maxBoost,
                        colors = SliderDefaults.colors(thumbColor = barColor, activeTrackColor = barColor)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showOverloadDialog = false }) { Text("Done", color = theme.primary) }
            }
        )
    }

    if (showSpeedDialog) {
        SpeedDialog(
            currentSpeed = playbackState.playbackSpeed,
            onSelect = { SharedPlayerBridge.setSpeed(it) },
            onDismiss = { showSpeedDialog = false }
        )
    }
    if (showEqDialog) {
        EqualizerDialog(
            settings = settings,
            onUpdate = onUpdateSettings,
            onDismiss = { showEqDialog = false }
        )
    }
    if (showSleepDialog) {
        SleepTimerDialog(
            activeMinutes = playbackState.sleepTimerMinutes,
            remainingSec = playbackState.sleepTimerRemainingSec,
            onSelect = { SharedPlayerBridge.setSleepTimer(it) },
            onDismiss = { showSleepDialog = false }
        )
    }
    if (showTracksDialog) {
        TrackSelectorDialog(
            audioTracks = playbackState.audioTracks,
            textTracks = playbackState.textTracks,
            onSelectTrack = { SharedPlayerBridge.selectTrack(it) },
            onDisableSubtitles = { SharedPlayerBridge.disableSubtitles() },
            onDismiss = { showTracksDialog = false }
        )
    }
}

private fun safeGetMusicVolumeFraction(audioManager: AudioManager): Float = runCatching {
    val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
    (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
}.getOrDefault(0.5f)

private fun safeSetMusicVolumeStep(
    audioManager: AudioManager,
    fraction: Float,
    lastAppliedStep: Int
): Int = runCatching {
    if (audioManager.isVolumeFixed) return lastAppliedStep
    val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val safeFrac = if (fraction.isFinite()) fraction.coerceIn(0f, 1f) else 0.5f
    val targetStep = (safeFrac * max).roundToInt().coerceIn(0, max)
    if (targetStep == lastAppliedStep) return lastAppliedStep
    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
    targetStep
}.getOrDefault(lastAppliedStep)

@Composable
private fun AudioVisualizerStage(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    Column(
        modifier = modifier
            .background(theme.backgroundBrush())
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(156.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(theme.primary.copy(alpha = 0.5f + pulse * 0.35f), theme.secondary.copy(alpha = 0.16f))
                    )
                )
                .border(2.dp, theme.primary.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
        }
        Spacer(Modifier.height(24.dp))
        PrismText(title, style = MaterialTheme.typography.headlineSmall, isHeroTitle = true)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = theme.textSecondary)
        Spacer(Modifier.height(26.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            val bars = 24
            val gap = size.width / bars
            for (i in 0 until bars) {
                val wave = if (isPlaying) {
                    (sin(i * 0.7f + pulse * 10f) * 0.4f + 0.55f).coerceIn(0.15f, 1f) * (0.5f + pulse * 0.5f)
                } else 0.15f
                val bh = size.height * wave
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(theme.accent, theme.primary)),
                    topLeft = Offset(i * gap + 4f, (size.height - bh) / 2f),
                    size = Size((gap - 8f).coerceAtLeast(4f), bh),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
    }
}
