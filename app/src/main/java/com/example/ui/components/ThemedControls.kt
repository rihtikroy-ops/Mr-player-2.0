package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.AppThemeId
import com.example.ui.theme.LocalPrismTheme
import java.io.File
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun DrawScope.drawLavaRockCracks(
    glowBoost: Float = 0f,
    phase: Float = 0f,
    strong: Boolean = false
) {
    val w = size.width
    val h = size.height
    val pulse = (sin(phase * 1.9f) * 0.5f + 0.5f)
    val boost = (if (strong) 0.78f else 0.48f) + pulse * 0.22f + glowBoost * 0.34f
    val crimsonHalo = Color(0xFFFF1F00).copy(alpha = (boost * 0.26f).coerceIn(0f, 0.55f))
    val deepOrange = Color(0xFFFF5500).copy(alpha = (boost * 0.58f).coerceIn(0f, 0.90f))
    val moltenAmber = Color(0xFFFFB300).copy(alpha = (boost * 0.92f).coerceIn(0f, 1f))
    val whiteGold = Color(0xFFFFF6A8).copy(alpha = (boost * 0.94f).coerceIn(0f, 1f))

    // Subtle chiseled volcanic basalt rock facet bevels along outer edge (keeps text area clean & dark)
    val topRockBevel = Path().apply {
        moveTo(w * 0.04f, 0f)
        lineTo(w * 0.30f, h * 0.06f)
        lineTo(w * 0.62f, h * 0.02f)
        lineTo(w * 0.92f, 0f)
    }
    drawPath(topRockBevel, Color(0x38FF9D66), style = Stroke(width = 1.6f, cap = StrokeCap.Round))

    fun drawFissure(path: Path, scale: Float = 1f) {
        drawPath(path, crimsonHalo, style = Stroke(width = 11.0f * scale, cap = StrokeCap.Round))
        drawPath(path, deepOrange, style = Stroke(width = 5.6f * scale, cap = StrokeCap.Round))
        drawPath(path, moltenAmber, style = Stroke(width = 2.6f * scale, cap = StrokeCap.Round))
        drawPath(path, whiteGold, style = Stroke(width = 1.1f * scale, cap = StrokeCap.Round))
    }

    val scale = if (strong) 1.08f else 0.85f
    // Left corner volcanic magma fissure
    val c1 = Path().apply {
        moveTo(0f, h * 0.24f)
        lineTo(w * 0.07f, h * 0.33f)
        lineTo(w * 0.045f, h * 0.50f)
        lineTo(w * 0.12f, h * 0.64f)
    }
    drawFissure(c1, scale)

    // Right corner volcanic magma fissure
    val c2 = Path().apply {
        moveTo(w, h * 0.72f)
        lineTo(w * 0.915f, h * 0.58f)
        lineTo(w * 0.95f, h * 0.39f)
        lineTo(w * 0.88f, h * 0.22f)
    }
    drawFissure(c2, scale)

    // Bottom molten seam
    if (w > 110f) {
        val c3 = Path().apply {
            moveTo(w * 0.22f, h)
            lineTo(w * 0.32f, h * 0.84f)
            lineTo(w * 0.43f, h * 0.93f)
            lineTo(w * 0.55f, h * 0.80f)
        }
        drawFissure(c3, scale * 0.88f)
    }
}

/**
 * 4-pass HDR glass neon tube border: wide ambient bloom -> vivid halo -> electric tube -> white plasma core!
 */
internal fun DrawScope.drawNeonTubeBorder(
    cornerRadiusPx: Float,
    primary: Color,
    secondary: Color,
    accent: Color = Color(0xFF40FF1A),
    intensity: Float = 1f,
    phase: Float = 0f
) {
    val cr = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    val sx = cos(phase) * size.width * 0.45f + size.width * 0.5f
    val tubeBrush = Brush.linearGradient(
        listOf(primary, secondary, accent, primary),
        start = Offset(sx, 0f),
        end = Offset(size.width - sx, size.height)
    )
    drawRoundRect(tubeBrush, cornerRadius = cr, alpha = (0.14f * intensity).coerceIn(0f, 0.40f), style = Stroke(width = 11.0f))
    drawRoundRect(tubeBrush, cornerRadius = cr, alpha = (0.34f * intensity).coerceIn(0f, 0.65f), style = Stroke(width = 5.5f))
    drawRoundRect(tubeBrush, cornerRadius = cr, alpha = (0.96f * intensity).coerceIn(0f, 1f), style = Stroke(width = 2.4f))
    drawRoundRect(
        color = Color(0xFFE8FFFF),
        cornerRadius = cr,
        alpha = (0.88f * intensity).coerceIn(0f, 1f),
        style = Stroke(width = 1.0f)
    )
}

/**
 * Living animated rainbow-cyan-magenta gradient border + orbiting specular comet glint!
 */
