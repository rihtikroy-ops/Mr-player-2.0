package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.R
import com.example.model.AppThemeId
import com.example.model.CustomThemeConfig
import com.example.model.FlatColorConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class PrismThemeSpec(
    val id: AppThemeId,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val background: Color,
    val bgGradientStart: Color,
    val bgGradientEnd: Color,
    val surface: Color,
    val card: Color,
    val headerBg: Color,
    val footerBg: Color,
    val menuBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val folderColor: Color,
    val sliderActive: Color,
    val sliderThumb: Color,
    val sliderTrack: Color,
    val borderColor: Color,
    val glowColor: Color,
    val glowEnabled: Boolean = false,
    val glassEnabled: Boolean = false,
    val animatedEnabled: Boolean = false,
    val liquidEnabled: Boolean = false,
    val lavaEnabled: Boolean = false,
    val ambientReactive: Boolean = false,
    val isLightSurface: Boolean = false,
    val cornerRadius: Dp = 18.dp,
    val depthElevation: Dp = 6.dp,
    val gradientAngleDeg: Float = 135f,
    val backgroundDrawableRes: Int? = null,
    val customBgImagePath: String? = null,
    val customHeaderImagePath: String? = null,
    val customFooterImagePath: String? = null,
    val customButtonImagePath: String? = null,
    val customFolderImagePath: String? = null,
    val customMenuImagePath: String? = null,
    val customBgOverridePath: String? = null,
    val ambientPulse: Float = 0f,
    val useFlatGradient: Boolean = true
) {
    fun backgroundBrush(): Brush {
        return if (!useFlatGradient && id == AppThemeId.FLAT_COLOR) {
            Brush.linearGradient(listOf(background, background))
        } else {
            val rad = gradientAngleDeg * (PI / 180.0)
            val dx = cos(rad).toFloat()
            val dy = sin(rad).toFloat()
            Brush.linearGradient(
                colors = listOf(bgGradientStart, background, bgGradientEnd),
                start = androidx.compose.ui.geometry.Offset(
                    if (dx >= 0) 0f else 1000f,
                    if (dy >= 0) 0f else 1600f
                ),
                end = androidx.compose.ui.geometry.Offset(
                    if (dx >= 0) 1000f else 0f,
                    if (dy >= 0) 1600f else 0f
                )
            )
        }
    }
}

val LocalPrismTheme = staticCompositionLocalOf {
    buildPrismThemeSpec(
        themeId = AppThemeId.FROSTY_GLASS,
        flat = FlatColorConfig(),
        custom = CustomThemeConfig(),
        ambientHue = 195f,
        ambientPulse = 0f
    )
}

