package com.example.player

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import com.example.model.AspectRatioMode
import com.example.model.MediaItemModel
import com.example.model.PlaybackUiState
import com.example.model.PlayerSettings
import com.example.model.TrackInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Coordinates the single hardware-accelerated ExoPlayer owned by [PrismPlaybackService]
 * with Compose UI screens and Picture-in-Picture state.
 */
object SharedPlayerBridge {

    private val _playerFlow = MutableStateFlow<ExoPlayer?>(null)
    val playerFlow: StateFlow<ExoPlayer?> = _playerFlow.asStateFlow()

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    val audioFx = AudioFxController()

    private var pendingPlaylist: List<MediaItemModel> = emptyList()
    private var pendingIndex: Int = 0
    private var pendingStartPosMs: Long = 0L
    private var pendingSettings: PlayerSettings = PlayerSettings()
    private var appContext: Context? = null
    private var listenerAttached: Player.Listener? = null
    private var pendingSeekTargetMs: Long? = null
    private var pendingSeekUntilMs: Long = 0L

    private fun safeDurationMs(player: ExoPlayer): Long {
        val raw = player.duration
        return if (raw == C.TIME_UNSET || raw < 0L) 0L else raw
    }

    private fun clearPendingSeek() {
        pendingSeekTargetMs = null
        pendingSeekUntilMs = 0L
    }

    fun ensureServiceStarted(context: Context) {
        appContext = context.applicationContext
        if (_playerFlow.value != null) return
        val intent = Intent(context, PrismPlaybackService::class.java)
        runCatching {
            context.startService(intent)
        }.onFailure {
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }
    }

