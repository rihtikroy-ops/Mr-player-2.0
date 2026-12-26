package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object BiometricHelper {

    fun canUseBiometric(context: Context): Boolean = runCatching {
        val manager = BiometricManager.from(context)
        val result = manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        result == BiometricManager.BIOMETRIC_SUCCESS
    }.getOrDefault(false)

    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        negativeButtonText: String = "Use Password / PIN",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                    errorCode != BiometricPrompt.ERROR_USER_CANCELED
                ) {
                    onError(errString.toString())
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onError("Fingerprint not recognized. Try again.")
            }
        }
        val prompt = BiometricPrompt(activity, executor, callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButtonText)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .build()
        runCatching { prompt.authenticate(info) }.onFailure {
            onError(it.localizedMessage ?: "Biometric prompt unavailable on this device.")
        }
    }
}

/**
 * Shared real accelerometer tilt holder (normalized -1f..1f for X and Y).
 * Read only inside graphicsLayer / draw blocks to stay 60/120fps without recompositions.
 */
class DeviceTiltHolder(
    val tilt: MutableState<Offset> = mutableStateOf(Offset.Zero)
)

val LocalDeviceTilt = staticCompositionLocalOf { DeviceTiltHolder() }
val LocalParallaxIntensity = staticCompositionLocalOf { 0f }
val LocalElasticScrollEnabled = staticCompositionLocalOf { false }

@Composable
fun DeviceTiltProvider(
    enabled: Boolean,
    intensity: Float,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val holder = remember { DeviceTiltHolder() }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            holder.tilt.value = Offset.Zero
            return@DisposableEffect onDispose {}
        }
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sm == null || sensor == null) {
            return@DisposableEffect onDispose {}
        }
        var smoothX = 0f
        var smoothY = 0f
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val v0 = event.values.getOrNull(0)?.takeIf { it.isFinite() } ?: 0f
                val v1 = event.values.getOrNull(1)?.takeIf { it.isFinite() } ?: 0f
                val rawX = v0 / 9.81f
                val rawY = v1 / 9.81f
                smoothX = smoothX * 0.84f + rawX.coerceIn(-1f, 1f) * 0.16f
                smoothY = smoothY * 0.84f + (rawY - 0.35f).coerceIn(-1f, 1f) * 0.16f
                holder.tilt.value = Offset(smoothX, smoothY)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching { sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME) }
        onDispose { runCatching { sm.unregisterListener(listener) } }
    }

    CompositionLocalProvider(
        LocalDeviceTilt provides holder,
        LocalParallaxIntensity provides (if (enabled) intensity.coerceIn(0f, 1f) else 0f)
    ) {
        content()
    }
}

/**
 * #29 Color-Bleed Edge Lighting: breathing HDR halo along screen borders matching
 * active theme colors and live music energy pulse.
 */
@Composable
fun ColorBleedEdgeOverlay(
    enabled: Boolean,
    intensity: Float,
    primaryColor: Color,
    secondaryColor: Color,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    if (!enabled || intensity <= 0.02f) return
    val phaseState = LocalPrismAnimPhase.current
    Canvas(modifier = modifier.fillMaxSize()) {
        val phase = phaseState.value
        val w = size.width
        val h = size.height
        val breath = (sin(phase * 1.4f) * 0.5f + 0.5f)
        val alphaBase = (0.18f + breath * 0.20f + pulse * 0.28f) * intensity.coerceIn(0f, 1f)
        val edgeThickness = (18f + breath * 14f + pulse * 20f) * intensity.coerceIn(0.3f, 1f)

        // Top edge bleed
        drawRect(
            brush = Brush.verticalGradient(
                listOf(primaryColor.copy(alpha = alphaBase), Color.Transparent),
                startY = 0f,
                endY = edgeThickness * 2.2f
            )
        )
        // Bottom edge bleed
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, secondaryColor.copy(alpha = alphaBase)),
                startY = h - edgeThickness * 2.4f,
                endY = h
            )
        )
        // Left edge bleed
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(primaryColor.copy(alpha = alphaBase * 0.85f), Color.Transparent),
                startX = 0f,
                endX = edgeThickness * 1.7f
            )
        )
        // Right edge bleed
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, secondaryColor.copy(alpha = alphaBase * 0.85f)),
                startX = w - edgeThickness * 1.7f,
                endX = w
            )
        )
        // Traveling crisp edge spark line
        val spark = ((phase / (2f * PI).toFloat()) % 1f)
        val xStart = w * spark - w * 0.18f
        drawLine(
            color = primaryColor.copy(alpha = (alphaBase * 1.4f).coerceAtMost(0.95f)),
            start = Offset(xStart.coerceIn(0f, w), 2f),
            end = Offset((xStart + w * 0.22f).coerceIn(0f, w), 2f),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
        val xBot = w * (1f - spark)
        drawLine(
            color = secondaryColor.copy(alpha = (alphaBase * 1.35f).coerceAtMost(0.95f)),
            start = Offset((xBot - w * 0.18f).coerceIn(0f, w), h - 2f),
            end = Offset((xBot + w * 0.08f).coerceIn(0f, w), h - 2f),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
    }
}