fun buildPrismThemeSpec(
    themeId: AppThemeId,
    flat: FlatColorConfig,
    custom: CustomThemeConfig,
    ambientHue: Float,
    ambientPulse: Float,
    themeBgOverrides: Map<String, String> = emptyMap()
): PrismThemeSpec {
    val overridePath = themeBgOverrides[themeId.name]?.takeIf { it.isNotBlank() }
    val rawSpec = when (themeId) {
        AppThemeId.FLAT_COLOR -> PrismThemeSpec(
            id = themeId,
            primary = Color(flat.primaryHex),
            secondary = Color(flat.secondaryHex),
            accent = Color(flat.primaryHex),
            background = Color(flat.backgroundHex),
            bgGradientStart = Color(flat.gradientStartHex),
            bgGradientEnd = Color(flat.gradientEndHex),
            surface = Color(flat.surfaceHex),
            card = Color(flat.cardHex),
            headerBg = Color(flat.surfaceHex).copy(alpha = 0.94f),
            footerBg = Color(flat.surfaceHex).copy(alpha = 0.96f),
            menuBg = Color(flat.cardHex).copy(alpha = 0.98f),
            textPrimary = Color(flat.textHex),
            textSecondary = Color(flat.subTextHex),
            folderColor = Color(flat.folderHex),
            sliderActive = Color(flat.sliderActiveHex),
            sliderThumb = Color(flat.primaryHex),
            sliderTrack = Color(flat.sliderTrackHex),
            borderColor = Color(flat.primaryHex).copy(alpha = 0.35f),
            glowColor = Color(flat.primaryHex),
            cornerRadius = flat.cornerRadiusDp.dp,
            depthElevation = flat.shadeDepthDp.dp,
            gradientAngleDeg = flat.gradientAngleDeg,
            useFlatGradient = flat.useGradient,
            backgroundDrawableRes = R.drawable.img_theme_flat
        )

        AppThemeId.NEON_GLOW -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFF00FFF5),
            secondary = Color(0xFFFF00EE),
            accent = Color(0xFF40FF1A),
            background = Color(0xFF010105),
            bgGradientStart = Color(0xFF02040D),
            bgGradientEnd = Color(0xFF0D0114),
            surface = Color(0xDB03050C),
            card = Color(0xD403050C),
            headerBg = Color(0xE0020309),
            footerBg = Color(0xE8020309),
            menuBg = Color(0xFA040612),
            textPrimary = Color(0xFFF2FFFF),
            textSecondary = Color(0xFF8CFFF9),
            folderColor = Color(0xFFFF00EE),
            sliderActive = Color(0xFF00FFF5),
            sliderThumb = Color(0xFF40FF1A),
            sliderTrack = Color(0xFF141D30),
            borderColor = Color(0xFF00FFF5),
            glowColor = Color(0xFF00FFF5),
            glowEnabled = true,
            cornerRadius = 18.dp,
            depthElevation = 18.dp,
            backgroundDrawableRes = R.drawable.img_theme_neon
        )

        AppThemeId.FROSTY_GLASS -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFF7AEBFF),
            secondary = Color(0xFFBDF2FF),
            accent = Color(0xFFE6FAFF),
            background = Color(0xFF041424),
            bgGradientStart = Color(0xFF062038),
            bgGradientEnd = Color(0xFF0B3A5C),
            surface = Color(0x1E082A48),
            card = Color(0x16092C4A),
            headerBg = Color(0x2007233C),
            footerBg = Color(0x2807233C),
            menuBg = Color(0xEB071F36),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFD9F3FF),
            folderColor = Color(0xFF8BEFFF),
            sliderActive = Color(0xFF7AEBFF),
            sliderThumb = Color(0xFFFFFFFF),
            sliderTrack = Color(0x388BEFFF),
            borderColor = Color(0xB8C7F5FF),
            glowColor = Color(0xFF80EEFF),
            glassEnabled = true,
            cornerRadius = 24.dp,
            depthElevation = 14.dp,
            backgroundDrawableRes = R.drawable.img_theme_frost
        )

        AppThemeId.ANIMATED_UI -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFFC266FF),
            secondary = Color(0xFF00F6FF),
            accent = Color(0xFFFF389C),
            background = Color(0xFF050314),
            bgGradientStart = Color(0xFF1A073D),
            bgGradientEnd = Color(0xFF042240),
            surface = Color(0x66120B32),
            card = Color(0x52120B32),
            headerBg = Color(0x5E0E0828),
            footerBg = Color(0x700E0828),
            menuBg = Color(0xF2120A30),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFDCCBFF),
            folderColor = Color(0xFF00F6FF),
            sliderActive = Color(0xFFFF389C),
            sliderThumb = Color(0xFF00F6FF),
            sliderTrack = Color(0x45FFFFFF),
            borderColor = Color(0xFFC266FF),
            glowColor = Color(0xFFC266FF),
            animatedEnabled = true,
            glowEnabled = true,
            glassEnabled = true,
            cornerRadius = 22.dp,
            depthElevation = 14.dp,
            backgroundDrawableRes = R.drawable.img_theme_animated
        )

        AppThemeId.LIQUID_GLASS -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFF6B4EFF),
            secondary = Color(0xFF14CFCB),
            accent = Color(0xFFCB6BFF),
            background = Color(0xFFCDCBD2),
            bgGradientStart = Color(0xFFEDE2D6),
            bgGradientEnd = Color(0xFF4F607A),
            surface = Color(0x0AFFFFFF),
            card = Color(0x06FFFFFF),
            headerBg = Color(0x06FFFFFF),
            footerBg = Color(0x0CFFFFFF),
            menuBg = Color(0xE6F4F6FA),
            textPrimary = Color(0xFF080B12),
            textSecondary = Color(0xFF1E2636),
            folderColor = Color(0xFF6B4EFF),
            sliderActive = Color(0xFF6B4EFF),
            sliderThumb = Color(0xFFFFFFFF),
            sliderTrack = Color(0x28FFFFFF),
            borderColor = Color(0xF5FFFFFF),
            glowColor = Color(0xFF6B4EFF),
            glassEnabled = true,
            liquidEnabled = true,
            isLightSurface = true,
            cornerRadius = 26.dp,
            depthElevation = 16.dp,
            backgroundDrawableRes = R.drawable.img_theme_liquid_glass
        )

        AppThemeId.LAVA_HOT -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFFFF6D1A),
            secondary = Color(0xFFFFCC00),
            accent = Color(0xFFFF2200),
            background = Color(0xFF0E0201),
            bgGradientStart = Color(0xFF280601),
            bgGradientEnd = Color(0xFF0C0100),
            surface = Color(0xDD140806),
            card = Color(0xE6180A07),
            headerBg = Color(0xDE130705),
            footerBg = Color(0xEC110604),
            menuBg = Color(0xF51A0906),
            textPrimary = Color(0xFFFFF8F0),
            textSecondary = Color(0xFFFFC9A6),
            folderColor = Color(0xFFFFAE14),
            sliderActive = Color(0xFFFF6D1A),
            sliderThumb = Color(0xFFFFF266),
            sliderTrack = Color(0xFF47160B),
            borderColor = Color(0xFFFF7A00),
            glowColor = Color(0xFFFF4500),
            glowEnabled = true,
            lavaEnabled = true,
            cornerRadius = 20.dp,
            depthElevation = 16.dp,
            backgroundDrawableRes = R.drawable.img_theme_lava
        )

        AppThemeId.CUSTOM_STUDIO -> PrismThemeSpec(
            id = themeId,
            primary = Color(custom.buttonColorHex),
            secondary = Color(custom.sliderActiveHex),
            accent = Color(custom.folderTintHex),
            background = Color(custom.backgroundTintHex).copy(alpha = 1f),
            bgGradientStart = Color(custom.headerColorHex).copy(alpha = 1f),
            bgGradientEnd = Color(custom.footerColorHex).copy(alpha = 1f),
            surface = Color(custom.menuColorHex),
            card = Color(custom.buttonColorHex).copy(alpha = 0.24f),
            headerBg = Color(custom.headerColorHex),
            footerBg = Color(custom.footerColorHex),
            menuBg = Color(custom.menuColorHex),
            textPrimary = Color(custom.textHex),
            textSecondary = Color(custom.textHex).copy(alpha = 0.72f),
            folderColor = Color(custom.folderTintHex),
            sliderActive = Color(custom.sliderActiveHex),
            sliderThumb = Color(custom.sliderThumbHex),
            sliderTrack = Color(custom.sliderTrackHex),
            borderColor = Color(custom.buttonColorHex).copy(alpha = 0.55f),
            glowColor = Color(custom.sliderActiveHex),
            glassEnabled = true,
            cornerRadius = 20.dp,
            depthElevation = 8.dp,
            customBgImagePath = custom.backgroundImagePath,
            customHeaderImagePath = custom.headerImagePath,
            customFooterImagePath = custom.footerImagePath,
            customButtonImagePath = custom.buttonImagePath,
            customFolderImagePath = custom.folderImagePath,
            customMenuImagePath = custom.menuImagePath,
            backgroundDrawableRes = R.drawable.img_theme_flat
        )

        AppThemeId.AMBIENT_SYNC -> {
            val h1 = (ambientHue % 360f + 360f) % 360f
            val h2 = (h1 + 58f) % 360f
            val h3 = (h1 + 140f) % 360f
            val primary = Color.hsv(h1, 0.85f, 1.0f)
            val secondary = Color.hsv(h2, 0.82f, 1.0f)
            val accent = Color.hsv(h3, 0.80f, 1.0f)
            val bgStart = Color.hsv(h1, 0.78f, 0.14f + ambientPulse * 0.08f)
            val bgEnd = Color.hsv(h2, 0.82f, 0.11f + ambientPulse * 0.07f)
            PrismThemeSpec(
                id = themeId,
                primary = primary,
                secondary = secondary,
                accent = accent,
                background = Color(0xFF06060C),
                bgGradientStart = bgStart,
                bgGradientEnd = bgEnd,
                surface = Color.hsv(h1, 0.45f, 0.16f).copy(alpha = 0.88f),
                card = Color.hsv(h1, 0.40f, 0.20f).copy(alpha = 0.82f),
                headerBg = bgStart.copy(alpha = 0.86f),
                footerBg = bgEnd.copy(alpha = 0.90f),
                menuBg = Color.hsv(h2, 0.50f, 0.16f).copy(alpha = 0.95f),
                textPrimary = Color(0xFFFDFDFF),
                textSecondary = primary.copy(alpha = 0.88f),
                folderColor = secondary,
                sliderActive = primary,
                sliderThumb = accent,
                sliderTrack = primary.copy(alpha = 0.24f),
                borderColor = primary.copy(alpha = 0.45f + ambientPulse * 0.45f),
                glowColor = primary,
                glowEnabled = true,
                animatedEnabled = true,
                ambientReactive = true,
                cornerRadius = 22.dp,
                depthElevation = (6f + ambientPulse * 8f).dp,
                ambientPulse = ambientPulse,
                backgroundDrawableRes = R.drawable.img_theme_ambient
            )
        }

        AppThemeId.SUNSET_TROPICAL -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFFFF6B9D),
            secondary = Color(0xFFFFB347),
            accent = Color(0xFF2CE3D6),
            background = Color(0xFF120616),
            bgGradientStart = Color(0xFF2B0E26),
            bgGradientEnd = Color(0xFF0A202E),
            surface = Color(0x261B0A1E),
            card = Color(0x20220D24),
            headerBg = Color(0x2E1A0B20),
            footerBg = Color(0x3D16091E),
            menuBg = Color(0xF0200E26),
            textPrimary = Color(0xFFFFF9FC),
            textSecondary = Color(0xFFFFD8E6),
            folderColor = Color(0xFFFFB347),
            sliderActive = Color(0xFFFF6B9D),
            sliderThumb = Color(0xFF2CE3D6),
            sliderTrack = Color(0x40FFFFFF),
            borderColor = Color(0xA6FF94BD),
            glowColor = Color(0xFFFF6B9D),
            glassEnabled = true,
            glowEnabled = true,
            cornerRadius = 24.dp,
            depthElevation = 12.dp,
            backgroundDrawableRes = R.drawable.img_theme_sunset_tropical
        )

        AppThemeId.COMING_SOON -> buildPrismThemeSpec(
            themeId = AppThemeId.FROSTY_GLASS,
            flat = flat,
            custom = custom,
            ambientHue = ambientHue,
            ambientPulse = ambientPulse,
            themeBgOverrides = themeBgOverrides
        )

        AppThemeId.THUNDERSTORM -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFF7AD7FF),
            secondary = Color(0xFFB5E8FF),
            accent = Color(0xFFE6FAFF),
            background = Color(0xFF040914),
            bgGradientStart = Color(0xFF0B182E),
            bgGradientEnd = Color(0xFF02060E),
            surface = Color(0x9E0A1629),
            card = Color(0x880C1B33),
            headerBg = Color(0xB8060F1F),
            footerBg = Color(0xCC060F1F),
            menuBg = Color(0xF2081326),
            textPrimary = Color(0xFFF2FAFF),
            textSecondary = Color(0xFFB0D8F0),
            folderColor = Color(0xFF7AD7FF),
            sliderActive = Color(0xFF7AD7FF),
            sliderThumb = Color(0xFFFFFFFF),
            sliderTrack = Color(0x407AD7FF),
            borderColor = Color(0x998CD9FF),
            glowColor = Color(0xFF66CCFF),
            glowEnabled = true,
            glassEnabled = true,
            animatedEnabled = true,
            cornerRadius = 22.dp,
            depthElevation = 16.dp
        )

        AppThemeId.FERROFLUID -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFFC6D4E6),
            secondary = Color(0xFF56E0FF),
            accent = Color(0xFFFFFFFF),
            background = Color(0xFF030407),
            bgGradientStart = Color(0xFF0C1018),
            bgGradientEnd = Color(0xFF020204),
            surface = Color(0xCC080A10),
            card = Color(0xD40A0D14),
            headerBg = Color(0xE006080D),
            footerBg = Color(0xE805070B),
            menuBg = Color(0xFA090C14),
            textPrimary = Color(0xFFF7FAFF),
            textSecondary = Color(0xFFAAB8CC),
            folderColor = Color(0xFFC6D4E6),
            sliderActive = Color(0xFF56E0FF),
            sliderThumb = Color(0xFFFFFFFF),
            sliderTrack = Color(0xFF1E2633),
            borderColor = Color(0xB39BB4D4),
            glowColor = Color(0xFF56E0FF),
            glowEnabled = true,
            animatedEnabled = true,
            ambientReactive = true,
            cornerRadius = 20.dp,
            depthElevation = 18.dp,
            ambientPulse = ambientPulse
        )

        AppThemeId.MERCURY_METAL -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFFE5ECF5),
            secondary = Color(0xFF9FB4CC),
            accent = Color(0xFFFFFFFF),
            background = Color(0xFF0B0E14),
            bgGradientStart = Color(0xFF28313E),
            bgGradientEnd = Color(0xFF0D1118),
            surface = Color(0x78202835),
            card = Color(0x66273140),
            headerBg = Color(0x881C2430),
            footerBg = Color(0x9919202B),
            menuBg = Color(0xF01C232E),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFD2DCE8),
            folderColor = Color(0xFFE5ECF5),
            sliderActive = Color(0xFFFFFFFF),
            sliderThumb = Color(0xFFE6F0FF),
            sliderTrack = Color(0x4D9FB4CC),
            borderColor = Color(0xD9E5ECF5),
            glowColor = Color(0xFFD2E2F5),
            liquidEnabled = true,
            glassEnabled = true,
            animatedEnabled = true,
            cornerRadius = 26.dp,
            depthElevation = 16.dp
        )

        AppThemeId.PHOENIX_EMBER -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFFFF8811),
            secondary = Color(0xFFFFD033),
            accent = Color(0xFFFF2E00),
            background = Color(0xFF0A0302),
            bgGradientStart = Color(0xFF220802),
            bgGradientEnd = Color(0xFF070201),
            surface = Color(0xCC160704),
            card = Color(0xD61A0805),
            headerBg = Color(0xDE130503),
            footerBg = Color(0xE8100402),
            menuBg = Color(0xF51A0704),
            textPrimary = Color(0xFFFFF8ED),
            textSecondary = Color(0xFFFFCE99),
            folderColor = Color(0xFFFFB224),
            sliderActive = Color(0xFFFF7A00),
            sliderThumb = Color(0xFFFFE766),
            sliderTrack = Color(0xFF3E160B),
            borderColor = Color(0xCCFF8C1A),
            glowColor = Color(0xFFFF5500),
            glowEnabled = true,
            lavaEnabled = true,
            animatedEnabled = true,
            cornerRadius = 20.dp,
            depthElevation = 16.dp
        )

        AppThemeId.LIVING_MOSS -> PrismThemeSpec(
            id = themeId,
            primary = Color(0xFF5AE89C),
            secondary = Color(0xFF9DF2C4),
            accent = Color(0xFF2CE3B6),
            background = Color(0xFF04120B),
            bgGradientStart = Color(0xFF0B2919),
            bgGradientEnd = Color(0xFF030D08),
            surface = Color(0x380A2618),
            card = Color(0x2E0D2E1D),
            headerBg = Color(0x45071F13),
            footerBg = Color(0x52071F13),
            menuBg = Color(0xEB071C12),
            textPrimary = Color(0xFFF2FFF7),
            textSecondary = Color(0xFFBBEED3),
            folderColor = Color(0xFF5AE89C),
            sliderActive = Color(0xFF5AE89C),
            sliderThumb = Color(0xFFE8FFF2),
            sliderTrack = Color(0x385AE89C),
            borderColor = Color(0xA67EF2B5),
            glowColor = Color(0xFF45E08E),
            glassEnabled = true,
            animatedEnabled = true,
            cornerRadius = 24.dp,
            depthElevation = 14.dp
        )
    }
    return rawSpec.copy(customBgOverridePath = overridePath)
}

