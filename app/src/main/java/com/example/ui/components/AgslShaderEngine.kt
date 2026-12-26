package com.example.ui.components

import android.app.Activity
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * V15 CompositionLocal toggled live by PremiumFeatureId.ANIMATED_ICON_MORPHING.
 */
val LocalMorphIconsEnabled = staticCompositionLocalOf { false }

/**
 * V1: True AGSL SDF Liquid Glass Refraction + V2: Physical Chromatic Dispersion
 * V7: Per-Pixel Lava Magma Heat Distortion Shader (Android 13 / API 33+).
 * Zero crash risk on older Android versions via graceful runtime API checks.
 */
object AgslShaderEngine {

    // V1 + V2: Signed Distance Field rounded-lens refraction + RGB rainbow chromatic dispersion
    private const val LIQUID_REFRACTION_AGSL = """
        uniform shader contents;
        uniform float2 resolution;
        uniform float time;
        uniform float intensity;
        uniform float dispersion;

        float sdRoundedBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + float2(r);
            return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
        }

        half4 main(float2 fragCoord) {
            float2 safeRes = max(resolution, float2(1.0));
            float2 uv = fragCoord / safeRes;
            float2 center = safeRes * 0.5;
            float2 p = fragCoord - center;

            // Gentle traveling liquid lens wave across screen
            float wave = sin(uv.y * 10.0 + time * 1.4) * cos(uv.x * 8.0 - time * 1.1);
            float d = sdRoundedBox(p, safeRes * 0.48, min(safeRes.x, safeRes.y) * 0.08);
            float rimMask = smoothstep(-95.0, 6.0, d);

            float2 dir = length(p) > 0.001 ? normalize(p) : float2(0.0);
            float2 refractOffset = dir * (rimMask * 6.5 * intensity) + float2(wave * 1.8 * intensity, -wave * 1.4 * intensity);

            // V2: Chromatic Dispersion splits R / G / B along optical lens rim
            float disp = (1.6 + rimMask * 4.2) * dispersion;
            half4 colR = contents.eval(clamp(fragCoord + refractOffset + dir * disp, float2(0.0), safeRes - 1.0));
            half4 colG = contents.eval(clamp(fragCoord + refractOffset, float2(0.0), safeRes - 1.0));
            half4 colB = contents.eval(clamp(fragCoord + refractOffset - dir * disp, float2(0.0), safeRes - 1.0));

            return half4(colR.r, colG.g, colB.b, colG.a);
        }
    """

    // V7: Per-pixel thermal shimmer displacement for Lava Hot volcanic magma heat waves
    private const val LAVA_HEAT_DISTORTION_AGSL = """
        uniform shader contents;
        uniform float2 resolution;
        uniform float time;
        uniform float strength;

        half4 main(float2 fragCoord) {
            float2 safeRes = max(resolution, float2(1.0));
            float2 uv = fragCoord / safeRes;

            // Heat rises strongest near bottom lava seams and weakens at top
            float heatZone = smoothstep(0.05, 0.95, uv.y);
            float waveX = sin(uv.y * 34.0 - time * 4.6) * cos(uv.x * 16.0 + time * 1.8);
            float waveY = cos(uv.x * 24.0 - time * 3.1) * sin(uv.y * 19.0 - time * 3.8);

            float2 displaced = fragCoord + float2(waveX * 3.8, waveY * 1.6) * heatZone * strength;
            displaced = clamp(displaced, float2(0.0), safeRes - 1.0);
            half4 base = contents.eval(displaced);

            // Ultra-subtle ember thermal sheen along heat crests
            float shimmer = max(0.0, waveX) * heatZone * 0.045 * strength;
            return half4(
                min(1.0, base.r + shimmer * 1.35),
                min(1.0, base.g + shimmer * 0.42),
                base.b,
                base.a
            );
        }
    """

