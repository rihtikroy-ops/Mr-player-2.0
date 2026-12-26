package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.model.AdminAuthHelper
import com.example.model.GestureMacroSlot
import com.example.model.MacroAction
import com.example.model.MediaFolder
import com.example.model.MediaItemModel
import com.example.model.PremiumConfig
import com.example.ui.components.BiometricHelper
import com.example.ui.components.LocalDeviceTilt
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.PrismActionButton
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.theme.LocalPrismTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * #49 Biometric Stealth Vault:
 * - Fingerprint or Primary PIN unlocks real hidden/vaulted folders.
 * - Decoy PIN opens a completely realistic empty safe vault.
 */
@Composable
fun BiometricVaultScreen(
    folders: List<MediaFolder>,
    config: PremiumConfig,
    onUpdateConfig: ((PremiumConfig) -> PremiumConfig) -> Unit,
    onPlayMedia: (List<MediaItemModel>, Int) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val bioAvailable = remember(context) { BiometricHelper.canUseBiometric(context) }

    var vaultState by remember { mutableStateOf(0) } // 0=locked, 1=real unlocked, 2=decoy unlocked
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    BackHandler { onBack() }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("vault_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
            }
            PrismText("Stealth Vault", style = MaterialTheme.typography.headlineSmall, isHeroTitle = true, modifier = Modifier.weight(1f))
            if (vaultState != 0) {
                IconButton(onClick = { vaultState = 0; pinInput = "" }) {
                    Icon(Icons.Rounded.Lock, contentDescription = "Lock Vault", tint = theme.primary)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (vaultState == 0) {
            PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = theme.primary, modifier = Modifier.size(48.dp))
                    PrismText("Locked Private Vault", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Enter Primary PIN or Fingerprint to access vaulted folders. Decoy PIN opens an empty safe view.",
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textSecondary
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 8) { pinInput = it.filter { c -> c.isDigit() }; pinError = null } },
                        label = { Text("Enter PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth().testTag("vault_pin_input")
                    )
                    pinError?.let { Text(it, color = Color(0xFFFF5252), style = MaterialTheme.typography.bodySmall) }
                    PrismActionButton(
                        label = "Unlock Vault",
                        icon = Icons.Rounded.Security,
                        onClick = {
                            when {
                                AdminAuthHelper.verifyPin(pinInput, config.vaultPrimaryPinHash) -> {
                                    vaultState = 1
                                    pinInput = ""
                                }
                                AdminAuthHelper.verifyPin(pinInput, config.vaultDecoyPinHash) -> {
                                    vaultState = 2
                                    pinInput = ""
                                }
                                else -> pinError = "Wrong PIN. Try again."
                            }
                        },
                        filled = true,
                        modifier = Modifier.fillMaxWidth().testTag("vault_unlock_btn")
                    )
                    PrismActionButton(
                        label = if (bioAvailable) "Unlock with Fingerprint" else "Fingerprint Unavailable",
                        icon = Icons.Rounded.Fingerprint,
                        onClick = {
                            if (activity != null && bioAvailable) {
                                BiometricHelper.authenticate(
                                    activity = activity,
                                    title = "Stealth Vault",
                                    subtitle = "Verify fingerprint to open private folders",
                                    onSuccess = { vaultState = 1 },
                                    onError = { pinError = it }
                                )
                            } else {
                                onShowMessage("Fingerprint not enrolled on device — enter PIN.")
                            }
                        },
                        filled = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else if (vaultState == 2) {
            // Decoy safe vault: completely realistic empty private vault
            PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(48.dp))
                    PrismText("Vault is Empty", style = MaterialTheme.typography.titleMedium)
                    Text("No private folders have been added yet.", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                }
            }
        } else {
            // Real vault unlocked
            val lockedPaths = config.vaultLockedFolderPaths
            val vaultedFolders = remember(folders, lockedPaths) { folders.filter { it.path in lockedPaths } }
            val otherFolders = remember(folders, lockedPaths) { folders.filter { it.path !in lockedPaths } }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 32.dp)) {
                item {
                    Text("LOCKED IN VAULT (${vaultedFolders.size})", style = MaterialTheme.typography.labelSmall, color = theme.primary)
                }
                if (vaultedFolders.isEmpty()) {
                    item {
                        Text("Tap any folder below to lock it inside your private vault.", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                    }
                } else {
                    items(vaultedFolders, key = { "v_${it.path}" }) { f ->
                        PrismSurfaceCard(
                            onClick = { if (f.items.isNotEmpty()) onPlayMedia(f.items, 0) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = theme.primary)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    PrismText(f.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${f.fileCount} files", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                                }
                                TextButton(onClick = {
                                    onUpdateConfig { it.copy(vaultLockedFolderPaths = it.vaultLockedFolderPaths - f.path) }
                                }) { Text("Remove", color = Color(0xFFFF5252)) }
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("ADD FOLDERS TO VAULT", style = MaterialTheme.typography.labelSmall, color = theme.primary)
                }
                items(otherFolders.take(40), key = { "a_${it.path}" }) { f ->
                    PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = theme.folderColor)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                PrismText(f.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text("${f.fileCount} files • ${f.path}", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            TextButton(onClick = {
                                onUpdateConfig { it.copy(vaultLockedFolderPaths = it.vaultLockedFolderPaths + f.path) }
                            }) { Text("Lock", color = theme.primary) }
                        }
                    }
                }
            }
        }
    }
}

/**
 * #59 Gesture Macro Studio Menu
 */
@Composable
fun GestureMacroStudioScreen(
    config: PremiumConfig,
    onUpdateConfig: ((PremiumConfig) -> PremiumConfig) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    BackHandler { onBack() }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("macro_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
                }
                Column {
                    PrismText("Gesture Macro Studio", style = MaterialTheme.typography.headlineSmall, isHeroTitle = true)
                    Text("Map player gestures to your favorite actions", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                }
            }
        }
        items(GestureMacroSlot.entries, key = { it.name }) { slot ->
            val current = config.macroFor(slot)
            PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Gesture, contentDescription = null, tint = theme.primary)
                        Spacer(Modifier.width(8.dp))
                        PrismText(slot.label, style = MaterialTheme.typography.titleSmall)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MacroAction.entries, key = { it.name }) { action ->
                            FilterChip(
                                selected = current == action,
                                onClick = {
                                    onUpdateConfig { cur ->
                                        val next = cur.gestureMacros.toMutableMap()
                                        next[slot.name] = action.name
                                        cur.copy(gestureMacros = next)
                                    }
                                },
                                label = { Text(action.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = theme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * #60 Time-Line Calendar Wall Menu
 */
@Composable
fun TimelineCalendarWallScreen(
    folders: List<MediaFolder>,
    onPlayMedia: (List<MediaItemModel>, Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    BackHandler { onBack() }

    val fmt = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val grouped = remember(folders) {
        folders.flatMap { it.items }
            .distinctBy { it.id }
            .sortedByDescending { it.bestTimestampMs }
            .groupBy { item ->
                val ts = item.bestTimestampMs
                if (ts > 0L) fmt.format(Date(ts)) else "Undated Media"
            }
            .entries.toList()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("calendar_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
                }
                Column {
                    PrismText("Time-Line Calendar Wall", style = MaterialTheme.typography.headlineSmall, isHeroTitle = true)
                    Text("All media grouped chronologically by month", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                }
            }
        }
        if (grouped.isEmpty()) {
            item {
                PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        Text("No media items scanned yet.", color = theme.textSecondary)
                    }
                }
            }
        }
        items(grouped, key = { it.key }) { (month, itemsInMonth) ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = theme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    PrismText(month, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Surface(shape = CircleShape, color = theme.primary.copy(alpha = 0.2f)) {
                        Text(
                            "${itemsInMonth.size} items",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                itemsInMonth.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            val idx = itemsInMonth.indexOf(item).coerceAtLeast(0)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, theme.borderColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .clickable { onPlayMedia(itemsInMonth, idx) }
                            ) {
                                MediaThumbnail(item = item, modifier = Modifier.fillMaxSize())
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .background(Color(0x99000000))
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        item.title,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/**
 * #26 Tactile Gravity Folder Pile Sandbox
 */
private class GravityTileState(
    val folder: MediaFolder,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var dragged: Boolean = false
)

@Composable
fun GravityFolderPileScreen(
    folders: List<MediaFolder>,
    onOpenFolder: (MediaFolder) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val tiltHolder = LocalDeviceTilt.current
    val density = LocalDensity.current
    BackHandler { onBack() }

    val pileFolders = remember(folders) { folders.take(14) }
    val tiles = remember(pileFolders) {
        mutableStateListOf<GravityTileState>().apply {
            pileFolders.forEachIndexed { idx, f ->
                add(GravityTileState(f, x = 40f + (idx % 3) * 260f, y = 40f + (idx / 3) * 180f))
            }
        }
    }
    var frameTick by remember { mutableStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("gravity_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
            }
            Column(Modifier.weight(1f)) {
                PrismText("Gravity Folder Pile", style = MaterialTheme.typography.titleLarge, isHeroTitle = true)
                Text("Tilt phone or toss folders around!", style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
            }
            IconButton(onClick = {
                tiles.forEachIndexed { idx, t ->
                    t.vx = ((idx % 2) * 2 - 1) * 18f
                    t.vy = -24f
                }
            }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Bounce all", tint = theme.primary)
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val maxW = with(density) { maxWidth.toPx() }
            val maxH = with(density) { maxHeight.toPx() }
            val tileW = with(density) { 112.dp.toPx() }
            val tileH = with(density) { 82.dp.toPx() }

            LaunchedEffect(maxW, maxH) {
                while (true) {
                    withFrameNanos {
                        val t = tiltHolder.tilt.value
                        val gx = -t.x * 1.15f
                        val gy = (t.y * 1.15f + 0.55f).coerceIn(-1.4f, 1.8f)
                        tiles.forEach { tile ->
                            if (!tile.dragged) {
                                tile.vx = (tile.vx + gx) * 0.96f
                                tile.vy = (tile.vy + gy) * 0.96f
                                tile.x += tile.vx
                                tile.y += tile.vy
                                if (tile.x < 8f) { tile.x = 8f; tile.vx = -tile.vx * 0.65f }
                                if (tile.x > maxW - tileW - 8f) { tile.x = maxW - tileW - 8f; tile.vx = -tile.vx * 0.65f }
                                if (tile.y < 8f) { tile.y = 8f; tile.vy = -tile.vy * 0.65f }
                                if (tile.y > maxH - tileH - 8f) { tile.y = maxH - tileH - 8f; tile.vy = -tile.vy * 0.58f }
                            }
                        }
                        frameTick++
                    }
                }
            }

            // Read frameTick so offsets redraw at 60fps
            val _tick = frameTick
            tiles.forEachIndexed { idx, tile ->
                var wasDragged by remember(tile.folder.path) { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .offset { IntOffset(tile.x.roundToInt() + (_tick - _tick), tile.y.roundToInt()) }
                        .size(112.dp, 82.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(theme.card.copy(alpha = 0.88f))
                        .border(1.4.dp, theme.borderColor, RoundedCornerShape(18.dp))
                        .pointerInput(tile.folder.path, maxW, maxH) {
                            detectDragGestures(
                                onDragStart = {
                                    tile.dragged = true
                                    wasDragged = false
                                },
                                onDragEnd = { tile.dragged = false },
                                onDragCancel = { tile.dragged = false },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (kotlin.math.abs(dragAmount.x) > 2f || kotlin.math.abs(dragAmount.y) > 2f) {
                                        wasDragged = true
                                    }
                                    tile.x = (tile.x + dragAmount.x).coerceIn(0f, (maxW - tileW).coerceAtLeast(0f))
                                    tile.y = (tile.y + dragAmount.y).coerceIn(0f, (maxH - tileH).coerceAtLeast(0f))
                                    tile.vx = dragAmount.x * 0.85f
                                    tile.vy = dragAmount.y * 0.85f
                                }
                            )
                        }
                        .clickable {
                            if (!wasDragged) onOpenFolder(tile.folder)
                            wasDragged = false
                        }
                        .padding(8.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(Icons.Rounded.Folder, contentDescription = null, tint = theme.folderColor, modifier = Modifier.size(26.dp))
                        Text(
                            text = tile.folder.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${tile.folder.fileCount} files",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.textSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * #28 X-Ray Folder Peek Preview Dialog
 */
@Composable
fun FolderXRayPreviewDialog(
    folder: MediaFolder,
    onPlayItem: (List<MediaItemModel>, Int) -> Unit,
    onOpenFolder: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.menuBg,
        icon = { Icon(Icons.Rounded.Visibility, contentDescription = null, tint = theme.primary) },
        title = {
            Column {
                PrismText("X-Ray Peek: ${folder.name}", style = MaterialTheme.typography.titleMedium)
                Text("${folder.fileCount} items • ${folder.fileTypesSummary}", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
            }
        },
        text = {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(folder.items.take(12), key = { _, it -> it.id }) { idx, item ->
                    Column(
                        modifier = Modifier
                            .width(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onDismiss(); onPlayItem(folder.items, idx) }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            MediaThumbnail(item = item, modifier = Modifier.fillMaxSize())
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x99000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(item.title, style = MaterialTheme.typography.labelSmall, color = theme.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onDismiss(); onOpenFolder() }) { Text("Open Folder", color = theme.primary) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = theme.textSecondary) }
        }
    )
}