@Composable
fun PrismXTheme(
    themeId: AppThemeId,
    flatConfig: FlatColorConfig,
    customConfig: CustomThemeConfig,
    ambientHue: Float,
    ambientPulse: Float,
    themeBgOverrides: Map<String, String> = emptyMap(),
    content: @Composable () -> Unit
) {
    val raw = buildPrismThemeSpec(themeId, flatConfig, customConfig, ambientHue, ambientPulse, themeBgOverrides)
    val animDuration = if (raw.ambientReactive) 140 else 280

    val primary by animateColorAsState(raw.primary, tween(animDuration), label = "p")
    val secondary by animateColorAsState(raw.secondary, tween(animDuration), label = "s")
    val accent by animateColorAsState(raw.accent, tween(animDuration), label = "ac")
    val bg by animateColorAsState(raw.background, tween(animDuration), label = "bg")
    val bgStart by animateColorAsState(raw.bgGradientStart, tween(animDuration), label = "bgs")
    val bgEnd by animateColorAsState(raw.bgGradientEnd, tween(animDuration), label = "bge")
    val surface by animateColorAsState(raw.surface, tween(animDuration), label = "sf")
    val card by animateColorAsState(raw.card, tween(animDuration), label = "cd")
    val border by animateColorAsState(raw.borderColor, tween(animDuration), label = "bd")
    val textPrimary by animateColorAsState(raw.textPrimary, tween(animDuration), label = "tp")
    val textSecondary by animateColorAsState(raw.textSecondary, tween(animDuration), label = "ts")

    val animatedSpec = raw.copy(
        primary = primary,
        secondary = secondary,
        accent = accent,
        background = bg,
        bgGradientStart = bgStart,
        bgGradientEnd = bgEnd,
        surface = surface,
        card = card,
        borderColor = border,
        textPrimary = textPrimary,
        textSecondary = textSecondary
    )

    val colorScheme: ColorScheme = if (animatedSpec.isLightSurface) {
        lightColorScheme(
            primary = animatedSpec.primary,
            secondary = animatedSpec.secondary,
            tertiary = animatedSpec.accent,
            background = animatedSpec.background,
            surface = animatedSpec.surface,
            surfaceVariant = animatedSpec.card,
            onPrimary = Color.White,
            onSecondary = Color(0xFF062426),
            onTertiary = Color.White,
            onBackground = animatedSpec.textPrimary,
            onSurface = animatedSpec.textPrimary,
            onSurfaceVariant = animatedSpec.textSecondary,
            outline = animatedSpec.borderColor
        )
    } else {
        darkColorScheme(
            primary = animatedSpec.primary,
            secondary = animatedSpec.secondary,
            tertiary = animatedSpec.accent,
            background = animatedSpec.background,
            surface = animatedSpec.surface,
            surfaceVariant = animatedSpec.card,
            onPrimary = Color(0xFF060A12),
            onSecondary = Color(0xFF060A12),
            onBackground = animatedSpec.textPrimary,
            onSurface = animatedSpec.textPrimary,
            onSurfaceVariant = animatedSpec.textSecondary,
            outline = animatedSpec.borderColor
        )
    }

    val shapes = Shapes(
        small = RoundedCornerShape((raw.cornerRadius * 0.6f).coerceAtLeast(6.dp)),
        medium = RoundedCornerShape(raw.cornerRadius),
        large = RoundedCornerShape((raw.cornerRadius * 1.25f).coerceAtMost(32.dp))
    )

    CompositionLocalProvider(LocalPrismTheme provides animatedSpec) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PrismTypography,
            shapes = shapes,
            content = content
        )
    }
}
