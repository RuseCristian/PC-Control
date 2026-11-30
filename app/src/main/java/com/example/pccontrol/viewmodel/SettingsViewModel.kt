package com.example.pccontrol.viewmodel

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.lifecycle.ViewModel
import com.example.pccontrol.model.AccentColor
import com.example.pccontrol.model.AnimatedBackgroundStyle
import com.example.pccontrol.model.SettingsState
import com.example.pccontrol.model.ThemeMode
import com.example.pccontrol.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val repository: SettingsRepository = SettingsRepository()
) : ViewModel() {

    val settingsState: StateFlow<SettingsState> = repository.settings

    fun setThemeMode(mode: ThemeMode) {
        repository.updateThemeMode(mode)
    }

    fun setAccentColor(color: AccentColor) {
        repository.updateAccentColor(color)
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        repository.updateHapticFeedbackEnabled(enabled)
    }

    fun setAnimatedBackgroundEnabled(enabled: Boolean) {
        repository.updateAnimatedBackgroundEnabled(enabled)
    }

    fun setAnimatedBackgroundStyle(style: AnimatedBackgroundStyle) {
        repository.updateAnimatedBackgroundStyle(style)
    }

    fun setCardOpacity(opacity: Float) {
        repository.updateCardOpacity(opacity)
    }

    fun setCardAccentGlowEnabled(enabled: Boolean) {
        repository.updateCardAccentGlowEnabled(enabled)
    }

    fun setAudioCuesVolume(volume: Float) {
        repository.updateAudioCuesVolume(volume)
    }

    fun setAudioCuesEnabled(enabled: Boolean) {
        repository.updateAudioCuesEnabled(enabled)
    }

    fun performHapticIfEnabled(
        haptic: HapticFeedback,
        type: HapticFeedbackType = HapticFeedbackType.LongPress
    ) {
        if (settingsState.value.isHapticFeedbackEnabled) {
            haptic.performHapticFeedback(type)
        }
    }

    fun getRepository(): SettingsRepository = repository
}
