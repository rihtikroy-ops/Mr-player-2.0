package com.example.model

enum class AppThemeId(
    val number: Int,
    val title: String,
    val subtitle: String,
    val isComingSoon: Boolean = false,
    val isPremium: Boolean = false
) {
    FLAT_COLOR(1, "Flat Color Pro", "Modify every color, gradient, shade & depth"),
    NEON_GLOW(2, "Neon Glow", "Electric neon UI, text, folders & menus"),
    FROSTY_GLASS(3, "Frosty Freeze", "Frozen crystal glass lake aesthetic"),
    ANIMATED_UI(4, "Fully Animated", "Living kinetic buttons, tabs, text & sliders", isPremium = true),
    LIQUID_GLASS(5, "Liquid Glass", "Transparent fluid glass reacting to touch", isPremium = true),
    LAVA_HOT(6, "Lava Hot", "Molten magma glow across every control", isPremium = true),
    CUSTOM_STUDIO(7, "Custom Studio", "Gallery images & colors on any UI slot"),
    AMBIENT_SYNC(8, "Ambient Music", "Beat-reactive colors & jumping music text"),
    SUNSET_TROPICAL(9, "Sunset Tropical", "Safe golden-hour coral ocean glass theme"),
    COMING_SOON(10, "Coming Soon", "Next-gen holographic theme in progress", isComingSoon = true),
    THUNDERSTORM(11, "Thunderstorm UI", "Live storm clouds, rain streaks & lightning flashes", isPremium = true),
    FERROFLUID(12, "Magnetic Ferrofluid", "Liquid obsidian chrome spikes pulsing with sound", isPremium = true),
    MERCURY_METAL(13, "Mercury Liquid Metal", "T-1000 liquid silver sheen & morphing puddles", isPremium = true),
    PHOENIX_EMBER(14, "Phoenix Ember Ash", "Burning obsidian, rising embers & fiery ash drift", isPremium = true),
    LIVING_MOSS(15, "Living Moss Raindrop", "Deep emerald moss glass with sliding rain droplets", isPremium = true)
}

data class FlatColorConfig(
    val primaryHex: Long = 0xFF00D4FF,
    val secondaryHex: Long = 0xFF7B61FF,
    val backgroundHex: Long = 0xFF0B0E17,
    val surfaceHex: Long = 0xFF141A29,
    val cardHex: Long = 0xFF1C2438,
    val textHex: Long = 0xFFF4F7FF,
    val subTextHex: Long = 0xFF9AA8C7,
    val folderHex: Long = 0xFF00E5FF,
    val sliderActiveHex: Long = 0xFF00D4FF,
    val sliderTrackHex: Long = 0xFF2B3550,
    val gradientStartHex: Long = 0xFF0B1426,
    val gradientEndHex: Long = 0xFF1A1033,
    val useGradient: Boolean = true,
    val gradientAngleDeg: Float = 135f,
    val shadeDepthDp: Float = 8f,
    val cornerRadiusDp: Float = 18f
)

data class CustomThemeConfig(
    val backgroundImagePath: String? = null,
    val backgroundTintHex: Long = 0xAA080B12,
    val headerImagePath: String? = null,
    val headerColorHex: Long = 0xCC111726,
    val footerImagePath: String? = null,
    val footerColorHex: Long = 0xCC111726,
    val buttonImagePath: String? = null,
    val buttonColorHex: Long = 0xFF00C2FF,
    val folderImagePath: String? = null,
    val folderTintHex: Long = 0xFFFFB74D,
    val menuImagePath: String? = null,
    val menuColorHex: Long = 0xEE182033,
    val sliderActiveHex: Long = 0xFF00E5FF,
    val sliderThumbHex: Long = 0xFFFFFFFF,
    val sliderTrackHex: Long = 0x66FFFFFF,
    val textHex: Long = 0xFFFFFFFF
)

