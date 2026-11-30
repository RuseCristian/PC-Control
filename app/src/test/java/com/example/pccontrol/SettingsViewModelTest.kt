package com.example.pccontrol

import com.example.pccontrol.model.AccentColor
import com.example.pccontrol.model.AnimatedBackgroundStyle
import com.example.pccontrol.model.ThemeMode
import com.example.pccontrol.repository.SettingsRepository
import com.example.pccontrol.viewmodel.SettingsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsViewModelTest {

    @Test
    fun testInitialSettingsState() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        val state = viewModel.settingsState.value
        assertEquals(ThemeMode.DARK, state.themeMode)
        assertEquals(AccentColor.CYAN, state.accentColor)
        assertTrue(state.isHapticFeedbackEnabled)
        assertTrue(state.isAnimatedBackgroundEnabled)
        assertEquals(AnimatedBackgroundStyle.CYBER_WARP_STREAM, state.animatedBackgroundStyle)
    }

    @Test
    fun testUpdateThemeMode() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        viewModel.setThemeMode(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, viewModel.settingsState.value.themeMode)

        viewModel.setThemeMode(ThemeMode.SYSTEM_DEFAULT)
        assertEquals(ThemeMode.SYSTEM_DEFAULT, viewModel.settingsState.value.themeMode)

        viewModel.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, viewModel.settingsState.value.themeMode)
    }

    @Test
    fun testUpdateAccentColorsAllOptions() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        AccentColor.entries.forEach { color ->
            viewModel.setAccentColor(color)
            assertEquals(color, viewModel.settingsState.value.accentColor)
        }
    }

    @Test
    fun testToggleHapticFeedback() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        viewModel.setHapticFeedbackEnabled(false)
        assertFalse(viewModel.settingsState.value.isHapticFeedbackEnabled)

        viewModel.setHapticFeedbackEnabled(true)
        assertTrue(viewModel.settingsState.value.isHapticFeedbackEnabled)
    }

    @Test
    fun testToggleAnimatedBackground() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        assertTrue(viewModel.settingsState.value.isAnimatedBackgroundEnabled)

        viewModel.setAnimatedBackgroundEnabled(false)
        assertFalse(viewModel.settingsState.value.isAnimatedBackgroundEnabled)

        viewModel.setAnimatedBackgroundEnabled(true)
        assertTrue(viewModel.settingsState.value.isAnimatedBackgroundEnabled)
    }

    @Test
    fun testUpdateAnimatedBackgroundStyleAllOptions() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        assertEquals(AnimatedBackgroundStyle.CYBER_WARP_STREAM, viewModel.settingsState.value.animatedBackgroundStyle)

        AnimatedBackgroundStyle.entries.forEach { style ->
            viewModel.setAnimatedBackgroundStyle(style)
            assertEquals(style, viewModel.settingsState.value.animatedBackgroundStyle)
        }
    }

    @Test
    fun testUpdateCardOpacity() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        viewModel.setCardOpacity(0.5f)
        assertEquals(0.5f, viewModel.settingsState.value.cardOpacity, 0.01f)

        // Test clamping between 0.3 and 1.0
        viewModel.setCardOpacity(0.1f)
        assertEquals(0.3f, viewModel.settingsState.value.cardOpacity, 0.01f)

        viewModel.setCardOpacity(1.5f)
        assertEquals(1.0f, viewModel.settingsState.value.cardOpacity, 0.01f)
    }

    @Test
    fun testToggleAudioCues() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        assertTrue(viewModel.settingsState.value.isAudioCuesEnabled)

        viewModel.setAudioCuesEnabled(false)
        assertFalse(viewModel.settingsState.value.isAudioCuesEnabled)

        viewModel.setAudioCuesEnabled(true)
        assertTrue(viewModel.settingsState.value.isAudioCuesEnabled)
    }

    @Test
    fun testAccentColorOnPrimaryContrast() {
        val darkText = androidx.compose.ui.graphics.Color(0xFF101010)
        val whiteText = androidx.compose.ui.graphics.Color.White

        // Bright accents require dark text for contrast
        assertEquals(darkText, AccentColor.CYAN.onPrimaryColor)
        assertEquals(darkText, AccentColor.EMERALD.onPrimaryColor)
        assertEquals(darkText, AccentColor.AMBER_GOLD.onPrimaryColor)
        assertEquals(darkText, AccentColor.SUNSET_ORANGE.onPrimaryColor)

        // Deeper accents require white text for contrast
        assertEquals(whiteText, AccentColor.ROYAL_PURPLE.onPrimaryColor)
        assertEquals(whiteText, AccentColor.ELECTRIC_BLUE.onPrimaryColor)
        assertEquals(whiteText, AccentColor.ROSE_PINK.onPrimaryColor)
        assertEquals(whiteText, AccentColor.CRIMSON_RED.onPrimaryColor)
    }

    @Test
    fun testCardAccentGlowToggle() {
        val repository = SettingsRepository()
        val viewModel = SettingsViewModel(repository)

        assertTrue(viewModel.settingsState.value.isCardAccentGlowEnabled)

        viewModel.setCardAccentGlowEnabled(false)
        assertFalse(viewModel.settingsState.value.isCardAccentGlowEnabled)

        viewModel.setCardAccentGlowEnabled(true)
        assertTrue(viewModel.settingsState.value.isCardAccentGlowEnabled)
    }
}
