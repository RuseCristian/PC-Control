package com.example.pccontrol.model

import androidx.compose.ui.graphics.Color
import com.example.pccontrol.ui.theme.DeepPurple
import com.example.pccontrol.ui.theme.DeepPurpleDim
import com.example.pccontrol.ui.theme.DeepPurpleGlow
import com.example.pccontrol.ui.theme.ElectricCyan
import com.example.pccontrol.ui.theme.ElectricCyanDim
import com.example.pccontrol.ui.theme.ElectricCyanGlow
import com.example.pccontrol.ui.theme.EmeraldGreen
import com.example.pccontrol.ui.theme.EmeraldGreenDim
import com.example.pccontrol.ui.theme.EmeraldGreenGlow

enum class ThemeMode(val title: String, val description: String) {
    DARK("Dark", "Dark background and card surfaces (#101010)"),
    LIGHT("Light", "Clean light background and white card surfaces"),
    SYSTEM_DEFAULT("System Default", "Follows system dark or light mode preference")
}


enum class AccentColor(
    val label: String,
    val hex: String,
    val primaryColor: Color,
    val primaryDimColor: Color,
    val primaryGlowColor: Color,
    val onPrimaryColor: Color
) {
    CRIMSON_RED(
        label = "Crimson Red",
        hex = "#EF4444",
        primaryColor = Color(0xFFEF4444),
        primaryDimColor = Color(0xFFB91C1C),
        primaryGlowColor = Color(0x33EF4444),
        onPrimaryColor = Color.White
    ),
    SUNSET_ORANGE(
        label = "Sunset Orange",
        hex = "#FF7700",
        primaryColor = Color(0xFFFF7700),
        primaryDimColor = Color(0xFFCC5500),
        primaryGlowColor = Color(0x33FF7700),
        onPrimaryColor = Color(0xFF101010)
    ),
    AMBER_GOLD(
        label = "Amber Gold",
        hex = "#F59E0B",
        primaryColor = Color(0xFFF59E0B),
        primaryDimColor = Color(0xFFB45309),
        primaryGlowColor = Color(0x33F59E0B),
        onPrimaryColor = Color(0xFF101010)
    ),
    PURE_YELLOW(
        label = "Yellow",
        hex = "#FFD60A",
        primaryColor = Color(0xFFFFD60A),
        primaryDimColor = Color(0xFFE6C000),
        primaryGlowColor = Color(0x33FFD60A),
        onPrimaryColor = Color.Black
    ),
    NEON_LIME(
        label = "Neon Lime",
        hex = "#A3E635",
        primaryColor = Color(0xFFA3E635),
        primaryDimColor = Color(0xFF65A30D),
        primaryGlowColor = Color(0x33A3E635),
        onPrimaryColor = Color(0xFF101010)
    ),
    EMERALD(
        label = "Emerald Green",
        hex = "#00FF88",
        primaryColor = EmeraldGreen,
        primaryDimColor = EmeraldGreenDim,
        primaryGlowColor = EmeraldGreenGlow,
        onPrimaryColor = Color(0xFF101010)
    ),
    CYAN(
        label = "Cyan",
        hex = "#00F0FF",
        primaryColor = ElectricCyan,
        primaryDimColor = ElectricCyanDim,
        primaryGlowColor = ElectricCyanGlow,
        onPrimaryColor = Color(0xFF101010)
    ),
    ELECTRIC_BLUE(
        label = "Electric Blue",
        hex = "#3B82F6",
        primaryColor = Color(0xFF3B82F6),
        primaryDimColor = Color(0xFF1D4ED8),
        primaryGlowColor = Color(0x333B82F6),
        onPrimaryColor = Color.White
    ),
    INDIGO_NEON(
        label = "Indigo Neon",
        hex = "#6366F1",
        primaryColor = Color(0xFF6366F1),
        primaryDimColor = Color(0xFF4338CA),
        primaryGlowColor = Color(0x336366F1),
        onPrimaryColor = Color.White
    ),
    ROYAL_PURPLE(
        label = "Royal Purple",
        hex = "#A855F7",
        primaryColor = DeepPurple,
        primaryDimColor = DeepPurpleDim,
        primaryGlowColor = DeepPurpleGlow,
        onPrimaryColor = Color.White
    ),
    NEON_FUCHSIA(
        label = "Neon Fuchsia",
        hex = "#D946EF",
        primaryColor = Color(0xFFD946EF),
        primaryDimColor = Color(0xFFA21CAF),
        primaryGlowColor = Color(0x33D946EF),
        onPrimaryColor = Color.White
    ),
    ROSE_PINK(
        label = "Rose Pink",
        hex = "#EC4899",
        primaryColor = Color(0xFFEC4899),
        primaryDimColor = Color(0xFFBE185D),
        primaryGlowColor = Color(0x33EC4899),
        onPrimaryColor = Color.White
    )
}


enum class AnimatedBackgroundStyle(
    val title: String,
    val description: String
) {
    CYBER_WARP_STREAM("Spinning Tesseract", "A minimalist 4D hypercube wireframe tesseract smoothly spinning in deep space"),
    SYNTHWAVE_GRID_HORIZON("Interstellar Evasion", "A minimalist rocketship performing acrobatic evasions through geometric asteroids"),
    CIRCUIT_BOARD_HUD("Tech Circuit PCB", "Interlocking PCB copper traces, processor chip outlines, and signal pulses"),
    RIPPLE_POND("Ripple Pond", "Soft concentric rings expanding and overlapping across still, glowing water"),
    PARTICLE_FLOW_FIELD("Flow Field", "Thousands of glowing particles drifting along slowly shifting currents of light"),
    CONSTELLATION_NETWORK("Constellation Network", "Drifting stars that link into a living web, with pulses of light hopping between them")
}

data class SettingsState(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentColor: AccentColor = AccentColor.CYAN,
    val isHapticFeedbackEnabled: Boolean = true,
    val isAnimatedBackgroundEnabled: Boolean = true,
    val animatedBackgroundStyle: AnimatedBackgroundStyle = AnimatedBackgroundStyle.CYBER_WARP_STREAM,
    val cardOpacity: Float = 0.9f,
    val isCardAccentGlowEnabled: Boolean = true,
    val audioCuesVolume: Float = 0.8f,
    val isAudioCuesEnabled: Boolean = true
)