enum class CustomSlot(val label: String) {
    BACKGROUND("Screen Background"),
    HEADER("Header / Top Bar"),
    FOOTER("Bottom Nav / Footer"),
    BUTTON("Buttons & Cards"),
    FOLDER("Folder Icon"),
    MENU("Popup Menu & Dialogs")
}

enum class LibraryViewMode(val label: String, val columns: Int, val isGrid: Boolean) {
    LIST("List View", 1, false),
    COMPACT_LIST("Compact List", 1, false),
    GRID_2("Grid (2 Col)", 2, true),
    GRID_3("Grid (3 Col)", 3, true)
}

data class LibraryDisplayOptions(
    val showSize: Boolean = true,
    val showFileCount: Boolean = true,
    val showFileTypes: Boolean = true,
    val showCreatedDate: Boolean = true,
    val showNewBadge: Boolean = true,
    val showLastOpened: Boolean = true,
    val showPath: Boolean = true
)

data class PlayerSettings(
    val showHiddenFolders: Boolean = true,
    val backgroundPlayEnabled: Boolean = true,
    val autoPipEnabled: Boolean = true,
    val autoRotateByVideo: Boolean = true,
    val ambientVisualizerEnabled: Boolean = true,
    val seekWatermarkEnabled: Boolean = true,
    val swipeGesturesEnabled: Boolean = true,
    val doubleTapSeekSeconds: Int = 10,
    val defaultSpeed: Float = 1.0f,
    val resumePlayback: Boolean = true,
    val hdrBoostEnabled: Boolean = true,
    val eqPreset: EqPreset = EqPreset.HDR_CINEMA,
    val bassBoostStrength: Int = 350,
    val loudnessBoostMb: Int = 0,
    val folderViewMode: LibraryViewMode = LibraryViewMode.LIST,
    val fileViewMode: LibraryViewMode = LibraryViewMode.LIST,
    val displayOptions: LibraryDisplayOptions = LibraryDisplayOptions()
)

enum class EqPreset(val label: String, val bandsDb: List<Int>) {
    FLAT("Flat", listOf(0, 0, 0, 0, 0)),
    HDR_CINEMA("HDR Cinema", listOf(400, 150, -100, 250, 450)),
    BASS_TURBO("Bass Turbo", listOf(700, 500, 0, -100, 150)),
    VOCAL_CRISP("Vocal Crisp", listOf(-150, 100, 500, 400, 100)),
    CONCERT_HALL("Concert", listOf(350, 200, 100, 300, 500)),
    NIGHT_MODE("Night", listOf(-200, 150, 350, 150, -250))
}

enum class AspectRatioMode(val label: String) {
    FIT("Fit"),
    FILL("Fill"),
    ZOOM("Zoom"),
    RATIO_16_9("16:9"),
    RATIO_4_3("4:3")
}

enum class MediaKind {
    VIDEO,
    AUDIO
}

data class MediaItemModel(
    val id: String,
    val title: String,
    val uriString: String,
    val folderName: String,
    val folderPath: String,
    val isHidden: Boolean,
    val kind: MediaKind,
    val sizeBytes: Long = 0L,
    val durationMs: Long = 0L,
    val resolutionLabel: String = "",
    val isStream: Boolean = false,
    val fileExtension: String = "",
    val dateAddedMs: Long = 0L,
    val dateModifiedMs: Long = 0L,
    val lastOpenedMs: Long = 0L
) {
    val bestTimestampMs: Long
        get() = when {
            dateAddedMs > 0L && dateModifiedMs > 0L -> maxOf(dateAddedMs, dateModifiedMs)
            dateAddedMs > 0L -> dateAddedMs
            else -> dateModifiedMs
        }

    val isNewlyCreated: Boolean
        get() {
            val ts = bestTimestampMs
            return ts > 0L && (System.currentTimeMillis() - ts) in 0L..(48L * 3600L * 1000L)
        }
}

