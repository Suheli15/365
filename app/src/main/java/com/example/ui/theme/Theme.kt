package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class TakaExtraColors(
    val border: Color,
    val surfaceSubtle: Color,
    val textMuted: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val gold: Color,
    val goldContainer: Color,
    val heroCardBg: Color,
    val heroCardContent: Color,
    val heroCardMuted: Color,
    val heroTrack: Color,
    val headerGreen: Color,
    val headerContent: Color,
    val pendingCellBg: Color,
    val barInactive: Color,
    val isDark: Boolean
)

val LightExtraColors = TakaExtraColors(
    border = LightBorder,
    surfaceSubtle = LightSurfaceSubtle,
    textMuted = LightTextMuted,
    success = StatusSuccessLight,
    successContainer = StatusSuccessBgLight,
    warning = StatusWarningLight,
    warningContainer = StatusWarningBgLight,
    gold = BankGold600,
    goldContainer = BankGold100,
    heroCardBg = BankGreen800,
    heroCardContent = Color(0xFFFFFFFF),
    heroCardMuted = Color(0xFFCDE0D6),
    heroTrack = Color(0xFFDEE6E1),
    headerGreen = BankGreen800,
    headerContent = Color(0xFFFFFFFF),
    pendingCellBg = Color(0xFFEDF1EE),
    barInactive = Color(0xFFC9D6CE),
    isDark = false
)

val DarkExtraColors = TakaExtraColors(
    border = DarkBorder,
    surfaceSubtle = DarkSurfaceElevated,
    textMuted = DarkTextMuted,
    success = StatusSuccessDark,
    successContainer = StatusSuccessBgDark,
    warning = StatusWarningDark,
    warningContainer = StatusWarningBgDark,
    gold = BankGold500,
    goldContainer = Color(0xFF2B2212),
    heroCardBg = Color(0xFF103324),
    heroCardContent = Color(0xFFF2F7F4),
    heroCardMuted = Color(0xFFA5C2B4),
    heroTrack = Color(0xFF253830),
    headerGreen = Color(0xFF0E2E21),
    headerContent = Color(0xFFF2F7F4),
    pendingCellBg = Color(0xFF1E2B25),
    barInactive = Color(0xFF2C4037),
    isDark = true
)

val LocalTakaExtraColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = BankGreen800,
    onPrimary = Color.White,
    primaryContainer = BankGreen100,
    onPrimaryContainer = BankGreen900,
    secondary = BankGold600,
    onSecondary = Color.White,
    secondaryContainer = BankGold100,
    onSecondaryContainer = Color(0xFF4F3405),
    tertiary = BankGreen600,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = Color(0xFFE7ECE9),
    error = StatusErrorLight,
    onError = Color.White,
    errorContainer = StatusErrorBgLight,
    onErrorContainer = StatusErrorLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkGreenAccent,
    onPrimary = Color(0xFF062316),
    primaryContainer = DarkGreenContainer,
    onPrimaryContainer = Color(0xFFC2EED8),
    secondary = BankGold500,
    onSecondary = Color(0xFF261D06),
    secondaryContainer = Color(0xFF322814),
    onSecondaryContainer = Color(0xFFF1DBA4),
    tertiary = BankGreen500,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF212D27),
    error = StatusErrorDark,
    onError = Color(0xFF3D0C0A),
    errorContainer = StatusErrorBgDark,
    onErrorContainer = StatusErrorDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun TakaChallengeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalTakaExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

object TakaTheme {
    val extra: TakaExtraColors
        @Composable get() = LocalTakaExtraColors.current
}
