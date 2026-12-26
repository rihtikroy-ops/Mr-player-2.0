package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeId
import com.example.model.LibraryViewMode
import com.example.model.MediaFolder
import com.example.model.MediaItemModel
import com.example.model.MediaKind
import com.example.model.OpenSourceStreams
import com.example.model.PlaybackUiState
import com.example.model.PlayerSettings
import com.example.model.PremiumConfig
import com.example.model.PremiumFeatureId
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsEsports
import com.example.ui.components.ExpandingFabFan
import com.example.ui.components.FolderTransitionOverlay
import com.example.ui.components.LocalPrismAnimPhase
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.PrismActionButton
import com.example.ui.components.PrismMediaProgressBar
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.components.RadialActionItem
import com.example.ui.components.SlidingGlassTabBar
import com.example.ui.components.UnifiedSearchOverlay
import com.example.ui.theme.LocalPrismTheme
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private enum class LibraryTab(val label: String) {
    FOLDERS("Folders"),
    VIDEOS("Videos"),
    MUSIC("Music"),
    STREAMS("Streams")
}

@Composable
fun LibraryScreen(
    folders: List<MediaFolder>,
    isScanning: Boolean,
    settings: PlayerSettings,
    playbackState: PlaybackUiState,
    hasMediaPermission: Boolean,
    hasAllFilesAccess: Boolean = true,
    onRequestMediaPermission: () -> Unit,
    onRequestAllFilesAccess: () -> Unit = {},
    onFolderPicked: (android.net.Uri) -> Unit,
    onSingleFilePicked: (android.net.Uri) -> Unit,
    onFolderOpened: (MediaFolder) -> Unit,
    onRemoveFolder: (String) -> Unit,
    onPlayMedia: (List<MediaItemModel>, Int) -> Unit,
    onAddAndPlayStream: (String, String) -> Unit,
    onOpenFullPlayer: () -> Unit,
    onToggleHiddenFolders: () -> Unit,
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onNavigateThemes: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onDeleteSelection: (List<MediaFolder>, List<MediaItemModel>) -> Unit = { _, _ -> },
    onTransferSelection: (List<MediaFolder>, List<MediaItemModel>, String, Boolean) -> Unit = { _, _, _, _ -> },
    onCreateFolderAndTransfer: (String, List<MediaFolder>, List<MediaItemModel>, Boolean) -> Unit = { _, _, _, _ -> },
    premiumConfig: PremiumConfig = PremiumConfig(),
    onOpenCalendarWall: () -> Unit = {},
    onOpenGravityPile: () -> Unit = {},
    onOpenVault: () -> Unit = {},
    resumePositions: Map<String, Long> = emptyMap(),
    recentSearches: List<String> = emptyList(),
    onAddRecentSearch: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val animPhaseState = LocalPrismAnimPhase.current
    var activeTab by remember { mutableStateOf(LibraryTab.FOLDERS) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var openFolder by remember { mutableStateOf<MediaFolder?>(null) }
    var pendingTransitionFolder by remember { mutableStateOf<MediaFolder?>(null) }
    var pendingTransitionOrigin by remember { mutableStateOf(Offset.Unspecified) }
    var transitionSeq by remember { mutableStateOf(0) }
    var lastTapInBox by remember { mutableStateOf(Offset.Unspecified) }
    var showStreamDialog by remember { mutableStateOf(false) }
    var showAddMenu by remember { mutableStateOf(false) }
    var showViewModeSheet by remember { mutableStateOf(false) }
    var showDisplayFieldsSheet by remember { mutableStateOf(false) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedFolderPaths by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedItemIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDestDialog by remember { mutableStateOf(false) }
    var destDialogIsMove by remember { mutableStateOf(false) }
    var xrayFolder by remember { mutableStateOf<MediaFolder?>(null) }
    var showFabFan by remember { mutableStateOf(false) }

    val clearSelection: () -> Unit = {
        selectionMode = false
        selectedFolderPaths = emptySet()
        selectedItemIds = emptySet()
    }

    val toggleFolderSelection: (MediaFolder) -> Unit = { folder ->
        selectionMode = true
        selectedFolderPaths = if (folder.path in selectedFolderPaths) {
            selectedFolderPaths - folder.path
        } else {
            selectedFolderPaths + folder.path
        }
        if (selectedFolderPaths.isEmpty() && selectedItemIds.isEmpty()) selectionMode = false
    }

    val toggleItemSelection: (MediaItemModel) -> Unit = { item ->
        if (!item.isStream) {
            selectionMode = true
            selectedItemIds = if (item.id in selectedItemIds) {
                selectedItemIds - item.id
            } else {
                selectedItemIds + item.id
            }
            if (selectedFolderPaths.isEmpty() && selectedItemIds.isEmpty()) selectionMode = false
        }
    }

    val triggerFolderOpen: (MediaFolder) -> Unit = { folder ->
        onFolderOpened(folder)
        if (theme.id == AppThemeId.LAVA_HOT || theme.id == AppThemeId.LIQUID_GLASS || theme.id == AppThemeId.ANIMATED_UI) {
            pendingTransitionOrigin = lastTapInBox
            pendingTransitionFolder = folder
            transitionSeq++
        } else {
            openFolder = folder
        }
    }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri -> uri?.let(onFolderPicked) }

    val mediaFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onSingleFilePicked) }

    BackHandler(enabled = selectionMode) {
        clearSelection()
    }

    BackHandler(enabled = !selectionMode && openFolder != null) {
        openFolder = null
    }

    val publicFolders = remember(folders, premiumConfig.vaultLockedFolderPaths, premiumConfig.enabledFeatures) {
        if (premiumConfig.isEnabled(PremiumFeatureId.BIOMETRIC_STEALTH_VAULT) &&
            premiumConfig.vaultLockedFolderPaths.isNotEmpty()
        ) {
            folders.filter { it.path !in premiumConfig.vaultLockedFolderPaths }
        } else folders
    }
    val allItems = remember(publicFolders) { publicFolders.flatMap { it.items } }
    val filteredFolders = remember(publicFolders, searchQuery) {
        if (searchQuery.isBlank()) publicFolders
        else publicFolders.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.items.any { m -> m.title.contains(searchQuery, ignoreCase = true) }
        }
    }
    val videoItems = remember(allItems, searchQuery) {
        allItems.filter { it.kind == MediaKind.VIDEO }
            .filter { searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) }
    }
    val audioItems = remember(allItems, searchQuery) {
        allItems.filter { it.kind == MediaKind.AUDIO }
            .filter { searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) }
    }

    val currentPremiumCfg by rememberUpdatedState(premiumConfig)
    val currentSettings by rememberUpdatedState(settings)
    val currentActiveTab by rememberUpdatedState(activeTab)
    val currentOpenFolder by rememberUpdatedState(openFolder)

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var prevSpread = 0f
                var pinchHandled = false
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val pinchEnabled = currentPremiumCfg.isEnabled(PremiumFeatureId.PINCH_TO_MORPH)
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.size == 1) {
                            lastTapInBox = pressed[0].position
                            prevSpread = 0f
                            pinchHandled = false
                        } else if (pinchEnabled && pressed.size >= 2) {
                            val d = hypot(
                                pressed[0].position.x - pressed[1].position.x,
                                pressed[0].position.y - pressed[1].position.y
                            )
                            if (d.isFinite() && prevSpread > 20f && !pinchHandled) {
                                val ratio = d / prevSpread
                                if (ratio > 1.28f || ratio < 0.78f) {
                                    pinchHandled = true
                                    val cycle = listOf(LibraryViewMode.LIST, LibraryViewMode.GRID_2, LibraryViewMode.GRID_3)
                                    val isFolders = currentOpenFolder == null && currentActiveTab == LibraryTab.FOLDERS
                                    val cur = if (isFolders) currentSettings.folderViewMode else currentSettings.fileViewMode
                                    val idx = cycle.indexOf(cur).coerceAtLeast(0)
                                    val nextIdx = if (ratio > 1f) (idx + 1).coerceAtMost(cycle.lastIndex) else (idx - 1).coerceAtLeast(0)
                                    val nextMode = cycle[nextIdx]
                                    if (nextMode != cur) {
                                        onUpdateSettings {
                                            if (isFolders) it.copy(folderViewMode = nextMode)
                                            else it.copy(fileViewMode = nextMode)
                                        }
                                    }
                                }
                            } else if (prevSpread == 0f) {
                                prevSpread = d
                            }
                        } else {
                            prevSpread = 0f
                            pinchHandled = false
                        }
                    }
                }
            }
    ) {
        val listState = rememberLazyListState()
        val elasticEnabled = premiumConfig.isEnabled(PremiumFeatureId.ELASTIC_SCROLL_SQUISH)
        val scrollScaleY by animateFloatAsState(
            targetValue = if (elasticEnabled && listState.isScrollInProgress) 1.018f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "elasticScrollY"
        )
        val scrollScaleX by animateFloatAsState(
            targetValue = if (elasticEnabled && listState.isScrollInProgress) 0.992f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "elasticScrollX"
        )
        val activeItem = playbackState.currentItem
        val showMiniPlayer = activeItem != null && playbackState.isPlaying && !selectionMode
        val fabFanEnabled = premiumConfig.isEnabled(PremiumFeatureId.EXPANDING_FAB_FAN)
        LaunchedEffect(fabFanEnabled) {
            if (!fabFanEnabled) showFabFan = false
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scrollScaleX
                    scaleY = scrollScaleY
                },
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = if (showMiniPlayer) 168.dp else 108.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Sleek MX-style compact header (no bloated hero banner!)
            item(key = "header") {
                val activeViewMode = if (openFolder == null && activeTab == LibraryTab.FOLDERS) {
                    settings.folderViewMode
                } else {
                    settings.fileViewMode
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (openFolder != null) {
                            IconButton(
                                onClick = { openFolder = null },
                                modifier = Modifier.testTag("folder_back_btn")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = theme.textPrimary
                                )
                            }
                        }
                        PrismText(
                            text = openFolder?.name ?: "Mr Player 2.0",
                            style = MaterialTheme.typography.headlineMedium,
                            isHeroTitle = true,
                            modifier = Modifier.weight(1f)
                        )

                        // Quick Add (+ button)
                        Box {
                            IconButton(
                                onClick = { showAddMenu = true },
                                modifier = Modifier.testTag("library_add_menu_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                theme.liquidEnabled -> Color.White.copy(alpha = 0.08f)
                                                theme.id == AppThemeId.NEON_GLOW -> Color(0xE003050C)
                                                theme.lavaEnabled -> Color(0xE81C0A06)
                                                theme.id == AppThemeId.ANIMATED_UI -> Color(0x7A120B32)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .drawWithContent {
                                            drawContent()
                                            val p = animPhaseState.value
                                            when {
                                                theme.id == AppThemeId.ANIMATED_UI -> {
                                                    val sx = cos(p) * size.width * 0.5f + size.width * 0.5f
                                                    drawCircle(
                                                        brush = Brush.linearGradient(
                                                            listOf(Color(0xFF00F6FF), Color(0xFFFF389C), Color(0xFFC266FF)),
                                                            start = Offset(sx, 0f),
                                                            end = Offset(size.width - sx, size.height)
                                                        ),
                                                        style = Stroke(width = 2.6f)
                                                    )
                                                }
                                                theme.id == AppThemeId.NEON_GLOW -> {
                                                    drawCircle(color = theme.primary.copy(alpha = 0.25f), style = Stroke(width = 6.5f))
                                                    drawCircle(color = theme.primary, style = Stroke(width = 1.8f))
                                                }
                                            }
                                        }
                                        .then(
                                            when {
                                                theme.liquidEnabled -> Modifier.border(1.2.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                                                theme.lavaEnabled -> Modifier.border(1.2.dp, Color(0xFFFF6D1A), CircleShape)
                                                else -> Modifier
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Open file, folder, or stream",
                                        tint = theme.textPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showAddMenu,
                                onDismissRequest = { showAddMenu = false },
                                containerColor = theme.menuBg
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Open Video / Audio File", color = theme.textPrimary) },
                                    leadingIcon = { Icon(Icons.Rounded.FileOpen, contentDescription = null, tint = theme.primary) },
                                    onClick = {
                                        showAddMenu = false
                                        mediaFilePicker.launch(
                                            arrayOf(
                                                "video/*",
                                                "audio/*",
                                                "audio/ac3",
                                                "audio/eac3",
                                                "audio/aac",
                                                "audio/x-aac",
                                                "application/octet-stream"
                                            )
                                        )
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Add Extra Folder", color = theme.textPrimary) },
                                    leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = theme.primary) },
                                    onClick = {
                                        showAddMenu = false
                                        folderPicker.launch(null)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Play Network Stream URL", color = theme.textPrimary) },
                                    leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, tint = theme.primary) },
                                    onClick = {
                                        showAddMenu = false
                                        showStreamDialog = true
                                    }
                                )
                                if (premiumConfig.isEnabled(PremiumFeatureId.XRAY_HOVER_PREVIEW) && filteredFolders.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("X-Ray Peek Top Folder", color = theme.textPrimary) },
                                        leadingIcon = { Icon(Icons.Rounded.Visibility, contentDescription = null, tint = theme.primary) },
                                        onClick = {
                                            showAddMenu = false
                                            xrayFolder = openFolder ?: filteredFolders.firstOrNull()
                                        }
                                    )
                                }
                                if (premiumConfig.isEnabled(PremiumFeatureId.TIMELINE_CALENDAR_WALL)) {
                                    DropdownMenuItem(
                                        text = { Text("Time-Line Calendar Wall", color = theme.textPrimary) },
                                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = theme.primary) },
                                        onClick = {
                                            showAddMenu = false
                                            onOpenCalendarWall()
                                        }
                                    )
                                }
                                if (premiumConfig.isEnabled(PremiumFeatureId.GRAVITY_FOLDER_PILE)) {
                                    DropdownMenuItem(
                                        text = { Text("Gravity Folder Pile", color = theme.textPrimary) },
                                        leadingIcon = { Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = theme.primary) },
                                        onClick = {
                                            showAddMenu = false
                                            onOpenGravityPile()
                                        }
                                    )
                                }
                                if (premiumConfig.isEnabled(PremiumFeatureId.BIOMETRIC_STEALTH_VAULT)) {
                                    DropdownMenuItem(
                                        text = { Text("Biometric Stealth Vault", color = theme.textPrimary) },
                                        leadingIcon = { Icon(Icons.Rounded.Security, contentDescription = null, tint = theme.primary) },
                                        onClick = {
                                            showAddMenu = false
                                            onOpenVault()
                                        }
                                    )
                                }
                            }
                        }

                        // Search button
                        IconButton(
                            onClick = {
                                showSearch = !showSearch
                                if (!showSearch) searchQuery = ""
                            },
                            modifier = Modifier.testTag("library_search_btn")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            theme.liquidEnabled -> Color.White.copy(alpha = 0.08f)
                                            theme.id == AppThemeId.NEON_GLOW -> Color(0xE003050C)
                                            theme.lavaEnabled -> Color(0xE81C0A06)
                                            theme.id == AppThemeId.ANIMATED_UI -> Color(0x7A120B32)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .drawWithContent {
                                        drawContent()
                                        val p = animPhaseState.value
                                        when {
                                            theme.id == AppThemeId.ANIMATED_UI -> {
                                                val sx = cos(p + 1.2f) * size.width * 0.5f + size.width * 0.5f
                                                drawCircle(
                                                    brush = Brush.linearGradient(
                                                        listOf(Color(0xFFC266FF), Color(0xFF00F6FF), Color(0xFFFF389C)),
                                                        start = Offset(sx, 0f),
                                                        end = Offset(size.width - sx, size.height)
                                                    ),
                                                    style = Stroke(width = 2.6f)
                                                )
                                            }
                                            theme.id == AppThemeId.NEON_GLOW -> {
                                                drawCircle(color = theme.secondary.copy(alpha = 0.25f), style = Stroke(width = 6.5f))
                                                drawCircle(color = theme.secondary, style = Stroke(width = 1.8f))
                                            }
                                        }
                                    }
                                    .then(
                                        when {
                                            theme.liquidEnabled -> Modifier.border(1.2.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                                            theme.lavaEnabled -> Modifier.border(1.2.dp, Color(0xFFFF6D1A), CircleShape)
                                            else -> Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = "Search media",
                                    tint = theme.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onNavigateThemes,
                            shape = CircleShape,
                            color = when {
                                theme.liquidEnabled -> Color.White.copy(alpha = 0.16f)
                                theme.lavaEnabled -> Color(0xE02A120A)
                                else -> theme.primary.copy(alpha = 0.18f)
                            }
                        ) {
                            Text(
                                text = "${theme.id.number}. ${theme.id.title}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (theme.lavaEnabled) Color(0xFFFFC84D) else theme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        if (theme.ambientReactive) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Rounded.GraphicEq,
                                contentDescription = "Ambient Active",
                                tint = theme.accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))

                        IconButton(
                            onClick = {
                                if (selectionMode) clearSelection() else selectionMode = true
                            },
                            modifier = Modifier.testTag("library_select_mode_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Checklist,
                                contentDescription = "Select folders or files",
                                tint = if (selectionMode) theme.primary else theme.textPrimary
                            )
                        }
                        IconButton(
                            onClick = { showViewModeSheet = true },
                            modifier = Modifier.testTag("library_view_mode_btn")
                        ) {
                            Icon(
                                imageVector = if (activeViewMode.isGrid) Icons.Rounded.GridView else Icons.Rounded.ViewList,
                                contentDescription = "Folder & file view mode",
                                tint = theme.textPrimary
                            )
                        }
                        IconButton(
                            onClick = { showDisplayFieldsSheet = true },
                            modifier = Modifier.testTag("library_display_fields_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Customize folder & file info",
                                tint = theme.primary
                            )
                        }
                        IconButton(
                            onClick = onToggleHiddenFolders,
                            modifier = Modifier.testTag("toggle_hidden_quick_btn")
                        ) {
                            Icon(
                                imageVector = if (settings.showHiddenFolders) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = "Toggle hidden dot folders",
                                tint = if (settings.showHiddenFolders) theme.accent else theme.textSecondary
                            )
                        }
                    }
                }
            }

            // C4: Unified Floating Search Bar with clearable Recent Search History chips (or classic search when disabled)
            item(key = "search", contentType = if (premiumConfig.isEnabled(PremiumFeatureId.PIPELINE_144FPS_LAYERS)) "search" else null) {
                AnimatedVisibility(visible = showSearch, enter = fadeIn(), exit = fadeOut()) {
                    if (premiumConfig.isEnabled(PremiumFeatureId.UNIFIED_SEARCH_HISTORY)) {
                        UnifiedSearchOverlay(
                            query = searchQuery,
                            recentSearches = recentSearches,
                            onQueryChange = { searchQuery = it },
                            onSubmitSearch = { term ->
                                val clean = term.trim()
                                if (clean.isNotBlank()) onAddRecentSearch(clean)
                            },
                            onRemoveHistory = onRemoveRecentSearch,
                            onClearHistory = onClearRecentSearches,
                            onClose = {
                                if (searchQuery.isNotBlank()) onAddRecentSearch(searchQuery.trim())
                                showSearch = false
                                searchQuery = ""
                            }
                        )
                    } else {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search folders, videos, audio...", color = theme.textSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = theme.primary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = theme.primary,
                                unfocusedBorderColor = theme.borderColor,
                                focusedTextColor = theme.textPrimary,
                                unfocusedTextColor = theme.textPrimary,
                                focusedContainerColor = if (theme.liquidEnabled) Color.White.copy(alpha = 0.08f) else Color.Transparent,
                                unfocusedContainerColor = if (theme.liquidEnabled) Color.White.copy(alpha = 0.04f) else Color.Transparent
                            ),
                            shape = RoundedCornerShape(theme.cornerRadius),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("library_search_input")
                        )
                    }
                }
            }

            // Subtle non-intrusive background scan bar
            if (isScanning) {
                item(key = "scan_bar", contentType = if (premiumConfig.isEnabled(PremiumFeatureId.PIPELINE_144FPS_LAYERS)) "scan_bar" else null) {
                    LinearProgressIndicator(
                        color = theme.primary,
                        trackColor = theme.sliderTrack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // U7: Segmented Sliding Glass Tab Selector (or classic FilterChip row when disabled)
            if (openFolder == null) {
                item(key = "tabs", contentType = if (premiumConfig.isEnabled(PremiumFeatureId.PIPELINE_144FPS_LAYERS)) "tabs" else null) {
                    if (premiumConfig.isEnabled(PremiumFeatureId.SLIDING_GLASS_TABS)) {
                        SlidingGlassTabBar(
                            labels = listOf(
                                "Folders (${filteredFolders.size})",
                                "Videos (${videoItems.size})",
                                "Music (${audioItems.size})",
                                "Streams"
                            ),
                            selectedIndex = activeTab.ordinal,
                            onSelect = { idx ->
                                activeTab = LibraryTab.entries[idx]
                                clearSelection()
                            }
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LibraryTab.entries) { tab ->
                                val selected = activeTab == tab
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        activeTab = tab
                                        clearSelection()
                                    },
                                    label = {
                                        Text(
                                            text = when (tab) {
                                                LibraryTab.FOLDERS -> "Folders (${filteredFolders.size})"
                                                LibraryTab.VIDEOS -> "Videos (${videoItems.size})"
                                                LibraryTab.MUSIC -> "Music (${audioItems.size})"
                                                LibraryTab.STREAMS -> "Streams"
                                            },
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = theme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        containerColor = theme.card,
                                        labelColor = theme.textPrimary
                                    ),
                                    modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Minimal permission prompt ONLY if device permission was denied & library has no local files
            if (!hasMediaPermission && folders.isEmpty() && openFolder == null && activeTab != LibraryTab.STREAMS) {
                item(key = "perm_banner") {
                    PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = theme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                PrismText("Media Access Needed", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Allow video & audio access to auto-load gallery & hidden folders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = theme.textSecondary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            PrismActionButton(
                                label = "Allow",
                                icon = Icons.Rounded.FolderOpen,
                                onClick = onRequestMediaPermission,
                                filled = true
                            )
                        }
                    }
                }
            }

            // Content body — dynamic List / Compact List / Grid 2 / Grid 3 modes!
            val currentFolder = openFolder?.let { sel -> folders.firstOrNull { it.path == sel.path } ?: sel }
            val display = settings.displayOptions
            val fileMode = settings.fileViewMode
            val folderMode = settings.folderViewMode

            if (currentFolder != null) {
                if (fileMode.isGrid) {
                    val cols = fileMode.columns
                    val rows = currentFolder.items.chunked(cols)
                    itemsIndexed(rows, key = { rIdx, row -> "fg_${rIdx}_${row.first().id}" }) { rIdx, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEachIndexed { cIdx, item ->
                                val realIdx = rIdx * cols + cIdx
                                MediaGridCard(
                                    item = item,
                                    display = display,
                                    compactGrid = cols >= 3,
                                    selectionMode = selectionMode,
                                    isSelected = item.id in selectedItemIds,
                                    onClick = {
                                        if (selectionMode) toggleItemSelection(item)
                                        else onPlayMedia(currentFolder.items, realIdx)
                                    },
                                    onLongClick = { toggleItemSelection(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    itemsIndexed(currentFolder.items, key = { _, it -> it.id }, contentType = { _, _ -> if (premiumConfig.isEnabled(PremiumFeatureId.PIPELINE_144FPS_LAYERS)) "media_row" else null }) { idx, item ->
                        MediaListCard(
                            item = item,
                            display = display,
                            compact = fileMode == LibraryViewMode.COMPACT_LIST,
                            selectionMode = selectionMode,
                            isSelected = item.id in selectedItemIds,
                            resumePosMs = resumePositions[item.id] ?: 0L,
                            onClick = {
                                if (selectionMode) toggleItemSelection(item)
                                else onPlayMedia(currentFolder.items, idx)
                            },
                            onLongClick = { toggleItemSelection(item) }
                        )
                    }
                }
            } else {
                when (activeTab) {
                    LibraryTab.FOLDERS -> {
                        val hasHiddenFolder = filteredFolders.any { it.isHidden }
                        if (filteredFolders.isEmpty() && hasMediaPermission && !isScanning) {
                            item(key = "empty_folders") {
                                CompactEmptyHint("No video or music folders found on this device yet.")
                            }
                        } else if (folderMode.isGrid) {
                            val cols = folderMode.columns
                            val rows = filteredFolders.chunked(cols)
                            items(rows, key = { row -> "grid_${row.first().path}" }) { rowFolders ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowFolders.forEach { folder ->
                                        FolderGridCard(
                                            folder = folder,
                                            display = display,
                                            compactGrid = cols >= 3,
                                            selectionMode = selectionMode,
                                            isSelected = folder.path in selectedFolderPaths,
                                            onClick = {
                                                if (selectionMode) toggleFolderSelection(folder)
                                                else triggerFolderOpen(folder)
                                            },
                                            onLongClick = { toggleFolderSelection(folder) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(cols - rowFolders.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            items(filteredFolders, key = { it.path }, contentType = { if (premiumConfig.isEnabled(PremiumFeatureId.PIPELINE_144FPS_LAYERS)) "folder_row" else null }) { folder ->
                                FolderListCard(
                                    folder = folder,
                                    display = display,
                                    compact = folderMode == LibraryViewMode.COMPACT_LIST,
                                    selectionMode = selectionMode,
                                    isSelected = folder.path in selectedFolderPaths,
                                    onClick = {
                                        if (selectionMode) toggleFolderSelection(folder)
                                        else triggerFolderOpen(folder)
                                    },
                                    onLongClick = { toggleFolderSelection(folder) },
                                    onRemove = folder.treeUriString?.let { uri -> { onRemoveFolder(uri) } }
                                )
                            }
                        }
                        if (settings.showHiddenFolders && hasMediaPermission && !hasAllFilesAccess && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                            item(key = "all_files_access_banner") {
                                PrismSurfaceCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("enable_all_files_access_card")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = theme.accent,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                PrismText(
                                                    text = "Unlock .dot Hidden Folders & Files",
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = "Android 11+ hides .secret / .nomedia media until All Files Access is ON.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = theme.textSecondary
                                                )
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            PrismActionButton(
                                                label = "Enable All Files",
                                                icon = Icons.Rounded.FolderOpen,
                                                onClick = onRequestAllFilesAccess,
                                                filled = true,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("enable_all_files_btn")
                                            )
                                            PrismActionButton(
                                                label = "Pick Folder",
                                                icon = Icons.Rounded.CreateNewFolder,
                                                onClick = { folderPicker.launch(null) },
                                                filled = false,
                                                modifier = Modifier.testTag("pick_hidden_folder_alt_btn")
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (settings.showHiddenFolders && hasMediaPermission && !isScanning && !hasHiddenFolder) {
                            item(key = "hidden_saf_hint") {
                                PrismSurfaceCard(
                                    onClick = { folderPicker.launch(null) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pick_hidden_folder_hint_card")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = theme.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Can't see a .dot hidden folder?",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = theme.textPrimary
                                            )
                                            Text(
                                                "Tap to manually pick any protected .secret / .nomedia folder.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = theme.textSecondary
                                            )
                                        }
                                        Icon(
                                            Icons.Rounded.CreateNewFolder,
                                            contentDescription = "Pick hidden folder",
                                            tint = theme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    LibraryTab.VIDEOS -> {
                        if (videoItems.isEmpty() && hasMediaPermission && !isScanning) {
                            item(key = "empty_videos") {
                                CompactEmptyHint("No videos found on this device yet.")
                            }
                        } else if (fileMode.isGrid) {
                            val cols = fileMode.columns
                            val rows = videoItems.chunked(cols)
                            itemsIndexed(rows, key = { rIdx, row -> "vg_${rIdx}_${row.first().id}" }) { rIdx, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEachIndexed { cIdx, item ->
                                        val realIdx = rIdx * cols + cIdx
                                        MediaGridCard(
                                            item = item,
                                            display = display,
                                            compactGrid = cols >= 3,
                                            selectionMode = selectionMode,
                                            isSelected = item.id in selectedItemIds,
                                            onClick = {
                                                if (selectionMode) toggleItemSelection(item)
                                                else onPlayMedia(videoItems, realIdx)
                                            },
                                            onLongClick = { toggleItemSelection(item) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(cols - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(videoItems, key = { _, it -> it.id }, contentType = { _, _ -> if (premiumConfig.isEnabled(PremiumFeatureId.PIPELINE_144FPS_LAYERS)) "media_row" else null }) { idx, item ->
                                MediaListCard(
                                    item = item,
                                    display = display,
                                    compact = fileMode == LibraryViewMode.COMPACT_LIST,
                                    selectionMode = selectionMode,
                                    isSelected = item.id in selectedItemIds,
                                    resumePosMs = resumePositions[item.id] ?: 0L,
                                    onClick = {
                                        if (selectionMode) toggleItemSelection(item)
                                        else onPlayMedia(videoItems, idx)
                                    },
                                    onLongClick = { toggleItemSelection(item) }
                                )
                            }
                        }
                    }

                    LibraryTab.MUSIC -> {
                        if (audioItems.isEmpty() && hasMediaPermission && !isScanning) {
                            item(key = "empty_music") {
                                CompactEmptyHint("No music or audio files found on this device yet.")
                            }
                        } else if (fileMode.isGrid) {
                            val cols = fileMode.columns
                            val rows = audioItems.chunked(cols)
                            itemsIndexed(rows, key = { rIdx, row -> "ag_${rIdx}_${row.first().id}" }) { rIdx, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEachIndexed { cIdx, item ->
                                        val realIdx = rIdx * cols + cIdx
                                        MediaGridCard(
                                            item = item,
                                            display = display,
                                            compactGrid = cols >= 3,
                                            selectionMode = selectionMode,
                                            isSelected = item.id in selectedItemIds,
                                            onClick = {
                                                if (selectionMode) toggleItemSelection(item)
                                                else onPlayMedia(audioItems, realIdx)
                                            },
                                            onLongClick = { toggleItemSelection(item) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(cols - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(audioItems, key = { _, it -> it.id }, contentType = { _, _ -> if (premiumConfig.isEnabled(PremiumFeatureId.PIPELINE_144FPS_LAYERS)) "media_row" else null }) { idx, item ->
                                MediaListCard(
                                    item = item,
                                    display = display,
                                    compact = fileMode == LibraryViewMode.COMPACT_LIST,
                                    selectionMode = selectionMode,
                                    isSelected = item.id in selectedItemIds,
                                    resumePosMs = resumePositions[item.id] ?: 0L,
                                    onClick = {
                                        if (selectionMode) toggleItemSelection(item)
                                        else onPlayMedia(audioItems, idx)
                                    },
                                    onLongClick = { toggleItemSelection(item) }
                                )
                            }
                        }
                    }

                    LibraryTab.STREAMS -> {
                        item(key = "custom_stream") {
                            PrismSurfaceCard(
                                onClick = { showStreamDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_stream_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(theme.primary.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Public, contentDescription = null, tint = theme.primary)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        PrismText("Play Network Stream URL", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "HLS (.m3u8), MP4, MKV, MP3 live streaming",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = theme.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                        itemsIndexed(OpenSourceStreams.curated, key = { _, it -> it.id }, contentType = { _, _ -> if (premiumConfig.isEnabled(PremiumFeatureId.PIPELINE_144FPS_LAYERS)) "stream_row" else null }) { idx, stream ->
                            MediaListCard(
                                item = stream,
                                display = display,
                                compact = fileMode == LibraryViewMode.COMPACT_LIST,
                                resumePosMs = resumePositions[stream.id] ?: 0L,
                                onClick = { onPlayMedia(OpenSourceStreams.curated, idx) }
                            )
                        }
                    }
                }
            }
        }

        if (showMiniPlayer && activeItem != null) {
            MiniPlayerDock(
                item = activeItem,
                state = playbackState,
                onOpenPlayer = onOpenFullPlayer,
                onTogglePlay = onTogglePlayPause,
                onSeek = onSeek,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
            )
        }

        // U11 + U1: Expanding Floating Action Menu (FAB Fan gated by Premium Admin toggle)
        if (!selectionMode && fabFanEnabled) {
            val fabActions = remember(openFolder, folders, premiumConfig) {
                buildList {
                    add(RadialActionItem("Add Folder", Icons.Rounded.CreateNewFolder) { folderPicker.launch(null) })
                    add(RadialActionItem("Pick File", Icons.Rounded.FileOpen) { mediaFilePicker.launch(arrayOf("video/*", "audio/*")) })
                    add(RadialActionItem("Stream URL", Icons.Rounded.Public) { showStreamDialog = true })
                    if (premiumConfig.isEnabled(PremiumFeatureId.BIOMETRIC_STEALTH_VAULT)) {
                        add(RadialActionItem("Vault", Icons.Rounded.Security) { onOpenVault() })
                    }
                    if (premiumConfig.isEnabled(PremiumFeatureId.TIMELINE_CALENDAR_WALL)) {
                        add(RadialActionItem("Calendar", Icons.Rounded.CalendarMonth) { onOpenCalendarWall() })
                    }
                    if (premiumConfig.isEnabled(PremiumFeatureId.GRAVITY_FOLDER_PILE)) {
                        add(RadialActionItem("Gravity", Icons.Rounded.SportsEsports) { onOpenGravityPile() })
                    }
                    if (premiumConfig.isEnabled(PremiumFeatureId.XRAY_HOVER_PREVIEW) && folders.isNotEmpty()) {
                        add(RadialActionItem("X-Ray Peek", Icons.Rounded.Visibility) {
                            xrayFolder = openFolder ?: folders.firstOrNull()
                        })
                    }
                }
            }
            ExpandingFabFan(
                expanded = showFabFan,
                actions = fabActions,
                onToggle = { showFabFan = !showFabFan },
                pillStyleEnabled = premiumConfig.isEnabled(PremiumFeatureId.MORPHING_LIQUID_PILL_MENU),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 16.dp,
                        bottom = if (showMiniPlayer) 96.dp else 16.dp
                    )
            )
        }

        val currentFolderSnap = openFolder?.let { sel -> folders.firstOrNull { it.path == sel.path } ?: sel }
        val selectableFolders = if (currentFolderSnap == null && activeTab == LibraryTab.FOLDERS) filteredFolders else emptyList()
        val selectableItems = when {
            currentFolderSnap != null -> currentFolderSnap.items
            activeTab == LibraryTab.VIDEOS -> videoItems
            activeTab == LibraryTab.MUSIC -> audioItems
            else -> emptyList()
        }
        val selectedCount = selectedFolderPaths.size + selectedItemIds.size
        val totalSelectable = selectableFolders.size + selectableItems.size
        val allSelected = totalSelectable > 0 && selectedCount >= totalSelectable

        SelectionActionBar(
            visible = selectionMode,
            selectedCount = selectedCount,
            allSelected = allSelected,
            onSelectAllToggle = {
                if (allSelected) {
                    selectedFolderPaths = emptySet()
                    selectedItemIds = emptySet()
                } else {
                    if (selectableFolders.isNotEmpty()) {
                        selectedFolderPaths = selectableFolders.map { it.path }.toSet()
                    }
                    if (selectableItems.isNotEmpty()) {
                        selectedItemIds = selectableItems.filterNot { it.isStream }.map { it.id }.toSet()
                    }
                }
            },
            onCopy = {
                destDialogIsMove = false
                showDestDialog = true
            },
            onMove = {
                destDialogIsMove = true
                showDestDialog = true
            },
            onDelete = { showDeleteDialog = true },
            onClear = clearSelection,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
        )

        val activeTransition = pendingTransitionFolder
        if (activeTransition != null) {
            FolderTransitionOverlay(
                triggerKey = "${activeTransition.path}_$transitionSeq",
                origin = pendingTransitionOrigin,
                onRevealContent = {
                    openFolder = activeTransition
                },
                onFinished = {
                    pendingTransitionFolder = null
                }
            )
        }
    }

    if (showDeleteDialog) {
        val selFolders = folders.filter { it.path in selectedFolderPaths }
        val selItems = allItems.filter { it.id in selectedItemIds }
        DeleteConfirmDialog(
            selectedCount = selFolders.size + selItems.size,
            folderCount = selFolders.size,
            useHoldToDelete = premiumConfig.isEnabled(PremiumFeatureId.HOLD_TO_DELETE_BUTTON),
            onConfirm = {
                showDeleteDialog = false
                onDeleteSelection(selFolders, selItems)
                clearSelection()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showDestDialog) {
        val selFolders = folders.filter { it.path in selectedFolderPaths }
        val selItems = allItems.filter { it.id in selectedItemIds }
        DestinationFolderDialog(
            isMove = destDialogIsMove,
            folders = folders,
            onSelectPath = { destPath ->
                showDestDialog = false
                onTransferSelection(selFolders, selItems, destPath, destDialogIsMove)
                clearSelection()
            },
            onCreateAndSelect = { folderName ->
                showDestDialog = false
                onCreateFolderAndTransfer(folderName, selFolders, selItems, destDialogIsMove)
                clearSelection()
            },
            onDismiss = { showDestDialog = false }
        )
    }

    if (showStreamDialog) {
        StreamUrlDialog(
            onDismiss = { showStreamDialog = false },
            onPlay = { title, url ->
                showStreamDialog = false
                onAddAndPlayStream(title, url)
            }
        )
    }

    xrayFolder?.let { target ->
        FolderXRayPreviewDialog(
            folder = target,
            onPlayItem = onPlayMedia,
            onOpenFolder = {
                onFolderOpened(target)
                openFolder = target
            },
            onDismiss = { xrayFolder = null }
        )
    }

    if (showViewModeSheet) {
        LibraryViewModeSheet(
            folderViewMode = settings.folderViewMode,
            fileViewMode = settings.fileViewMode,
            onSelectFolderMode = { mode -> onUpdateSettings { it.copy(folderViewMode = mode) } },
            onSelectFileMode = { mode -> onUpdateSettings { it.copy(fileViewMode = mode) } },
            onOpenDisplayFields = { showDisplayFieldsSheet = true },
            onDismiss = { showViewModeSheet = false }
        )
    }

    if (showDisplayFieldsSheet) {
        LibraryDisplayFieldsSheet(
            options = settings.displayOptions,
            onUpdateOptions = { next -> onUpdateSettings { it.copy(displayOptions = next) } },
            onDismiss = { showDisplayFieldsSheet = false }
        )
    }
}

@Composable
private fun CompactEmptyHint(text: String) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textSecondary,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
private fun MiniPlayerDock(
    item: MediaItemModel,
    state: PlaybackUiState,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(
        isFooter = true,
        onClick = onOpenPlayer,
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_player_dock")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MediaThumbnail(
                    item = item,
                    iconSize = 20.dp,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    PrismText(item.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (state.isPlaying) "Playing • Tap to expand" else "Paused • Background ready",
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                }
                IconButton(onClick = onTogglePlay, modifier = Modifier.testTag("mini_play_pause_btn")) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = theme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            PrismMediaProgressBar(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                bufferedMs = state.bufferedMs,
                onSeek = onSeek,
                showTimes = true
            )
        }
    }
}

@Composable
private fun StreamUrlDialog(
    onDismiss: () -> Unit,
    onPlay: (String, String) -> Unit
) {
    val theme = LocalPrismTheme.current
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        title = { PrismText("Play Network Stream", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("https://... (.mp4 / .m3u8 / .mp3)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_url_input")
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onPlay(title, url) },
                modifier = Modifier.testTag("stream_play_confirm_btn")
            ) {
                Text("Play Now", color = theme.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = theme.textSecondary)
            }
        }
    )
}
