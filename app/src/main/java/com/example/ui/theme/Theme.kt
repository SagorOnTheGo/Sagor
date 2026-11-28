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
import com.example.data.preferences.ThemeMode

@Immutable
data class LedgerSemanticColors(
    val income: Color,
    val expense: Color,
    val warning: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
    val isDark: Boolean
)

val LocalLedgerColors = staticCompositionLocalOf {
    LedgerSemanticColors(
        income = IncomeEmeraldLight,
        expense = ExpenseCrimsonLight,
        warning = WarningAmberLight,
        heroStart = HeroGradientStartLight,
        heroEnd = HeroGradientEndLight,
        onHero = Color.White,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = JadeSecondaryLight,
    onSecondary = OnJadeSecondaryLight,
    secondaryContainer = JadeContainerLight,
    onSecondaryContainer = OnJadeContainerLight,
    tertiary = GoldTertiaryLight,
    onTertiary = OnGoldTertiaryLight,
    tertiaryContainer = GoldContainerLight,
    onTertiaryContainer = OnGoldContainerLight,
    background = AlabasterBackground,
    onBackground = OnSurfaceInk,
    surface = PureCardSurface,
    onSurface = OnSurfaceInk,
    surfaceVariant = SubtleSageSurfaceVariant,
    onSurfaceVariant = OnSurfaceMuted,
    surfaceContainerLowest = PureCardSurface,
    surfaceContainerLow = Color(0xFFF1F5F3),
    surfaceContainer = Color(0xFFEBF1EE),
    surfaceContainerHigh = Color(0xFFE4ECE8),
    outline = HairlineOutlineLight,
    outlineVariant = Color(0xFFE3EAE6),
    error = ExpenseCrimsonLight,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = JadeSecondaryDark,
    onSecondary = OnJadeSecondaryDark,
    secondaryContainer = JadeContainerDark,
    onSecondaryContainer = OnJadeContainerDark,
    tertiary = GoldTertiaryDark,
    onTertiary = OnGoldTertiaryDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = OnGoldContainerDark,
    background = ObsidianBackground,
    onBackground = OnSurfaceSnow,
    surface = ObsidianSurface,
    onSurface = OnSurfaceSnow,
    surfaceVariant = ObsidianElevatedSurface,
    onSurfaceVariant = OnSurfaceFog,
    surfaceContainerLowest = Color(0xFF0A100D),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevatedSurface,
    surfaceContainerHigh = Color(0xFF24342D),
    outline = HairlineOutlineDark,
    outlineVariant = Color(0xFF22312B),
    error = ExpenseCrimsonDark,
    onError = Color(0xFF4B0909)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TakaTrackTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val semanticColors = if (useDark) {
        LedgerSemanticColors(
            income = IncomeEmeraldDark,
            expense = ExpenseCrimsonDark,
            warning = WarningAmberDark,
            heroStart = HeroGradientStartDark,
            heroEnd = HeroGradientEndDark,
            onHero = Color(0xFFF3FAF7),
            isDark = true
        )
    } else {
        LedgerSemanticColors(
            income = IncomeEmeraldLight,
            expense = ExpenseCrimsonLight,
            warning = WarningAmberLight,
            heroStart = HeroGradientStartLight,
            heroEnd = HeroGradientEndLight,
            onHero = Color.White,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalLedgerColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
