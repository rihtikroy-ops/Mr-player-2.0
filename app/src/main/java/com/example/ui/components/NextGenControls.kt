package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppThemeId
import com.example.ui.theme.LocalPrismTheme
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * U7: Segmented Sliding Glass Tab Selector with fluid spring blob sliding across tabs.
 */
@Composable
fun SlidingGlassTabBar(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val count = labels.size.coerceAtLeast(1)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .background(
                when {
                    theme.liquidEnabled -> Color.White.copy(alpha = 0.09f)
                    theme.lavaEnabled -> Color(0xCC1E0905)
                    theme.id == AppThemeId.NEON_GLOW -> Color(0xD804060E)
                    else -> theme.card.copy(alpha = 0.55f)
                }
            )
            .border(1.dp, theme.borderColor.copy(alpha = 0.65f), CircleShape)
            .padding(4.dp)
    ) {
        val segmentW = maxWidth / count
        val offsetX by animateDpAsState(
            targetValue = segmentW * selectedIndex.coerceIn(0, count - 1),
            animationSpec = spring(
                dampingRatio = if (theme.liquidEnabled) 0.52f else 0.72f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "tab_blob_x"
        )

        // Sliding liquid blob pill
        Box(
            modifier = Modifier
                .offset(x = offsetX)
                .width(segmentW)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(theme.primary.copy(alpha = 0.88f), theme.secondary.copy(alpha = 0.85f))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            labels.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable { onSelect(idx) }
                        .testTag("tab_${label.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) Color.White else theme.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * U15: Tactile Theme-Shaped Toggle Chip (cracked magma rim on LAVA_HOT, crystal pill on LIQUID_GLASS,
 * neon plasma tube on NEON_GLOW, aurora glow on ANIMATED_UI).
 */
@Composable
fun ThemeTactileChip(
    label: String,
    selected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val shape = when {
        theme.lavaEnabled -> RoundedCornerShape(10.dp)
        theme.liquidEnabled -> CircleShape
        theme.id == AppThemeId.NEON_GLOW -> RoundedCornerShape(12.dp)
        else -> RoundedCornerShape(16.dp)
    }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
        label = "chip_scale"
    )
    val bgBrush = when {
        selected && theme.lavaEnabled -> Brush.linearGradient(listOf(Color(0xFF6B1A06), Color(0xFF330C04)))
        selected && theme.liquidEnabled -> Brush.verticalGradient(listOf(Color(0xC8A88AFF), Color(0xCC5B40F0)))
        selected -> Brush.horizontalGradient(listOf(theme.primary.copy(alpha = 0.85f), theme.secondary.copy(alpha = 0.82f)))
        else -> Brush.linearGradient(listOf(theme.card.copy(alpha = 0.45f), theme.card.copy(alpha = 0.30f)))
    }
    val borderColor = when {
        selected && theme.lavaEnabled -> Color(0xFFFFD54F)
        selected && theme.id == AppThemeId.NEON_GLOW -> Color(0xFF00FFF5)
        selected -> Color.White.copy(alpha = 0.78f)
        else -> theme.borderColor.copy(alpha = 0.55f)
    }
    Row(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(bgBrush)
            .border(BorderStroke(if (selected) 1.4.dp else 1.dp, borderColor), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else theme.textSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
            color = if (selected) Color.White else theme.textPrimary,
            maxLines = 1
        )
    }
}

/**
 * U16: Inline Expandable Settings Option Drawer with smooth spring expand/collapse & chevron rotation.
 */
@Composable
fun InlineExpandableDrawer(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = theme.primary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    PrismText(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                MorphingIcon(
                    icon = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = theme.primary,
                    rotateKey = expanded
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.78f, stiffness = 360f)) + fadeIn(),
                exit = shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 420f)) + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), content = content)
            }
        }
    }
}

/**
 * U14: 1-second Hold-to-Delete animated circular fill-ring button to prevent accidental deletions.
 */
@Composable
fun HoldToDeleteButton(
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Hold to Delete"
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }

    Box(
        modifier = modifier
            .height(50.dp)
            .clip(CircleShape)
            .background(Color(0x33FF4D5A))
            .border(1.4.dp, Color(0xFFFF4D5A), CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        val job = scope.launch {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            progress.snapTo(0f)
                            progress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 950, easing = LinearEasing)
                            )
                            if (progress.value >= 0.99f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmed()
                            }
                        }
                        tryAwaitRelease()
                        job.cancel()
                        if (progress.value < 0.99f) {
                            scope.launch { progress.animateTo(0f, tween(200)) }
                        }
                    }
                )
            }
            .padding(horizontal = 18.dp)
            .testTag("hold_to_delete_btn"),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(26.dp)) {
                    drawArc(
                        color = Color(0x55FF4D5A),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFFF4D5A),
                        startAngle = -90f,
                        sweepAngle = 360f * progress.value,
                        useCenter = false,
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = Color(0xFFFF6B76), modifier = Modifier.size(16.dp))
            }
            Text(label, color = Color(0xFFFF6B76), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
        }
    }
}

data class RadialActionItem(
    val label: String,
    val icon: ImageVector,
    val active: Boolean = false,
    val onClick: () -> Unit
)

/**
 * U4: Radial Thumb-Arc Quick Menu for one-handed video player controls.
 */
