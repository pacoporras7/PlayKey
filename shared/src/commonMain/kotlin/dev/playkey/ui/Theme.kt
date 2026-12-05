package dev.playkey.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.AvatarShop
import dev.playkey.model.Appearance
import dev.playkey.model.Subject
import dev.playkey.model.ThemeMode

/** Brand colours, the same in light and dark mode. */
object PlayKeyColors {
    val Indigo = Color(0xFF5B5BD6)
    val Orange = Color(0xFFFF8A3D)
    val Pink = Color(0xFFE0457B)
    val Green = Color(0xFF22A863)
    val Red = Color(0xFFE5484D)
    val Sky = Color(0xFF2D9CDB)
    val Yellow = Color(0xFFFFC83D)
    val Purple = Color(0xFF9B51E0)
    val Teal = Color(0xFF14A3A3)
    val Ink = Color(0xFF1F1D2B)

    /** Okabe-Ito colours, told apart with every kind of colour blindness. */
    val SafeBlue = Color(0xFF0072B2)
    val SafeOrange = Color(0xFFD55E00)

    /** Colours the child's companion can unlock, in [AvatarShop.COLOR_STARS] order. */
    val Avatar = listOf(Indigo, Orange, Pink, Green, Sky, Yellow, Purple, Teal)

    fun forSubject(subject: Subject): Color = when (subject) {
        Subject.MATH -> Indigo
        Subject.LOGIC -> Orange
        Subject.LANGUAGE -> Pink
        Subject.SCIENCE -> Green
    }

    /** A darker shade, used for the "3D" bottom edge of cards and buttons. */
    fun shade(color: Color, amount: Float = 0.28f): Color = lerp(color, Color.Black, amount)

    fun tint(color: Color, amount: Float = 0.85f): Color = lerp(color, Color.White, amount)
}

/** Colours that change with light/dark mode and the colour-blind option. */
@Immutable
data class PlayKeyPalette(
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val muted: Color,
    val correct: Color,
    val wrong: Color,
    val isDark: Boolean,
    val colorBlind: Boolean,
)

private fun palette(dark: Boolean, colorBlind: Boolean, highContrast: Boolean = false) = PlayKeyPalette(
    background = when {
        highContrast -> if (dark) Color.Black else Color.White
        dark -> Color(0xFF15141F)
        else -> Color(0xFFFFF8EE)
    },
    surface = when {
        highContrast -> if (dark) Color.Black else Color.White
        dark -> Color(0xFF242233)
        else -> Color.White
    },
    surfaceAlt = when {
        highContrast -> if (dark) Color(0xFF8C8C99) else Color(0xFF1A1A24)
        dark -> Color(0xFF2F2C42)
        else -> Color(0xFFF1EEF8)
    },
    ink = when {
        highContrast -> if (dark) Color.White else Color.Black
        dark -> Color(0xFFF4F2FF)
        else -> PlayKeyColors.Ink
    },
    muted = when {
        highContrast -> if (dark) Color(0xFFE6E6F0) else Color(0xFF2A2A36)
        dark -> Color(0xFFB4B0CC)
        else -> Color(0xFF6B6880)
    },
    correct = if (colorBlind) PlayKeyColors.SafeBlue else PlayKeyColors.Green,
    wrong = if (colorBlind) PlayKeyColors.SafeOrange else PlayKeyColors.Red,
    isDark = dark,
    colorBlind = colorBlind,
)

val LocalPalette = staticCompositionLocalOf { palette(dark = false, colorBlind = false) }

/** True when the family asked for less motion: effects check it and stay still. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Shortcut for the current [PlayKeyPalette]. */
val palette: PlayKeyPalette
    @Composable get() = LocalPalette.current

@Composable
fun PlayKeyTheme(appearance: Appearance = Appearance(), content: @Composable () -> Unit) {
    val dark = when (appearance.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colors = palette(dark, appearance.colorBlind, appearance.highContrast)
    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFF8E8CF0),
            onPrimary = Color.White,
            secondary = PlayKeyColors.Orange,
            tertiary = PlayKeyColors.Green,
            error = colors.wrong,
            background = colors.background,
            surface = colors.surface,
            onBackground = colors.ink,
            onSurface = colors.ink,
            surfaceVariant = colors.surfaceAlt,
            onSurfaceVariant = colors.muted,
            secondaryContainer = Color(0xFF3A3760),
            onSecondaryContainer = colors.ink,
        )
    } else {
        lightColorScheme(
            primary = PlayKeyColors.Indigo,
            onPrimary = Color.White,
            secondary = PlayKeyColors.Orange,
            tertiary = PlayKeyColors.Green,
            error = colors.wrong,
            background = colors.background,
            surface = colors.surface,
            onBackground = colors.ink,
            onSurface = colors.ink,
            surfaceVariant = colors.surfaceAlt,
            onSurfaceVariant = colors.muted,
        )
    }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalPalette provides colors,
        LocalReduceMotion provides appearance.reduceMotion,
        LocalDensity provides Density(density.density, density.fontScale * appearance.textSize.scale),
    ) {
        MaterialTheme(
            colorScheme = scheme,
            shapes = Shapes(
                small = RoundedCornerShape(14.dp),
                medium = RoundedCornerShape(24.dp),
                large = RoundedCornerShape(32.dp),
            ),
            typography = roundedTypography(),
            content = content,
        )
    }
}

/** Big, heavy, friendly type: easy to read for children who are just learning. */
private fun roundedTypography(): Typography {
    val base = Typography()
    fun TextStyle.friendly(weight: FontWeight = FontWeight.SemiBold) = copy(fontWeight = weight, letterSpacing = 0.sp)
    return base.copy(
        headlineLarge = base.headlineLarge.friendly(FontWeight.ExtraBold),
        headlineMedium = base.headlineMedium.friendly(FontWeight.ExtraBold),
        titleLarge = base.titleLarge.friendly(FontWeight.Bold),
        titleMedium = base.titleMedium.friendly(FontWeight.Bold),
        bodyLarge = base.bodyLarge.copy(fontSize = 17.sp, lineHeight = 24.sp),
        bodyMedium = base.bodyMedium.copy(fontSize = 15.sp, lineHeight = 21.sp),
        labelLarge = base.labelLarge.friendly(FontWeight.Bold),
    )
}