data class MediaFolder(
    val path: String,
    val name: String,
    val isHidden: Boolean,
    val treeUriString: String?,
    val items: List<MediaItemModel>,
    val lastOpenedMs: Long = 0L
) {
    val videoCount: Int get() = items.count { it.kind == MediaKind.VIDEO }
    val audioCount: Int get() = items.count { it.kind == MediaKind.AUDIO }
    val fileCount: Int get() = items.size
    val totalSizeBytes: Long get() = items.sumOf { it.sizeBytes.coerceAtLeast(0L) }
    val fileTypesSummary: String
        get() {
            val exts = items.mapNotNull { it.fileExtension.takeIf { e -> e.isNotBlank() }?.uppercase() }
                .distinct()
            return if (exts.isNotEmpty()) {
                val head = exts.take(4).joinToString(", ")
                if (exts.size > 4) "$head +${exts.size - 4}" else head
            } else {
                buildList {
                    if (videoCount > 0) add("Video")
                    if (audioCount > 0) add("Audio")
                }.joinToString(", ")
            }
        }
    val latestCreatedMs: Long
        get() = items.maxOfOrNull { it.bestTimestampMs } ?: 0L
    val isNewlyCreated: Boolean
        get() {
            val ts = latestCreatedMs
            return ts > 0L && (System.currentTimeMillis() - ts) in 0L..(48L * 3600L * 1000L)
        }
}

data class TrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String,
    val selected: Boolean,
    val isText: Boolean
)

data class PlaybackUiState(
    val currentItem: MediaItemModel? = null,
    val playlist: List<MediaItemModel> = emptyList(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val aspectRatio: AspectRatioMode = AspectRatioMode.FIT,
    val repeatMode: Int = 0,
    val isMuted: Boolean = false,
    val audioSessionId: Int = 0,
    val abLoopA: Long? = null,
    val abLoopB: Long? = null,
    val sleepTimerMinutes: Int? = null,
    val sleepTimerRemainingSec: Long = 0L,
    val errorMessage: String? = null,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val videoTracks: List<TrackInfo> = emptyList(),
    val audioTracks: List<TrackInfo> = emptyList(),
    val textTracks: List<TrackInfo> = emptyList()
) {
    val remainingMs: Long get() = (durationMs - positionMs).coerceAtLeast(0L)
}

object OpenSourceStreams {
    val curated: List<MediaItemModel> = listOf(
        MediaItemModel(
            id = "stream_bbb_hls",
            title = "Big Buck Bunny (Mux Adaptive HLS)",
            uriString = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            folderName = "Network Streams",
            folderPath = "streams://open",
            isHidden = false,
            kind = MediaKind.VIDEO,
            resolutionLabel = "Adaptive HLS",
            isStream = true
        ),
        MediaItemModel(
            id = "stream_tears_of_steel_hls",
            title = "Tears of Steel (Open Sci-Fi HLS)",
            uriString = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            folderName = "Network Streams",
            folderPath = "streams://open",
            isHidden = false,
            kind = MediaKind.VIDEO,
            resolutionLabel = "HD HLS",
            isStream = true
        ),
        MediaItemModel(
            id = "stream_sintel_mp4",
            title = "Sintel — Trailer (W3C MP4)",
            uriString = "https://media.w3.org/2010/05/sintel/trailer.mp4",
            folderName = "Network Streams",
            folderPath = "streams://open",
            isHidden = false,
            kind = MediaKind.VIDEO,
            resolutionLabel = "MP4",
            isStream = true
        ),
        MediaItemModel(
            id = "stream_flower_cc0",
            title = "Blossom Macro (MDN CC0 MP4)",
            uriString = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4",
            folderName = "Network Streams",
            folderPath = "streams://open",
            isHidden = false,
            kind = MediaKind.VIDEO,
            resolutionLabel = "CC0 MP4",
            isStream = true
        )
    )
}