@Composable
fun RadialThumbArcMenu(
    expanded: Boolean,
    actions: List<RadialActionItem>,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    Box(modifier = modifier, contentAlignment = Alignment.BottomEnd) {
        actions.forEachIndexed { idx, action ->
            val fraction = if (actions.size > 1) idx.toFloat() / (actions.size - 1) else 0.5f
            val angleRad = PI * (0.58 + fraction * 0.42) // fans cleanly upward-left from thumb corner
            val radiusDp = 112f
            val tx by animateFloatAsState(
                targetValue = if (expanded) (cos(angleRad) * radiusDp).toFloat() else 0f,
                animationSpec = spring(dampingRatio = 0.52f, stiffness = 360f),
                label = "arc_x_$idx"
            )
            val ty by animateFloatAsState(
                targetValue = if (expanded) (-sin(angleRad) * radiusDp).toFloat() else 0f,
                animationSpec = spring(dampingRatio = 0.52f, stiffness = 360f),
                label = "arc_y_$idx"
            )
            val sc by animateFloatAsState(
                targetValue = if (expanded) 1f else 0f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "arc_s_$idx"
            )

            if (sc > 0.05f) {
                Surface(
                    onClick = {
                        action.onClick()
                        onToggle()
                    },
                    shape = CircleShape,
                    color = if (action.active) theme.primary else Color(0xCC0A1020),
                    border = BorderStroke(1.2.dp, if (action.active) Color.White else theme.primary.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .offset(x = tx.dp, y = ty.dp)
                        .graphicsLayer { scaleX = sc; scaleY = sc; alpha = sc.coerceIn(0f, 1f) }
                        .size(48.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(
                            action.icon,
                            contentDescription = action.label,
                            tint = if (action.active) MaterialTheme.colorScheme.onPrimary else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            action.label,
                            fontSize = 8.sp,
                            color = if (action.active) MaterialTheme.colorScheme.onPrimary else Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Surface(
            onClick = onToggle,
            shape = CircleShape,
            color = if (expanded) theme.primary else Color(0xBB0A1020),
            border = BorderStroke(1.4.dp, if (expanded) Color.White else theme.primary),
            shadowElevation = 8.dp,
            modifier = Modifier
                .size(50.dp)
                .testTag("radial_arc_toggle_btn")
        ) {
            Box(contentAlignment = Alignment.Center) {
                MorphingIcon(
                    icon = if (expanded) Icons.Rounded.Close else Icons.Rounded.Add,
                    contentDescription = "Quick Arc Menu",
                    tint = if (expanded) MaterialTheme.colorScheme.onPrimary else theme.primary,
                    rotateKey = expanded
                )
            }
        }
    }
}

/**
 * U11: Expanding Floating Action Menu (FAB Fan) + U1 Morphing Liquid Pill Menu.
 */
@Composable
fun ExpandingFabFan(
    expanded: Boolean,
    actions: List<RadialActionItem>,
    onToggle: () -> Unit,
    pillStyleEnabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + scaleIn(initialScale = if (pillStyleEnabled) 0.7f else 0.92f, animationSpec = spring(dampingRatio = 0.62f, stiffness = 400f)),
            exit = fadeOut() + scaleOut(targetScale = if (pillStyleEnabled) 0.7f else 0.92f)
        ) {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                actions.forEach { item ->
                    Surface(
                        onClick = {
                            onToggle()
                            item.onClick()
                        },
                        shape = if (pillStyleEnabled) CircleShape else RoundedCornerShape(10.dp),
                        color = if (pillStyleEnabled) theme.menuBg.copy(alpha = 0.94f) else theme.surface.copy(alpha = 0.96f),
                        border = if (pillStyleEnabled) BorderStroke(1.2.dp, theme.borderColor) else null,
                        shadowElevation = if (pillStyleEnabled) 8.dp else 2.dp,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = theme.textPrimary
                            )
                            Icon(item.icon, contentDescription = item.label, tint = theme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        Surface(
            onClick = onToggle,
            shape = CircleShape,
            color = theme.primary,
            border = BorderStroke(1.4.dp, Color.White.copy(alpha = 0.65f)),
            modifier = Modifier
                .size(56.dp)
                .shadow(10.dp, CircleShape, ambientColor = theme.primary, spotColor = theme.primary)
                .testTag("library_fab_fan_btn")
        ) {
            Box(contentAlignment = Alignment.Center) {
                MorphingIcon(
                    icon = if (expanded) Icons.Rounded.Close else Icons.Rounded.Add,
                    contentDescription = "Quick actions",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    size = 26.dp,
                    rotateKey = expanded
                )
            }
        }
    }
}

/**
 * C4: Unified Floating Search Bar with clearable Recent Search History chips.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnifiedSearchOverlay(
    query: String,
    recentSearches: List<String>,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    PrismSurfaceCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("unified_search_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search folders, videos, AC3/music...", color = theme.textSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = theme.primary) },
                trailingIcon = {
                    IconButton(onClick = {
                        if (query.isNotBlank()) {
                            onSubmitSearch(query)
                            onQueryChange("")
                        } else {
                            onClose()
                        }
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close search", tint = theme.textSecondary)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.primary,
                    unfocusedBorderColor = theme.borderColor.copy(alpha = 0.65f),
                    focusedTextColor = theme.textPrimary,
                    unfocusedTextColor = theme.textPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("unified_search_input")
            )

            if (recentSearches.isNotEmpty() && query.isBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = theme.primary, modifier = Modifier.size(16.dp))
                        Text("Recent", style = MaterialTheme.typography.labelSmall, color = theme.primary)
                    }
                    TextButton(onClick = onClearHistory) {
                        Text("Clear", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentSearches.take(8).forEach { term ->
                        ThemeTactileChip(
                            label = term,
                            selected = false,
                            icon = Icons.Rounded.History,
                            onClick = { onQueryChange(term) }
                        )
                    }
                }
            } else if (query.isNotBlank()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { onSubmitSearch(query) }) {
                        Text("Save to History", color = theme.primary, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
