package com.example.pccontrol.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.pccontrol.model.AccentColor
import com.example.pccontrol.model.ThemeMode

@Composable
fun PcControlTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentColor: AccentColor = AccentColor.CYAN,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM_DEFAULT -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentColor.primaryColor,
            onPrimary = accentColor.onPrimaryColor,
            primaryContainer = accentColor.primaryDimColor,
            onPrimaryContainer = accentColor.onPrimaryColor,
            secondary = EmeraldGreen,
            onSecondary = Color(0xFF101010),
            secondaryContainer = EmeraldGreenDim,
            onSecondaryContainer = Color.White,
            tertiary = DeepPurple,
            onTertiary = Color.White,
            tertiaryContainer = DeepPurpleDim,
            onTertiaryContainer = Color.White,
            background = BackgroundDark,
            onBackground = TextPrimary,
            surface = CardSurface,
            onSurface = TextPrimary,
            surfaceVariant = CardSurfaceElevated,
            onSurfaceVariant = TextSecondary,
            outline = CardBorder,
            outlineVariant = CardBorderGlow,
            error = ErrorRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = accentColor.primaryDimColor,
            onPrimary = Color.White,
            primaryContainer = accentColor.primaryColor,
            onPrimaryContainer = accentColor.onPrimaryColor,
            secondary = EmeraldGreenDim,
            onSecondary = Color.White,
            secondaryContainer = EmeraldGreen,
            onSecondaryContainer = Color(0xFF101010),
            tertiary = DeepPurpleDim,
            onTertiary = Color.White,
            tertiaryContainer = DeepPurple,
            onTertiaryContainer = Color.White,
            background = Color(0xFFF4F4F6),
            onBackground = Color(0xFF18181B),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF18181B),
            surfaceVariant = Color(0xFFF1F1F4),
            onSurfaceVariant = Color(0xFF52525B),
            outline = Color(0xFFE2E2E8),
            outlineVariant = Color(0xFFD4D4DC),
            error = ErrorRed,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