internal fun DrawScope.drawAnimatedAuroraBorder(
    cornerRadiusPx: Float,
    phase: Float,
    pressed: Boolean = false
) {
    val cr = CornerRadius(cornerRadiusPx, cornerRadiusPx)
    val sx = cos(phase) * size.width * 0.5f + size.width * 0.5f
    val sy = sin(phase) * size.height * 0.5f + size.height * 0.5f
    val aurora = Brush.linearGradient(
        listOf(Color(0xFFC266FF), Color(0xFF00F6FF), Color(0xFFFF389C), Color(0xFF66FFE0), Color(0xFFC266FF)),
        start = Offset(sx, 0f),
        end = Offset(size.width - sx, sy)
    )
    drawRoundRect(aurora, cornerRadius = cr, alpha = 0.22f, style = Stroke(width = 7.5f))
    drawRoundRect(aurora, cornerRadius = cr, alpha = 0.96f, style = Stroke(width = if (pressed) 3.6f else 2.5f))
    // Orbiting bright specular comet glint along top edge
    val cometX = size.width * ((sin(phase * 1.4f) * 0.5f + 0.5f))
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, Color.White.copy(alpha = 0.95f), Color.Transparent),
            startX = cometX - 72f,
            endX = cometX + 72f
        ),
        start = Offset((cometX - 72f).coerceAtLeast(cornerRadiusPx * 0.4f), 1.4f),
        end = Offset((cometX + 72f).coerceAtMost(size.width - cornerRadiusPx * 0.4f), 1.4f),
        strokeWidth = 2.8f,
        cap = StrokeCap.Round
    )
}

