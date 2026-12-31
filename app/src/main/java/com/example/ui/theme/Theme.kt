package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = MidnightObsidian,
    primaryContainer = PaleGoldTint,
    onPrimaryContainer = SoftGold,
    secondary = LightEmerald,
    onSecondary = Color(0xFF002118),
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = Color(0xFFA7F3D8),
    tertiary = Color(0xFFE6BE8A),
    onTertiary = MidnightObsidian,
    background = MidnightObsidian,
    onBackground = IvoryText,
    surface = DeepSlate,
    onSurface = IvoryText,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = SilverMuted,
    outline = SlateBorder,
    outlineVariant = Color(0xFF1F3349),
    error = Color(0xFFFF7A85),
    onError = Color(0xFF3E000A),
    errorContainer = Color(0xFF5D131D),
    onErrorContainer = SoftCrimson
)

private val LightColorScheme = lightColorScheme(
    primary = AntiqueGold,
    onPrimary = PurePearl,
    primaryContainer = Color(0xFFF9EECE),
    onPrimaryContainer = Color(0xFF423000),
    secondary = ImperialEmerald,
    onSecondary = PurePearl,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = Color(0xFF06362A),
    tertiary = RoyalNavy,
    onTertiary = PurePearl,
    background = AlabasterIvory,
    onBackground = CharcoalInk,
    surface = PurePearl,
    onSurface = CharcoalInk,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = MutedBronze,
    outline = SandBorder,
    outlineVariant = Color(0xFFEAE2D4),
    error = VelvetCrimson,
    onError = PurePearl,
    errorContainer = SoftCrimson,
    onErrorContainer = Color(0xFF41000B)
)

@Composable
fun SheerazTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isRtl: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SheerazTypography,
            shapes = SheerazShapes,
            content = content
        )
    }
}
