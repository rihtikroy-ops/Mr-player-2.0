package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import com.example.model.AppThemeId
import com.example.ui.theme.LocalPrismTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Full-screen GPU Canvas transition played when opening a folder:
 * - LAVA_HOT: Basalt rock cracks flash bright molten magma -> rock slabs split apart & ember shards scatter!
 * - LIQUID_GLASS: Crystal pane fractures with prismatic shards -> expanding vortex portal hole zooms into folder files!
 * - ANIMATED_UI: Spinning aurora ring portal expands cleanly into the folder!
 * Calls [onRevealContent] mid-flight so the folder's files are already rendered beneath the breaking surface.
 */
@Composable
fun FolderTransitionOverlay(
    triggerKey: String,
    origin: Offset,
    onRevealContent: () -> Unit,
    onFinished: () -> Unit
) {
    val theme = LocalPrismTheme.current
    val progress = remember(triggerKey) { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        var revealed = false
        val duration = when (theme.id) {
            AppThemeId.LAVA_HOT -> 420
            AppThemeId.LIQUID_GLASS -> 400
            AppThemeId.ANIMATED_UI -> 340
            else -> 180
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing)
        ) {
            if (!revealed && value >= 0.42f) {
                revealed = true
                onRevealContent()
            }
        }
        if (!revealed) onRevealContent()
        onFinished()
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .testTag("folder_transition_overlay")
    ) {
        val t = progress.value
        val w = size.width
        val h = size.height
        val cx = if (origin != Offset.Unspecified) origin.x.coerceIn(w * 0.12f, w * 0.88f) else w * 0.5f
        val cy = if (origin != Offset.Unspecified) origin.y.coerceIn(h * 0.16f, h * 0.84f) else h * 0.45f
        val maxR = hypot(w, h) * 0.92f

        when (theme.id) {
            AppThemeId.LAVA_HOT -> {
                // Phase 1 (0..0.42): cracks ignite across dark basalt slab
                // Phase 2 (0.38..1.0): jagged rock halves split apart left/right with flying ember shards!
                val crackIn = (t / 0.38f).coerceIn(0f, 1f)
                val splitOut = ((t - 0.32f) / 0.68f).coerceIn(0f, 1f)
                val fadeOut = (1f - splitOut * 1.15f).coerceIn(0f, 1f)

                val slabShiftX = w * 0.66f * splitOut * splitOut
                val leftSlab = Path().apply {
                    moveTo(-40f - slabShiftX, -20f)
                    lineTo(cx - slabShiftX + 24f, -20f)
                    lineTo(cx - slabShiftX - 42f, cy * 0.45f)
                    lineTo(cx - slabShiftX + 34f, cy)
                    lineTo(cx - slabShiftX - 58f, h * 0.68f)
                    lineTo(cx - slabShiftX + 18f, h + 20f)
                    lineTo(-40f - slabShiftX, h + 20f)
                    close()
                }
                val rightSlab = Path().apply {
                    moveTo(w + 40f + slabShiftX, -20f)
                    lineTo(cx + slabShiftX + 24f, -20f)
                    lineTo(cx + slabShiftX - 42f, cy * 0.45f)
                    lineTo(cx + slabShiftX + 34f, cy)
                    lineTo(cx + slabShiftX - 58f, h * 0.68f)
                    lineTo(cx + slabShiftX + 18f, h + 20f)
                    lineTo(w + 40f + slabShiftX, h + 20f)
                    close()
                }
                drawPath(leftSlab, color = Color(0xFF1A0A06).copy(alpha = (0.86f * fadeOut).coerceIn(0f, 1f)))
                drawPath(rightSlab, color = Color(0xFF150805).copy(alpha = (0.86f * fadeOut).coerceIn(0f, 1f)))

                // Fiery magma seam along both cracked edges
                val edgeGlow = Path().apply {
                    moveTo(cx + 24f, -20f)
                    lineTo(cx - 42f, cy * 0.45f)
                    lineTo(cx + 34f, cy)
                    lineTo(cx - 58f, h * 0.68f)
                    lineTo(cx + 18f, h + 20f)
                }
                val glowAlpha = (if (t < 0.45f) crackIn else fadeOut).coerceIn(0f, 1f)
                drawPath(
                    edgeGlow,
                    color = Color(0xFFFF4500).copy(alpha = glowAlpha * 0.85f),
                    style = Stroke(width = 18f + 22f * crackIn * (1f - splitOut * 0.6f), cap = StrokeCap.Round)
                )
                drawPath(
                    edgeGlow,
                    color = Color(0xFFFFD84D).copy(alpha = glowAlpha),
                    style = Stroke(width = 5f + 7f * crackIn, cap = StrokeCap.Round)
                )

                // Branching glowing magma cracks radiating from tap origin
                for (i in 0 until 8) {
                    val angle = (i * (2f * PI / 8f) + (i % 2) * 0.22).toFloat()
                    val len = (110f + (i % 3) * 75f) * (0.3f + crackIn * 0.9f) + splitOut * 160f
                    val midLen = len * 0.52f
                    val bend = if (i % 2 == 0) 0.20f else -0.22f
                    val pMid = Offset(cx + cos(angle + bend) * midLen, cy + sin(angle + bend) * midLen)
                    val pEnd = Offset(cx + cos(angle) * len, cy + sin(angle) * len)
                    val crackPath = Path().apply {
                        moveTo(cx, cy)
                        lineTo(pMid.x, pMid.y)
                        lineTo(pEnd.x, pEnd.y)
                    }
                    drawPath(crackPath, Color(0xFFFF5500).copy(alpha = glowAlpha * 0.9f), style = Stroke(8f, cap = StrokeCap.Round))
                    drawPath(crackPath, Color(0xFFFFEA66).copy(alpha = glowAlpha), style = Stroke(2.6f, cap = StrokeCap.Round))
                }

                // Flying lava rock shards & glowing embers
                for (i in 0 until 16) {
                    val angle = (i * (2f * PI / 16f) + 0.17).toFloat()
                    val dist = (28f + splitOut * (w * 0.58f + (i % 4) * 55f))
                    val sx = cx + cos(angle) * dist
                    val sy = cy + sin(angle) * dist + splitOut * splitOut * 120f
                    val shardSize = (10f + (i % 4) * 7f) * (1f - splitOut * 0.45f)
                    val rot = splitOut * (if (i % 2 == 0) 140f else -140f)
                    withTransform({ rotate(rot, Offset(sx, sy)) }) {
                        val shard = Path().apply {
                            moveTo(sx, sy - shardSize)
                            lineTo(sx + shardSize * 0.9f, sy + shardSize * 0.2f)
                            lineTo(sx + shardSize * 0.2f, sy + shardSize)
                            lineTo(sx - shardSize * 0.8f, sy + shardSize * 0.1f)
                            close()
                        }
                        drawPath(shard, Color(0xFF2B100A).copy(alpha = fadeOut))
                        drawPath(shard, Color(0xFFFF7A1A).copy(alpha = fadeOut * 0.9f), style = Stroke(2.2f))
                    }
                }
            }

            AppThemeId.LIQUID_GLASS -> {
                // Expanding glass-hole / portal vortex zooming into the folder files + flying crystal shards!
                val shatter = (t / 0.36f).coerceIn(0f, 1f)
                val openHole = ((t - 0.16f) / 0.84f).coerceIn(0f, 1f)
                val fadeOut = (1f - openHole * 1.05f).coerceIn(0f, 1f)
                val holeR = 26f + maxR * openHole * openHole

                // Concentric luminous vortex portal ring zooming outward
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color.Transparent,
                            Color(0x36FFFFFF).copy(alpha = fadeOut * 0.55f),
                            Color(0x6640F8EE).copy(alpha = fadeOut * 0.72f),
                            Color(0x709F7EFF).copy(alpha = fadeOut * 0.55f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = (holeR * 1.35f).coerceAtLeast(40f)
                    ),
                    radius = holeR * 1.35f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = fadeOut * 0.95f),
                    radius = holeR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 6f + (1f - openHole) * 14f)
                )
                drawCircle(
                    color = Color(0xFF42F4EC).copy(alpha = fadeOut * 0.82f),
                    radius = holeR * 0.84f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.2f)
                )
                drawCircle(
                    color = Color(0xFFAA84FF).copy(alpha = fadeOut * 0.75f),
                    radius = holeR * 0.68f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.4f)
                )

                // Crisp radial crystal glass fracture lines snapping out on tap
                for (i in 0 until 12) {
                    val angle = (i * (2f * PI / 12f) + (i % 3) * 0.08).toFloat()
                    val rStart = 18f + openHole * maxR * 0.25f
                    val rEnd = rStart + (160f + (i % 4) * 85f) * shatter
                    drawLine(
                        color = Color.White.copy(alpha = fadeOut * 0.9f),
                        start = Offset(cx + cos(angle) * rStart, cy + sin(angle) * rStart),
                        end = Offset(cx + cos(angle) * rEnd, cy + sin(angle) * rEnd),
                        strokeWidth = 2.2f + (i % 2) * 1.1f,
                        cap = StrokeCap.Round
                    )
                }

                // Flying refracting glass triangle shards
                for (i in 0 until 14) {
                    val angle = (i * (2f * PI / 14f) + 0.12).toFloat()
                    val dist = 30f + openHole * (w * 0.68f + (i % 3) * 60f)
                    val sx = cx + cos(angle) * dist
                    val sy = cy + sin(angle) * dist
                    val sz = (14f + (i % 4) * 9f) * (1f - openHole * 0.3f)
                    withTransform({ rotate(openHole * (if (i % 2 == 0) 95f else -95f), Offset(sx, sy)) }) {
                        val tri = Path().apply {
                            moveTo(sx, sy - sz)
                            lineTo(sx + sz * 0.85f, sy + sz * 0.65f)
                            lineTo(sx - sz * 0.72f, sy + sz * 0.45f)
                            close()
                        }
                        drawPath(tri, Color.White.copy(alpha = fadeOut * 0.28f))
                        drawPath(
                            tri,
                            color = if (i % 2 == 0) Color.White.copy(alpha = fadeOut * 0.95f)
                            else Color(0xFF42F4EC).copy(alpha = fadeOut * 0.88f),
                            style = Stroke(width = 2f)
                        )
                    }
                }
            }

            AppThemeId.ANIMATED_UI -> {
                val expand = t * t
                val fade = (1f - t).coerceIn(0f, 1f)
                val r = 24f + maxR * expand
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(Color(0xFFB366FF), Color(0xFF00F0FF), Color(0xFFFF3D9A), Color(0xFFB366FF)),
                        center = Offset(cx, cy)
                    ),
                    radius = r,
                    center = Offset(cx, cy),
                    alpha = fade * 0.85f,
                    style = Stroke(width = 12f + (1f - t) * 18f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = fade * 0.75f),
                    radius = r * 0.72f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f)
                )
            }

            else -> {
                val fade = (1f - t).coerceIn(0f, 1f)
                drawCircle(
                    color = theme.primary.copy(alpha = fade * 0.22f),
                    radius = 40f + maxR * 0.65f * t,
                    center = Offset(cx, cy),
                    style = Stroke(width = 6f * fade)
                )
            }
        }
    }
}