/**
 * Ultra-fast, zero-lag optical glass surface card!
 * Zero per-card infinite animations, zero onGloballyPositioned observers, zero heavy shadows
 * inside scrolling lists — pure hardware-composited gradient sheen, crisp specular top rim,
 * caustic lower bounce, and theme-native luminous borders running at locked 60/120fps.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PrismSurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    isSelected: Boolean = false,
    isHeaderOrFooter: Boolean = false,
    isFooter: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val theme = LocalPrismTheme.current
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(theme.cornerRadius)
    val isGlassLike = theme.glassEnabled || theme.liquidEnabled
    val bgBase = when {
        isFooter -> theme.footerBg
        isHeaderOrFooter -> theme.headerBg
        else -> theme.card
    }

    val surfaceFillBrush = remember(theme.id, theme.card, theme.primary, theme.secondary, isFooter, isHeaderOrFooter) {
        when {
            // 100% optically clear transparent liquid glass — ZERO milky white haze!
            theme.liquidEnabled -> Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isFooter) 0.08f else 0.06f),
                    Color.Transparent,
                    Color.Transparent,
                    Color.White.copy(alpha = 0.04f)
                )
            )
            // Carved deep glacial sapphire crystal — crisp clear interior, ZERO white frost rectangle!
            theme.id == AppThemeId.FROSTY_GLASS -> Brush.linearGradient(
                listOf(
                    Color(0x240B385C),
                    Color(0x16072540),
                    Color(0x220D4369)
                )
            )
            // Clear warm twilight obsidian glass — zero milky white wash behind text
            theme.id == AppThemeId.SUNSET_TROPICAL -> Brush.linearGradient(
                listOf(
                    Color(0x2E240D28),
                    Color(0x2217081C),
                    Color(0x2C102938)
                )
            )
            // Real 3D dark volcanic basalt slab
            theme.lavaEnabled -> Brush.linearGradient(
                listOf(Color(0xEC1E0C08), Color(0xF2120604), Color(0xEC240D07))
            )
            // Pitch-black obsidian card for maximum HDR neon light contrast
            theme.id == AppThemeId.NEON_GLOW -> Brush.linearGradient(
                listOf(Color(0xDC03050C), Color(0xE002040A), Color(0xDA08020E))
            )
            theme.id == AppThemeId.THUNDERSTORM -> Brush.linearGradient(
                listOf(Color(0x9A0D203B), Color(0x7A071426), Color(0x920E2845))
            )
            theme.id == AppThemeId.FERROFLUID -> Brush.linearGradient(
                listOf(Color(0xD80E131C), Color(0xE405070B), Color(0xD6121A26))
            )
            theme.id == AppThemeId.MERCURY_METAL -> Brush.linearGradient(
                listOf(Color(0x7838465A), Color(0x4E1B222E), Color(0x6E324054))
            )
            theme.id == AppThemeId.PHOENIX_EMBER -> Brush.linearGradient(
                listOf(Color(0xDC220904), Color(0xE8120402), Color(0xDC290B05))
            )
            theme.id == AppThemeId.LIVING_MOSS -> Brush.linearGradient(
                listOf(Color(0x40124028), Color(0x2E092618), Color(0x3C144D31))
            )
            else -> Brush.verticalGradient(listOf(bgBase, bgBase.copy(alpha = 0.88f)))
        }
    }

    val borderBrush = remember(theme.id, theme.primary, theme.secondary, theme.accent, theme.borderColor) {
        when {
            theme.liquidEnabled -> Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.98f),
                    Color.White.copy(alpha = 0.36f),
                    Color(0xC29F7EFF),
                    Color(0xE03FF5EC)
                )
            )
            theme.id == AppThemeId.FROSTY_GLASS -> Brush.verticalGradient(
                listOf(Color(0xE6E0FAFF), Color(0x887CEEFF), Color(0x552E84B8))
            )
            theme.id == AppThemeId.NEON_GLOW -> Brush.linearGradient(
                listOf(Color(0xFFE0FFFF), theme.primary, theme.secondary, theme.accent)
            )
            theme.lavaEnabled -> Brush.verticalGradient(
                listOf(Color(0x99FF9E44), Color(0xB8FF5500), Color(0xCCFF1E00))
            )
            theme.animatedEnabled -> Brush.linearGradient(
                listOf(theme.primary, theme.secondary, theme.accent)
            )
            else -> Brush.linearGradient(listOf(theme.borderColor, theme.borderColor.copy(alpha = 0.35f)))
        }
    }

    val customImgPath = when {
        theme.id != AppThemeId.CUSTOM_STUDIO -> null
        isFooter -> theme.customFooterImagePath
        isHeaderOrFooter -> theme.customHeaderImagePath
        else -> theme.customButtonImagePath
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val squishX by animateFloatAsState(
        targetValue = when {
            !isPressed -> 1f
            theme.liquidEnabled -> 1.035f
            theme.lavaEnabled -> 0.968f
            theme.id == AppThemeId.ANIMATED_UI -> 1.032f
            theme.id == AppThemeId.NEON_GLOW -> 1.015f
            else -> 0.984f
        },
        animationSpec = spring(
            dampingRatio = if (theme.liquidEnabled || theme.id == AppThemeId.ANIMATED_UI) 0.36f else 0.58f,
            stiffness = 380f
        ),
        label = "card_sx"
    )
    val squishY by animateFloatAsState(
        targetValue = when {
            !isPressed -> 1f
            theme.liquidEnabled -> 0.945f
            theme.lavaEnabled -> 0.962f
            theme.id == AppThemeId.ANIMATED_UI -> 0.960f
            theme.id == AppThemeId.NEON_GLOW -> 0.982f
            else -> 0.984f
        },
        animationSpec = spring(
            dampingRatio = if (theme.liquidEnabled || theme.id == AppThemeId.ANIMATED_UI) 0.36f else 0.58f,
            stiffness = 380f
        ),
        label = "card_sy"
    )
    val baseClick = when {
        onLongClick != null -> Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = { onClick?.invoke() },
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
            }
        )
        onClick != null -> Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
        else -> Modifier
    }

    val animPhaseState = LocalPrismAnimPhase.current
    val tiltHolder = LocalDeviceTilt.current
    val parallaxAmt = LocalParallaxIntensity.current

    // Crisp floating shadow + subtle optical chromatic rim bounce outside glass (NO matte fog!)
    val glassDepthMod = if (theme.liquidEnabled) {
        Modifier
            .graphicsLayer {
                scaleX = squishX
                scaleY = squishY
                if (parallaxAmt > 0.01f && !isHeaderOrFooter) {
                    val t = tiltHolder.tilt.value
                    rotationY = (t.x * -5.5f * parallaxAmt).coerceIn(-6f, 6f)
                    rotationX = (t.y * 4.5f * parallaxAmt).coerceIn(-5f, 5f)
                    translationX = t.x * -10f * parallaxAmt
                    cameraDistance = 12f * density
                }
            }
            .drawBehind {
                val r = theme.cornerRadius.toPx()
                val cr = CornerRadius(r, r)
                drawRoundRect(
                    color = Color(0x14182233),
                    topLeft = Offset(2.dp.toPx(), 9.dp.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = cr
                )
                drawRoundRect(
                    color = Color(0x1C1E2B40),
                    topLeft = Offset(1.dp.toPx(), 4.dp.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = cr
                )
                // Edge-only cyan & violet caustic light leaks beneath clear water glass
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x343CF4EC), Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.98f),
                        radius = (size.height * 0.85f).coerceAtLeast(32.dp.toPx())
                    ),
                    radius = (size.height * 0.85f).coerceAtLeast(32.dp.toPx()),
                    center = Offset(size.width * 0.90f, size.height * 0.98f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x289D78FF), Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.98f),
                        radius = (size.height * 0.72f).coerceAtLeast(28.dp.toPx())
                    ),
                    radius = (size.height * 0.72f).coerceAtLeast(28.dp.toPx()),
                    center = Offset(size.width * 0.14f, size.height * 0.98f)
                )
            }
    } else {
        Modifier.graphicsLayer {
            scaleX = squishX
            scaleY = squishY
            if (parallaxAmt > 0.01f && !isHeaderOrFooter) {
                val t = tiltHolder.tilt.value
                rotationY = (t.x * -5.5f * parallaxAmt).coerceIn(-6f, 6f)
                rotationX = (t.y * 4.5f * parallaxAmt).coerceIn(-5f, 5f)
                translationX = t.x * -10f * parallaxAmt
                cameraDistance = 12f * density
            }
        }
    }

    val touchHolder = LocalLiquidTouch.current

    Box(
        modifier = modifier
            .then(glassDepthMod)
            .clip(shape)
            .background(surfaceFillBrush)
            .drawWithContent {
                val p = animPhaseState.value
                if (theme.liquidEnabled) {
                    // Subtle live wet glint ONLY on press (ZERO milky white oval sitting behind text!)
                    if (isPressed || touchHolder.isPressed.value) {
                        val boost = if (isPressed) 0.16f else 0.05f
                        drawRect(
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = boost),
                                    Color.Transparent,
                                    Color(0xFF42F4EC).copy(alpha = boost * 0.50f)
                                )
                            )
                        )
                    }
                } else if (theme.id == AppThemeId.ANIMATED_UI) {
                    // Sweeping live aurora light ribbon across every animated card & file item
                    val sweep = (sin(p * 1.1f) * 0.5f + 0.5f)
                    val sx = size.width * (-0.4f + sweep * 1.8f)
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color.Transparent, Color(0x2800F6FF), Color(0x28FF389C), Color.Transparent),
                            start = Offset(sx - size.width * 0.32f, 0f),
                            end = Offset(sx + size.width * 0.32f, size.height)
                        )
                    )
                }
                drawContent()
                when {
                    theme.lavaEnabled -> {
                        drawLavaRockCracks(
                            glowBoost = if (isPressed) 1.0f else 0f,
                            phase = p,
                            strong = isFooter || isPressed
                        )
                    }
                    theme.id == AppThemeId.NEON_GLOW -> {
                        drawNeonTubeBorder(
                            cornerRadiusPx = theme.cornerRadius.toPx(),
                            primary = theme.primary,
                            secondary = theme.secondary,
                            accent = theme.accent,
                            intensity = if (isPressed) 1.25f else 1.0f,
                            phase = p
                        )
                    }
                    theme.id == AppThemeId.ANIMATED_UI -> {
                        drawAnimatedAuroraBorder(
                            cornerRadiusPx = theme.cornerRadius.toPx(),
                            phase = p,
                            pressed = isPressed
                        )
                    }
                }
                if (isSelected) {
                    drawRect(color = theme.primary.copy(alpha = 0.20f))
                    val r = theme.cornerRadius.toPx()
                    drawRoundRect(
                        color = theme.primary,
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = 3.2.dp.toPx())
                    )
                }
                if (isPressed && !theme.liquidEnabled && !theme.lavaEnabled && theme.id != AppThemeId.ANIMATED_UI && theme.id != AppThemeId.NEON_GLOW) {
                    drawRect(color = theme.primary.copy(alpha = 0.14f))
                }
                if (isGlassLike && theme.id != AppThemeId.ANIMATED_UI) {
                    val w = size.width
                    val h = size.height
                    val r = theme.cornerRadius.toPx()
                    if (theme.liquidEnabled) {
                        // Crisp thin Fresnel inner thickness ring (pure optical water edge, zero blur!)
                        val inset = 1.9.dp.toPx()
                        val innerR = (r - inset).coerceAtLeast(2f)
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.72f),
                                    Color.Transparent,
                                    Color(0x4AA68EFF),
                                    Color(0x783FF5EC)
                                )
                            ),
                            topLeft = Offset(inset, inset),
                            size = Size(w - inset * 2f, h - inset * 2f),
                            cornerRadius = CornerRadius(innerR, innerR),
                            style = Stroke(width = 1.0.dp.toPx())
                        )
                        // Moving razor-sharp wet specular top meniscus glint
                        val glintShift = (sin(p) * 0.5f + 0.5f) * (w * 0.25f)
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 1f),
                                    Color.White.copy(alpha = 0.94f),
                                    Color.Transparent
                                ),
                                startX = (r * 0.35f + glintShift).coerceAtMost(w * 0.65f),
                                endX = (w - r * 0.35f).coerceAtLeast(w * 0.5f)
                            ),
                            start = Offset(r * 0.42f, 1.3f),
                            end = Offset(w - r * 0.42f, 1.3f),
                            strokeWidth = 2.4f
                        )
                        // Lower chromatic lens bounce (violet -> crystal white -> electric cyan)
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xB8B87EFF),
                                    Color(0xCCFFFFFF),
                                    Color(0xDE3FF5EC),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(r * 0.48f, h - 1.3f),
                            end = Offset(w - r * 0.38f, h - 1.3f),
                            strokeWidth = 2.2f
                        )
                    } else if (theme.id == AppThemeId.FROSTY_GLASS) {
                        // Razor-sharp carved ice corner diamond facets (ZERO milky frost wash behind text!)
                        drawLine(
                            color = Color(0xCCEAFCFF),
                            start = Offset(r * 0.55f, 1.4f),
                            end = Offset(w * 0.62f, 1.4f),
                            strokeWidth = 2.0f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0x7A7CEEFF),
                            start = Offset(w - r * 1.15f, h - 1.6f),
                            end = Offset(w - r * 0.40f, h - 1.6f),
                            strokeWidth = 1.8f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0x45D9F8FF),
                            start = Offset(w * 0.88f, r * 0.55f),
                            end = Offset(w * 0.985f, r * 0.25f),
                            strokeWidth = 1.4f,
                            cap = StrokeCap.Round
                        )
                    } else {
                        // Clean rim-only specular highlight for Sunset/Custom glass (NO hazy white top band!)
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.72f),
                                    theme.primary.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(r * 0.55f, 1.4f),
                            end = Offset(w - r * 0.55f, 1.4f),
                            strokeWidth = 1.8f
                        )
                    }
                }
            }
            .then(
                if (theme.id == AppThemeId.NEON_GLOW || theme.id == AppThemeId.ANIMATED_UI) Modifier
                else Modifier.border(
                    border = BorderStroke(
                        width = when {
                            theme.liquidEnabled -> 1.3.dp
                            theme.lavaEnabled -> 1.2.dp
                            else -> 1.dp
                        },
                        brush = borderBrush
                    ),
                    shape = shape
                )
            )
            .then(baseClick)
    ) {
        if (!customImgPath.isNullOrBlank()) {
            AsyncImage(
                model = File(customImgPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(Modifier.matchParentSize().background(Color(0x55000000)))
        }
        content()
    }
}

/**
 * Optical elevated text with crisp shadow depth above glass surfaces.
 */