    fun createLiquidShaderOrNull(): Any? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        return runCatching { RuntimeShader(LIQUID_REFRACTION_AGSL) }.getOrNull()
    }

    fun createLavaShaderOrNull(): Any? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        return runCatching { RuntimeShader(LAVA_HEAT_DISTORTION_AGSL) }.getOrNull()
    }

    /**
     * Builds a Compose RenderEffect applying live AGSL refraction/dispersion on API 33+.
     */
    fun updateLiquidRenderEffect(
        shaderObj: Any?,
        widthPx: Float,
        heightPx: Float,
        timeSec: Float,
        intensity: Float = 0.85f,
        dispersion: Float = 0.85f
    ): androidx.compose.ui.graphics.RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || shaderObj == null) return null
        if (!widthPx.isFinite() || !heightPx.isFinite() || widthPx < 4f || heightPx < 4f) return null
        val safeTime = if (timeSec.isFinite()) timeSec else 0f
        val safeInt = if (intensity.isFinite()) intensity.coerceIn(0f, 1.5f) else 0.7f
        val safeDisp = if (dispersion.isFinite()) dispersion.coerceIn(0f, 1.5f) else 0.7f
        return runCatching {
            val shader = shaderObj as RuntimeShader
            shader.setFloatUniform("resolution", widthPx, heightPx)
            shader.setFloatUniform("time", safeTime)
            shader.setFloatUniform("intensity", safeInt)
            shader.setFloatUniform("dispersion", safeDisp)
            RenderEffect.createRuntimeShaderEffect(shader, "contents").asComposeRenderEffect()
        }.getOrNull()
    }

    fun updateLavaRenderEffect(
        shaderObj: Any?,
        widthPx: Float,
        heightPx: Float,
        timeSec: Float,
        strength: Float = 0.90f
    ): androidx.compose.ui.graphics.RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || shaderObj == null) return null
        if (!widthPx.isFinite() || !heightPx.isFinite() || widthPx < 4f || heightPx < 4f) return null
        val safeTime = if (timeSec.isFinite()) timeSec else 0f
        val safeStr = if (strength.isFinite()) strength.coerceIn(0f, 1.5f) else 0.75f
        return runCatching {
            val shader = shaderObj as RuntimeShader
            shader.setFloatUniform("resolution", widthPx, heightPx)
            shader.setFloatUniform("time", safeTime)
            shader.setFloatUniform("strength", safeStr)
            RenderEffect.createRuntimeShaderEffect(shader, "contents").asComposeRenderEffect()
        }.getOrNull()
    }

    /**
     * V5: Requests the highest native refresh rate (90Hz / 120Hz / 144Hz) supported by the display.
     */
    fun lockHighestRefreshRate(activity: Activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        runCatching {
            val dm = activity.getSystemService(DisplayManager::class.java)
            val display: Display? = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            val modes = display?.supportedModes ?: return
            val current = display.mode
            val best = modes
                .filter { it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight }
                .maxByOrNull { it.refreshRate }
                ?: modes.maxByOrNull { it.refreshRate }
            if (best != null && best.refreshRate > current.refreshRate) {
                val attrs = activity.window.attributes
                attrs.preferredDisplayModeId = best.modeId
                activity.window.attributes = attrs
            }
        }
    }
    fun resetDefaultRefreshRate(activity: Activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        runCatching {
            val attrs = activity.window.attributes
            if (attrs.preferredDisplayModeId != 0) {
                attrs.preferredDisplayModeId = 0
                activity.window.attributes = attrs
            }
        }
    }
}

/**
 * V4 + V1: Convenience modifier applying real AGSL Liquid Glass SDF refraction + V2 dispersion
 * directly on the GPU RenderNode (API 33+).
 */
@Composable
fun Modifier.agslLiquidGlassRefraction(
    enabled: Boolean,
    intensity: Float = 0.65f,
    dispersion: Float = 0.65f
): Modifier {
    if (!enabled || (intensity <= 0.001f && dispersion <= 0.001f) || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    val shader = remember { AgslShaderEngine.createLiquidShaderOrNull() } ?: return this
    val phaseState = LocalPrismAnimPhase.current
    return this.graphicsLayer {
        renderEffect = AgslShaderEngine.updateLiquidRenderEffect(
            shaderObj = shader,
            widthPx = size.width,
            heightPx = size.height,
            timeSec = phaseState.value,
            intensity = intensity,
            dispersion = dispersion
        )
    }
}

/**
 * V7: GPU thermal shimmer distortion modifier for Lava Hot surfaces (API 33+).
 */
@Composable
fun Modifier.agslLavaHeatDistortion(
    enabled: Boolean,
    strength: Float = 0.72f
): Modifier {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    val shader = remember { AgslShaderEngine.createLavaShaderOrNull() } ?: return this
    val phaseState = LocalPrismAnimPhase.current
    return this.graphicsLayer {
        renderEffect = AgslShaderEngine.updateLavaRenderEffect(
            shaderObj = shader,
            widthPx = size.width,
            heightPx = size.height,
            timeSec = phaseState.value,
            strength = strength
        )
    }
}

/**
 * V15: Smooth spring vector morphing icon transition (Play↔Pause, Lock↔Unlock, Mute↔Unmute, Expand↔Collapse).
 * Runs purely in GPU draw/layer phase for locked 120/144fps.
 */
@Composable
fun MorphingIcon(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    size: Dp = 24.dp,
    rotateKey: Boolean = false,
    modifier: Modifier = Modifier
) {
    val morphEnabled = LocalMorphIconsEnabled.current
    if (!morphEnabled) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier.size(size)
        )
        return
    }
    val angle by animateFloatAsState(
        targetValue = if (rotateKey) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f),
        label = "morph_rot"
    )
    AnimatedContent(
        targetState = icon,
        transitionSpec = {
            (scaleIn(initialScale = 0.55f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 460f)) + fadeIn()) togetherWith
                (scaleOut(targetScale = 0.65f) + fadeOut())
        },
        modifier = modifier.graphicsLayer { rotationZ = angle * 0.25f },
        label = "morph_icon"
    ) { target ->
        Icon(
            imageVector = target,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size)
        )
    }
}