    fun attachServicePlayer(context: Context, player: ExoPlayer) {
        appContext = context.applicationContext
        _playerFlow.value = player
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying, audioSessionId = player.audioSessionId) }
                if (isPlaying) {
                    audioFx.attachSession(
                        context = appContext,
                        sessionId = player.audioSessionId,
                        preset = pendingSettings.eqPreset,
                        bassStrength = pendingSettings.bassBoostStrength,
                        loudnessMb = pendingSettings.loudnessBoostMb,
                        enableVisualizer = pendingSettings.ambientVisualizerEnabled
                    )
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                _state.update {
                    it.copy(
                        isBuffering = playbackState == Player.STATE_BUFFERING,
                        durationMs = safeDurationMs(player),
                        bufferedMs = player.bufferedPosition.coerceAtLeast(0L),
                        audioSessionId = player.audioSessionId
                    )
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                clearPendingSeek()
                val idx = player.currentMediaItemIndex
                val matched = _state.value.playlist.getOrNull(idx)
                _state.update {
                    it.copy(
                        currentItem = matched ?: it.currentItem,
                        durationMs = safeDurationMs(player),
                        positionMs = player.currentPosition.coerceAtLeast(0L),
                        videoWidth = 0,
                        videoHeight = 0,
                        abLoopA = null,
                        abLoopB = null,
                        errorMessage = null
                    )
                }
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    val swap = videoSize.unappliedRotationDegrees == 90 ||
                        videoSize.unappliedRotationDegrees == 270
                    val effW = if (swap) videoSize.height else videoSize.width
                    val effH = if (swap) videoSize.width else videoSize.height
                    _state.update { cur ->
                        if (cur.videoWidth == effW && cur.videoHeight == effH) cur
                        else cur.copy(videoWidth = effW, videoHeight = effH)
                    }
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                extractTracks(tracks)
            }

            override fun onPlayerError(error: PlaybackException) {
                val msg = when {
                    error.cause?.message?.contains("403") == true ->
                        "Stream blocked by server (HTTP 403). Try another stream or local file."
                    error.cause?.message?.contains("404") == true ->
                        "Stream not found (HTTP 404). Check the URL and try again."
                    else -> error.localizedMessage ?: "Playback failed"
                }
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = msg
                    )
                }
            }
        }
        listenerAttached = listener
        player.addListener(listener)

        if (pendingPlaylist.isNotEmpty()) {
            loadAndPlayInternal(player, pendingPlaylist, pendingIndex, pendingStartPosMs, pendingSettings)
            pendingPlaylist = emptyList()
        }
    }

    fun detachServicePlayer() {
        val player = _playerFlow.value
        listenerAttached?.let { player?.removeListener(it) }
        listenerAttached = null
        audioFx.release()
        _playerFlow.value = null
    }

    fun playList(
        context: Context,
        items: List<MediaItemModel>,
        startIndex: Int,
        startPosMs: Long = 0L,
        settings: PlayerSettings = pendingSettings
    ) {
        if (items.isEmpty()) return
        clearPendingSeek()
        pendingSettings = settings
        val safeIdx = startIndex.coerceIn(0, items.lastIndex)
        _state.update {
            it.copy(
                playlist = items,
                currentItem = items[safeIdx],
                positionMs = startPosMs.coerceAtLeast(0L),
                durationMs = items[safeIdx].durationMs.coerceAtLeast(0L),
                videoWidth = 0,
                videoHeight = 0,
                errorMessage = null,
                playbackSpeed = settings.defaultSpeed
            )
        }
        val player = _playerFlow.value
        if (player == null) {
            pendingPlaylist = items
            pendingIndex = safeIdx
            pendingStartPosMs = startPosMs
            ensureServiceStarted(context)
        } else {
            loadAndPlayInternal(player, items, safeIdx, startPosMs, settings)
        }
    }

    private fun loadAndPlayInternal(
        player: ExoPlayer,
        items: List<MediaItemModel>,
        startIndex: Int,
        startPosMs: Long,
        settings: PlayerSettings
    ) {
        val mediaItems = items.map { item ->
            val builder = MediaItem.Builder()
                .setMediaId(item.id)
                .setUri(item.uriString)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(item.title)
                        .setArtist(item.folderName)
                        .build()
                )
            inferExplicitMimeType(item)?.let { builder.setMimeType(it) }
            builder.build()
        }
        runCatching {
            player.setMediaItems(mediaItems, startIndex, startPosMs.coerceAtLeast(0L))
            player.setPlaybackSpeed(settings.defaultSpeed.coerceIn(0.25f, 4.0f))
            player.prepare()
            player.play()
        }.onFailure { err ->
            _state.update { it.copy(isPlaying = false, isBuffering = false, errorMessage = err.localizedMessage ?: "Playback failed") }
            return
        }
        audioFx.attachSession(
            context = appContext,
            sessionId = player.audioSessionId,
            preset = settings.eqPreset,
            bassStrength = settings.bassBoostStrength,
            loudnessMb = settings.loudnessBoostMb,
            enableVisualizer = settings.ambientVisualizerEnabled
        )
    }

    fun syncProgress() {
        val player = _playerFlow.value ?: return
        val rawPos = player.currentPosition.coerceAtLeast(0L)
        val dur = safeDurationMs(player)
        val buf = player.bufferedPosition.coerceAtLeast(0L)
        val playing = player.isPlaying
        val sessionId = player.audioSessionId

        val now = android.os.SystemClock.elapsedRealtime()
        val pending = pendingSeekTargetMs
        val pos = if (pending != null) {
            val settled = kotlin.math.abs(rawPos - pending) <= 1_500L
            if (settled || now >= pendingSeekUntilMs) {
                clearPendingSeek()
                rawPos
            } else {
                // Keep optimistic target so UI slider NEVER snaps backward while decoder catches up
                pending
            }
        } else {
            rawPos
        }

        val cur = _state.value
        val a = cur.abLoopA
        val b = cur.abLoopB
        if (pending == null && a != null && b != null && b > a && pos >= b) {
            seekTo(a)
            return
        }
        val effectiveDur = if (dur > 0L) dur else cur.durationMs
        if (cur.positionMs != pos || cur.durationMs != effectiveDur || cur.bufferedMs != buf ||
            cur.isPlaying != playing || cur.audioSessionId != sessionId
        ) {
            _state.value = cur.copy(
                positionMs = pos,
                durationMs = effectiveDur,
                bufferedMs = buf,
                isPlaying = playing,
                audioSessionId = sessionId
            )
        }
    }

    fun togglePlayPause() {
        val player = _playerFlow.value ?: return
        if (player.isPlaying) player.pause() else player.play()
    }

    fun pause() {
        _playerFlow.value?.pause()
    }

    fun play() {
        _playerFlow.value?.play()
    }

    fun stopAndClear() {
        clearPendingSeek()
        val player = _playerFlow.value ?: return
        player.stop()
        player.clearMediaItems()
        _state.value = PlaybackUiState()
    }

    fun seekTo(posMs: Long) {
        val player = _playerFlow.value ?: return
        val dur = safeDurationMs(player).takeIf { it > 0L } ?: _state.value.durationMs
        val target = if (dur > 0L) posMs.coerceIn(0L, dur) else posMs.coerceAtLeast(0L)
        pendingSeekTargetMs = target
        pendingSeekUntilMs = android.os.SystemClock.elapsedRealtime() + 1_600L
        runCatching { player.seekTo(target) }
        _state.update { it.copy(positionMs = target) }
    }

    fun seekBy(deltaMs: Long) {
        val player = _playerFlow.value ?: return
        val basePos = pendingSeekTargetMs ?: player.currentPosition.coerceAtLeast(0L)
        seekTo(basePos + deltaMs)
    }

    fun skipNext() {
        runCatching { _playerFlow.value?.seekToNextMediaItem() }
    }

    fun skipPrevious() {
        runCatching { _playerFlow.value?.seekToPreviousMediaItem() }
    }

    fun setSpeed(speed: Float) {
        val clamped = if (speed.isFinite()) speed.coerceIn(0.25f, 4.0f) else 1.0f
        runCatching { _playerFlow.value?.setPlaybackSpeed(clamped) }
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun setAspectRatio(mode: AspectRatioMode) {
        _state.update { it.copy(aspectRatio = mode) }
    }

    fun cycleRepeatMode() {
        val player = _playerFlow.value ?: return
        val next = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ONE
            Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_ALL
            else -> Player.REPEAT_MODE_OFF
        }
        player.repeatMode = next
        _state.update { it.copy(repeatMode = next) }
    }

    fun toggleMute() {
        val player = _playerFlow.value ?: return
        val muted = !_state.value.isMuted
        player.volume = if (muted) 0f else 1f
        _state.update { it.copy(isMuted = muted) }
    }

    fun setAbLoopPoint() {
        val pos = _playerFlow.value?.currentPosition ?: return
        val current = _state.value
        when {
            current.abLoopA == null -> _state.update { it.copy(abLoopA = pos, abLoopB = null) }
            current.abLoopB == null && pos > current.abLoopA -> _state.update { it.copy(abLoopB = pos) }
            else -> _state.update { it.copy(abLoopA = null, abLoopB = null) }
        }
    }

    fun setSleepTimer(minutes: Int?) {
        _state.update {
            it.copy(
                sleepTimerMinutes = minutes,
                sleepTimerRemainingSec = (minutes ?: 0) * 60L
            )
        }
    }

    fun tickSleepTimer() {
        val cur = _state.value
        if (cur.sleepTimerMinutes == null || cur.sleepTimerRemainingSec <= 0L) return
        val next = cur.sleepTimerRemainingSec - 1L
        if (next <= 0L) {
            _playerFlow.value?.pause()
            _state.update { it.copy(sleepTimerMinutes = null, sleepTimerRemainingSec = 0L) }
        } else {
            _state.update { it.copy(sleepTimerRemainingSec = next) }
        }
    }

    fun applySettings(settings: PlayerSettings) {
        pendingSettings = settings
        val session = _playerFlow.value?.audioSessionId ?: 0
        if (session > 0) {
            audioFx.attachSession(
                context = appContext,
                sessionId = session,
                preset = settings.eqPreset,
                bassStrength = settings.bassBoostStrength,
                loudnessMb = settings.loudnessBoostMb,
                enableVisualizer = settings.ambientVisualizerEnabled
            )
        }
    }

    fun selectTrack(track: TrackInfo) {
        val player = _playerFlow.value ?: return
        val groups = player.currentTracks.groups
        val group = groups.getOrNull(track.groupIndex) ?: return
        val params = player.trackSelectionParameters.buildUpon()
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex))
            .build()
        player.trackSelectionParameters = params
    }

    fun disableSubtitles() {
        val player = _playerFlow.value ?: return
        val params = player.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
        player.trackSelectionParameters = params
    }

    private fun extractTracks(tracks: Tracks) {
        val video = mutableListOf<TrackInfo>()
        val audio = mutableListOf<TrackInfo>()
        val text = mutableListOf<TrackInfo>()
        var fallbackW = 0
        var fallbackH = 0
        tracks.groups.forEachIndexed { gIdx, group ->
            for (tIdx in 0 until group.length) {
                val format = group.getTrackFormat(tIdx)
                val codecLabel = formatCodecLabel(format.sampleMimeType)
                val channelLabel = when (format.channelCount) {
                    1 -> "Mono"
                    2 -> "Stereo"
                    6 -> "5.1ch"
                    8 -> "7.1ch"
                    in 3..16 -> "${format.channelCount}ch"
                    else -> ""
                }
                val info = TrackInfo(
                    groupIndex = gIdx,
                    trackIndex = tIdx,
                    label = buildString {
                        if (!format.label.isNullOrBlank()) append(format.label)
                        else if (group.type == C.TRACK_TYPE_VIDEO && format.height > 0) append("${format.height}p")
                        else if (!format.language.isNullOrBlank()) append(format.language?.uppercase())
                        else append("Track ${tIdx + 1}")
                        if (group.type == C.TRACK_TYPE_AUDIO) {
                            if (codecLabel.isNotBlank()) append(" • $codecLabel")
                            if (channelLabel.isNotBlank()) append(" • $channelLabel")
                        }
                        if (format.sampleRate > 0) append(" • ${format.sampleRate / 1000}kHz")
                    },
                    language = format.language ?: "",
                    selected = group.isTrackSelected(tIdx),
                    isText = group.type == C.TRACK_TYPE_TEXT
                )
                when (group.type) {
                    C.TRACK_TYPE_VIDEO -> {
                        video.add(info)
                        if (group.isTrackSelected(tIdx) && format.width > 0 && format.height > 0) {
                            val swap = format.rotationDegrees == 90 || format.rotationDegrees == 270
                            fallbackW = if (swap) format.height else format.width
                            fallbackH = if (swap) format.width else format.height
                        }
                    }
                    C.TRACK_TYPE_AUDIO -> audio.add(info)
                    C.TRACK_TYPE_TEXT -> text.add(info)
                }
            }
        }
        _state.update { cur ->
            val useFallback = cur.videoWidth == 0 && cur.videoHeight == 0 && fallbackW > 0 && fallbackH > 0
            cur.copy(
                videoTracks = video,
                audioTracks = audio,
                textTracks = text,
                videoWidth = if (useFallback) fallbackW else cur.videoWidth,
                videoHeight = if (useFallback) fallbackH else cur.videoHeight
            )
        }
    }

    private fun inferExplicitMimeType(item: MediaItemModel): String? {
        val ext = item.fileExtension.ifBlank {
            item.uriString.substringBefore('?').substringAfterLast('.', "")
        }.lowercase()
        return when (ext) {
            "ac3" -> MimeTypes.AUDIO_AC3
            "eac3", "ec3" -> MimeTypes.AUDIO_E_AC3
            "ac4" -> MimeTypes.AUDIO_AC4
            "aac", "aac3", "adts" -> MimeTypes.AUDIO_AAC
            "dts" -> MimeTypes.AUDIO_DTS
            "dtshd" -> MimeTypes.AUDIO_DTS_HD
            "truehd", "thd", "mlp" -> MimeTypes.AUDIO_TRUEHD
            "flac" -> MimeTypes.AUDIO_FLAC
            "alac" -> MimeTypes.AUDIO_ALAC
            "opus" -> MimeTypes.AUDIO_OPUS
            "m3u8" -> MimeTypes.APPLICATION_M3U8
            "mpd" -> MimeTypes.APPLICATION_MPD
            else -> null
        }
    }

    private fun formatCodecLabel(mime: String?): String = when (mime?.lowercase()) {
        MimeTypes.AUDIO_AC3 -> "AC3"
        MimeTypes.AUDIO_E_AC3 -> "E-AC3"
        MimeTypes.AUDIO_E_AC3_JOC -> "E-AC3 Atmos"
        MimeTypes.AUDIO_AC4 -> "AC-4"
        MimeTypes.AUDIO_AAC -> "AAC"
        MimeTypes.AUDIO_DTS -> "DTS"
        MimeTypes.AUDIO_DTS_HD -> "DTS-HD"
        MimeTypes.AUDIO_TRUEHD -> "TrueHD"
        MimeTypes.AUDIO_FLAC -> "FLAC"
        MimeTypes.AUDIO_ALAC -> "ALAC"
        MimeTypes.AUDIO_OPUS -> "Opus"
        MimeTypes.AUDIO_VORBIS -> "Vorbis"
        MimeTypes.AUDIO_MPEG -> "MP3"
        MimeTypes.AUDIO_MPEG_L2 -> "MP2"
        MimeTypes.AUDIO_WAV -> "WAV"
        MimeTypes.AUDIO_RAW -> "PCM"
        else -> ""
    }
}