@Composable
fun PrismText(
    text: String,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: Color? = null,
    maxLines: Int = 1,
    isHeroTitle: Boolean = false,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val resolvedColor = color ?: theme.textPrimary

    // Crisp borderless text: ZERO fuzzy white halo on light surfaces, ZERO boxy glow around small labels!
    val textShadow = when {
        !isHeroTitle -> null
        theme.id == AppThemeId.NEON_GLOW -> Shadow(
            color = theme.glowColor.copy(alpha = 0.58f),
            offset = Offset.Zero,
            blurRadius = 10f
        )
        theme.lavaEnabled -> Shadow(
            color = Color(0x991A0400),
            offset = Offset(0f, 2f),
            blurRadius = 5f
        )
        theme.id == AppThemeId.FROSTY_GLASS -> Shadow(
            color = Color(0x8800162B),
            offset = Offset(0f, 2f),
            blurRadius = 6f
        )
        theme.ambientReactive -> Shadow(
            color = theme.primary.copy(alpha = 0.42f),
            offset = Offset.Zero,
            blurRadius = 8f
        )
        else -> null
    }

    val jumpOffsetMod = if (theme.ambientReactive) {
        val jumpOffsetY by animateFloatAsState(
            targetValue = -theme.ambientPulse * (if (isHeroTitle) 10f else 4f),
            animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
            label = "jump"
        )
        Modifier.offset { IntOffset(0, jumpOffsetY.roundToInt()) }
    } else Modifier

    Text(
        text = text,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = style.copy(color = resolvedColor, shadow = textShadow),
        modifier = modifier.then(jumpOffsetMod)
    )
}

/**
 * 3D Optical Glass Droplet Folder Icon — zero heavy shadow lag!
 */
@Composable
fun PrismFolderIcon(
    isHidden: Boolean,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val animPhaseState = LocalPrismAnimPhase.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .then(
                if (theme.liquidEnabled) {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = shape,
                        ambientColor = Color(0x40745EFF),
                        spotColor = Color(0x405D48E8)
                    )
                } else Modifier
            )
            .graphicsLayer {
                if (theme.id == AppThemeId.ANIMATED_UI) {
                    val b = 1f + sin(animPhaseState.value * 2f) * 0.045f
                    scaleX = b
                    scaleY = b
                }
            }
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    when {
                        theme.lavaEnabled -> listOf(
                            Color(0xFF230E09),
                            Color(0xFF140705),
                            Color(0xFF331108)
                        )
                        theme.id == AppThemeId.NEON_GLOW -> listOf(
                            Color(0xE0040610),
                            Color(0xEA02030A),
                            Color(0xE00F0319)
                        )
                        theme.liquidEnabled -> listOf(
                            Color.White.copy(alpha = 0.14f),
                            (if (isHidden) Color(0x1FD87CFF) else Color(0x1A6B4EFF)),
                            Color(0x163AF2E8)
                        )
                        else -> listOf(
                            Color.White.copy(alpha = if (theme.glassEnabled) 0.18f else 0.10f),
                            theme.folderColor.copy(alpha = if (theme.glowEnabled) 0.30f else 0.22f),
                            theme.primary.copy(alpha = 0.16f)
                        )
                    }
                )
            )
            .then(
                if (theme.id == AppThemeId.NEON_GLOW || theme.id == AppThemeId.ANIMATED_UI) Modifier
                else Modifier.border(
                    width = if (theme.liquidEnabled || theme.lavaEnabled) 1.3.dp else 1.dp,
                    brush = Brush.verticalGradient(
                        when {
                            theme.lavaEnabled -> listOf(Color(0xFFFFD54F), Color(0xFFFF5500), Color(0xFF5A1606))
                            else -> listOf(
                                Color.White.copy(alpha = if (theme.glassEnabled) 0.96f else 0.52f),
                                (if (isHidden) theme.accent else theme.folderColor).copy(
                                    alpha = if (theme.liquidEnabled) 0.68f else 0.85f
                                )
                            )
                        }
                    ),
                    shape = shape
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (theme.id == AppThemeId.CUSTOM_STUDIO && !theme.customFolderImagePath.isNullOrBlank()) {
            AsyncImage(
                model = File(theme.customFolderImagePath),
                contentDescription = "Folder icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = animPhaseState.value
                when {
                    theme.lavaEnabled -> {
                        drawLavaRockCracks(glowBoost = 0.35f, phase = p, strong = true)
                    }
                    theme.id == AppThemeId.NEON_GLOW -> {
                        drawNeonTubeBorder(
                            cornerRadiusPx = 16.dp.toPx(),
                            primary = if (isHidden) theme.accent else theme.primary,
                            secondary = theme.secondary,
                            accent = theme.accent,
                            intensity = 0.92f,
                            phase = p
                        )
                    }
                    theme.id == AppThemeId.ANIMATED_UI -> {
                        drawAnimatedAuroraBorder(
                            cornerRadiusPx = 16.dp.toPx(),
                            phase = p,
                            pressed = false
                        )
                    }
                    theme.liquidEnabled -> {
                        // Razor-thin top specular rim highlight only — crystal clear interior!
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.95f), Color.Transparent)
                            ),
                            start = Offset(this.size.width * 0.2f, 1.5f),
                            end = Offset(this.size.width * 0.8f, 1.5f),
                            strokeWidth = 2.0f
                        )
                    }
                    else -> {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.78f), Color.Transparent)
                            ),
                            start = Offset(this.size.width * 0.22f, 1.5f),
                            end = Offset(this.size.width * 0.78f, 1.5f),
                            strokeWidth = 1.8f
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = null,
                tint = if (theme.liquidEnabled) theme.primary.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.34f),
                modifier = Modifier
                    .size(size * 0.56f)
                    .offset(x = 0.dp, y = 2.dp)
            )
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = if (isHidden) "Hidden folder" else "Folder",
                tint = when {
                    theme.lavaEnabled -> if (isHidden) Color(0xFFFFEA66) else Color(0xFFFF881A)
                    isHidden -> theme.accent
                    else -> theme.folderColor
                },
                modifier = Modifier.size(size * 0.56f)
            )
        }
        if (isHidden) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(theme.background)
                    .border(1.dp, theme.accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Dot hidden",
                    tint = theme.accent,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

/**
 * MX-inspired custom HDR progress bar:
 * - Crisp glowing small DOT thumb showing current position
 * - REMAINING video time on the LEFT (-04:12)
 * - ACTUAL total video length on the RIGHT (12:45)
 */
@Composable
fun PrismMediaProgressBar(
    positionMs: Long,
    durationMs: Long,
    bufferedMs: Long = 0L,
    onSeek: (Long) -> Unit,
    onSeekPreview: ((Long) -> Unit)? = null,
    onSeekEnd: (() -> Unit)? = null,
    showTimes: Boolean = true,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var pendingFraction by remember { mutableStateOf<Float?>(null) }

    val currentDurationMs by rememberUpdatedState(durationMs)
    val currentOnSeek by rememberUpdatedState(onSeek)
    val currentOnSeekPreview by rememberUpdatedState(onSeekPreview)
    val currentOnSeekEnd by rememberUpdatedState(onSeekEnd)

    val safeDuration = durationMs.coerceAtLeast(1L)
    val liveFraction = (positionMs.toFloat() / safeDuration).coerceIn(0f, 1f)

    // Clear optimistic released position once ExoPlayer catches up or after short timeout
    LaunchedEffect(positionMs, pendingFraction) {
        val pending = pendingFraction ?: return@LaunchedEffect
        val diffMs = kotlin.math.abs((liveFraction - pending) * safeDuration)
        if (diffMs <= 1_500f) {
            pendingFraction = null
        }
    }
    LaunchedEffect(pendingFraction) {
        if (pendingFraction != null) {
            kotlinx.coroutines.delay(1_400L)
            pendingFraction = null
        }
    }

    val activeFraction = when {
        isDragging -> dragFraction
        pendingFraction != null -> pendingFraction ?: liveFraction
        else -> liveFraction
    }.coerceIn(0f, 1f)
    val bufferedFraction = (bufferedMs.toFloat() / safeDuration).coerceIn(0f, 1f)

    val displayedPosMs = (activeFraction * safeDuration).toLong()
    val remainingMs = (durationMs - displayedPosMs).coerceAtLeast(0L)

    val dotScale by animateFloatAsState(
        targetValue = if (isDragging) 1.55f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "dot_scale"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showTimes) {
                Text(
                    text = "-${formatDuration(remainingMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.primary,
                    modifier = Modifier.width(62.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val dur = currentDurationMs
                            if (dur > 0L) {
                                val f = (offset.x / trackWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                pendingFraction = f
                                currentOnSeek((f * dur).toLong())
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                val dur = currentDurationMs
                                if (dur > 0L) {
                                    isDragging = true
                                    dragFraction = (offset.x / trackWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                    currentOnSeekPreview?.invoke((dragFraction * dur).toLong())
                                }
                            },
                            onHorizontalDrag = { change, _ ->
                                val dur = currentDurationMs
                                if (dur > 0L) {
                                    change.consume()
                                    dragFraction = (change.position.x / trackWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                    currentOnSeekPreview?.invoke((dragFraction * dur).toLong())
                                }
                            },
                            onDragEnd = {
                                if (isDragging) {
                                    val dur = currentDurationMs
                                    val targetF = dragFraction.coerceIn(0f, 1f)
                                    if (dur > 0L) {
                                        pendingFraction = targetF
                                        currentOnSeek((targetF * dur).toLong())
                                    }
                                    isDragging = false
                                    currentOnSeekEnd?.invoke()
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                                currentOnSeekEnd?.invoke()
                            }
                        )
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                val trackHeight = if (theme.liquidEnabled) 8.dp else 4.5.dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight)
                        .clip(CircleShape)
                        .background(if (theme.liquidEnabled) Color.White.copy(alpha = 0.68f) else theme.sliderTrack)
                        .then(
                            if (theme.liquidEnabled) {
                                Modifier.border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                            } else Modifier
                        )
                )
                if (bufferedFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(bufferedFraction)
                            .height(trackHeight)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (theme.liquidEnabled) 0.55f else 0.34f))
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(activeFraction)
                        .height(if (theme.liquidEnabled) 8.dp else 5.dp)
                        .clip(CircleShape)
                        .background(
                            if (theme.liquidEnabled) {
                                Brush.horizontalGradient(listOf(Color(0xFF917BFF), Color(0xFF6B52F5), Color(0xFF42DCD4)))
                            } else {
                                Brush.horizontalGradient(listOf(theme.sliderActive, theme.secondary, theme.accent))
                            }
                        )
                )
                val thumbSize = if (theme.liquidEnabled) 15.dp else 14.dp
                Box(
                    modifier = Modifier
                        .offset {
                            val thumbPx = thumbSize.toPx()
                            val maxOffset = (trackWidthPx - thumbPx).coerceAtLeast(0f)
                            IntOffset(
                                x = ((activeFraction * trackWidthPx) - (thumbPx / 2f)).coerceIn(0f, maxOffset).roundToInt(),
                                y = 0
                            )
                        }
                        .scale(dotScale)
                        .size(thumbSize)
                        .then(
                            if (theme.liquidEnabled) {
                                Modifier.shadow(4.dp, CircleShape, ambientColor = Color(0x88745EFF), spotColor = Color(0x88745EFF))
                            } else Modifier
                        )
                        .clip(CircleShape)
                        .background(theme.sliderThumb)
                        .border(2.dp, theme.sliderActive, CircleShape)
                )
            }

            if (showTimes) {
                Text(
                    text = formatDuration(durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.textSecondary,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

/**
 * Snappy, zero-lag glossy pill button.
 */
@Composable
fun PrismActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    filled: Boolean = true,
    secondaryGlow: Boolean = false,
    modifier: Modifier = Modifier
) {
    val theme = LocalPrismTheme.current
    val animPhaseState = LocalPrismAnimPhase.current
    val shape = if (theme.liquidEnabled) CircleShape else RoundedCornerShape(theme.cornerRadius)
    val isJelly = theme.liquidEnabled && (filled || secondaryGlow)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val squishX by animateFloatAsState(
        targetValue = when {
            !isPressed -> 1f
            theme.liquidEnabled -> 1.045f
            theme.lavaEnabled -> 0.96f
            theme.id == AppThemeId.ANIMATED_UI -> 1.05f
            else -> 0.97f
        },
        animationSpec = spring(dampingRatio = 0.40f, stiffness = 380f),
        label = "btn_sx"
    )
    val squishY by animateFloatAsState(
        targetValue = when {
            !isPressed -> 1f
            theme.liquidEnabled -> 0.935f
            theme.lavaEnabled -> 0.94f
            theme.id == AppThemeId.ANIMATED_UI -> 0.94f
            else -> 0.965f
        },
        animationSpec = spring(dampingRatio = 0.40f, stiffness = 380f),
        label = "btn_sy"
    )

    val bgBrush = when {
        filled && theme.liquidEnabled -> Brush.verticalGradient(
            listOf(Color(0xD4A88AFF), Color(0xCC6F4FF8), Color(0xD9593CEE))
        )
        secondaryGlow && theme.liquidEnabled -> Brush.verticalGradient(
            listOf(Color(0xD46EFBF3), Color(0xCC24D4D2), Color(0xD919B5BF))
        )
        filled && theme.lavaEnabled -> Brush.linearGradient(
            listOf(Color(0xFFFF981A), Color(0xFFFF4500), Color(0xFFB81A00))
        )
        !filled && theme.lavaEnabled -> Brush.linearGradient(
            listOf(Color(0xF0220D08), Color(0xF4120604), Color(0xF02A0F08))
        )
        filled && theme.id == AppThemeId.NEON_GLOW -> Brush.linearGradient(
            listOf(Color(0xFF042628), Color(0xFF0B0A1F), Color(0xFF28052E))
        )
        !filled && theme.id == AppThemeId.NEON_GLOW -> Brush.linearGradient(
            listOf(Color(0xE603060E), Color(0xE606020D))
        )
        filled -> Brush.linearGradient(listOf(theme.primary, theme.secondary.copy(alpha = 0.88f)))
        theme.liquidEnabled -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.White.copy(alpha = 0.06f))
        )
        theme.glassEnabled -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.10f), theme.card, Color.White.copy(alpha = 0.05f))
        )
        else -> Brush.linearGradient(listOf(theme.surface.copy(alpha = 0.72f), theme.surface.copy(alpha = 0.55f)))
    }

    val borderBrush = when {
        theme.liquidEnabled && filled -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.98f), Color(0xB3C8B5FF), Color(0xE06BF6F0))
        )
        theme.liquidEnabled && secondaryGlow -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.98f), Color(0xAAE2FFFD), Color(0xE02CE0E6))
        )
        theme.liquidEnabled -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 1f), Color.White.copy(alpha = 0.34f), Color(0xB8A68EFF), Color(0xD94DF8EE))
        )
        theme.lavaEnabled -> Brush.linearGradient(
            listOf(Color(0xFFFFEE66), Color(0xFFFF5500), Color(0xFFFF1A00))
        )
        theme.glassEnabled -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.90f), theme.borderColor.copy(alpha = 0.55f))
        )
        else -> Brush.linearGradient(listOf(theme.borderColor, theme.borderColor.copy(alpha = 0.4f)))
    }

    val depthMod = if (theme.liquidEnabled) {
        val auraColor = when {
            filled -> Color(0x667252F8)
            secondaryGlow -> Color(0x661ED0D4)
            else -> Color(0x20182233)
        }
        Modifier
            .graphicsLayer {
                scaleX = squishX
                scaleY = squishY
            }
            .drawBehind {
                val cr = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = auraColor,
                    topLeft = Offset(1.dp.toPx(), if (isJelly) 6.dp.toPx() else 5.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height),
                    cornerRadius = cr
                )
                drawRoundRect(
                    color = auraColor.copy(alpha = if (isJelly) 0.28f else 0.14f),
                    topLeft = Offset(2.dp.toPx(), 10.dp.toPx()),
                    size = Size(size.width - 4.dp.toPx(), size.height),
                    cornerRadius = cr
                )
            }
    } else {
        Modifier.graphicsLayer {
            val breath = if (theme.id == AppThemeId.ANIMATED_UI && filled) {
                1f + sin(animPhaseState.value * 2.4f) * 0.025f
            } else 1f
            scaleX = squishX * breath
            scaleY = squishY * breath
        }
    }

    val contentTint = when {
        filled && theme.lavaEnabled -> Color(0xFF1A0600)
        filled && theme.id == AppThemeId.NEON_GLOW -> Color(0xFFF2FFFF)
        filled -> MaterialTheme.colorScheme.onPrimary
        secondaryGlow && theme.liquidEnabled -> Color.White
        else -> theme.textPrimary
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = Color.Transparent,
        border = if (theme.id == AppThemeId.NEON_GLOW || theme.id == AppThemeId.ANIMATED_UI) null
            else BorderStroke(if (theme.liquidEnabled || theme.lavaEnabled) 1.3.dp else 1.dp, borderBrush),
        modifier = modifier
            .then(depthMod)
            .height(48.dp)
            .clip(shape)
            .background(bgBrush)
            .drawWithContent {
                val p = animPhaseState.value
                if (theme.liquidEnabled) {
                    // Clean razor-sharp top rim meniscus glint ONLY (no milky oval behind label!)
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = if (isJelly) 0.92f else 0.98f), Color.Transparent)
                        ),
                        start = Offset(size.height * 0.40f, 1.8f),
                        end = Offset(size.width - size.height * 0.40f, 1.8f),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0xAA46FFF5), Color(0x99A68EFF), Color.Transparent)
                        ),
                        start = Offset(size.height * 0.45f, size.height - 2.0f),
                        end = Offset(size.width - size.height * 0.45f, size.height - 2.0f),
                        strokeWidth = 2.0f,
                        cap = StrokeCap.Round
                    )
                } else if (theme.id == AppThemeId.ANIMATED_UI) {
                    val sx = size.width * (sin(p * 1.6f) * 0.5f + 0.5f)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0x4000F6FF), Color(0x40FF389C), Color.Transparent),
                            startX = sx - 90f,
                            endX = sx + 90f
                        )
                    )
                }
                drawContent()
                when {
                    theme.lavaEnabled -> {
                        drawLavaRockCracks(
                            glowBoost = if (isPressed) 1f else 0.28f,
                            phase = p,
                            strong = !filled || isPressed
                        )
                    }
                    theme.id == AppThemeId.NEON_GLOW -> {
                        drawNeonTubeBorder(
                            cornerRadiusPx = theme.cornerRadius.toPx(),
                            primary = if (filled) Color(0xFF00FFF5) else theme.primary,
                            secondary = if (filled) Color(0xFFFF00EE) else theme.secondary,
                            accent = theme.accent,
                            intensity = if (isPressed) 1.35f else 1.0f,
                            phase = p
                        )
                    }
                    theme.id == AppThemeId.ANIMATED_UI -> {
                        drawAnimatedAuroraBorder(
                            cornerRadiusPx = theme.cornerRadius.toPx(),
                            phase = p,
                            pressed = isPressed
                        )
                    }
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
