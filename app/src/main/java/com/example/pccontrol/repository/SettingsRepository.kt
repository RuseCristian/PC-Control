package com.example.pccontrol.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.pccontrol.model.AccentColor
import com.example.pccontrol.model.AnimatedBackgroundStyle
import com.example.pccontrol.model.SettingsState
import com.example.pccontrol.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsRepository(context: Context? = null) {

    private val prefs: SharedPreferences? = context?.getSharedPreferences("pc_control_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<SettingsState> = _settings.asStateFlow()

    private fun loadSettings(): SettingsState {
        if (prefs == null) return SettingsState()

        val savedThemeName = prefs.getString("theme_mode", ThemeMode.DARK.name)
        val themeMode = try {
            ThemeMode.valueOf(savedThemeName ?: ThemeMode.DARK.name)
        } catch (e: Exception) {
            ThemeMode.DARK
        }

        val savedAccentName = prefs.getString("accent_color", AccentColor.CYAN.name)
        val accentColor = try {
            AccentColor.valueOf(savedAccentName ?: AccentColor.CYAN.name)
        } catch (e: Exception) {
            AccentColor.CYAN
        }

        val savedStyleName = prefs.getString("animated_background_style", AnimatedBackgroundStyle.CYBER_WARP_STREAM.name)
        val animatedBackgroundStyle = try {
            AnimatedBackgroundStyle.valueOf(savedStyleName ?: AnimatedBackgroundStyle.CYBER_WARP_STREAM.name)
        } catch (e: Exception) {
            AnimatedBackgroundStyle.CYBER_WARP_STREAM
        }

        val isHapticFeedbackEnabled = prefs.getBoolean("haptic_enabled", true)
        val isAnimatedBackgroundEnabled = prefs.getBoolean("animated_background_enabled", true)
        val cardOpacity = prefs.getFloat("card_opacity", 0.90f).coerceIn(0.3f, 1.0f)
        val isCardAccentGlowEnabled = prefs.getBoolean("card_accent_glow_enabled", true)
        val audioCuesVolume = prefs.getFloat("audio_cues_volume", 0.80f).coerceIn(0.0f, 1.0f)
        val isAudioCuesEnabled = prefs.getBoolean("audio_cues_enabled", true)

        return SettingsState(
            themeMode = themeMode,
            accentColor = accentColor,
            isHapticFeedbackEnabled = isHapticFeedbackEnabled,
            isAnimatedBackgroundEnabled = isAnimatedBackgroundEnabled,
            animatedBackgroundStyle = animatedBackgroundStyle,
            cardOpacity = cardOpacity,
            isCardAccentGlowEnabled = isCardAccentGlowEnabled,
            audioCuesVolume = audioCuesVolume,
            isAudioCuesEnabled = isAudioCuesEnabled
        )
    }

    fun updateThemeMode(mode: ThemeMode) {
        _settings.update { it.copy(themeMode = mode) }
        prefs?.edit()?.putString("theme_mode", mode.name)?.apply()
    }

    fun updateAccentColor(color: AccentColor) {
        _settings.update { it.copy(accentColor = color) }
        prefs?.edit()?.putString("accent_color", color.name)?.apply()
    }

    fun updateHapticFeedbackEnabled(enabled: Boolean) {
        _settings.update { it.copy(isHapticFeedbackEnabled = enabled) }
        prefs?.edit()?.putBoolean("haptic_enabled", enabled)?.apply()
    }

    fun updateAnimatedBackgroundEnabled(enabled: Boolean) {
        _settings.update { it.copy(isAnimatedBackgroundEnabled = enabled) }
        prefs?.edit()?.putBoolean("animated_background_enabled", enabled)?.apply()
    }

    fun updateAnimatedBackgroundStyle(style: AnimatedBackgroundStyle) {
        _settings.update { it.copy(animatedBackgroundStyle = style) }
        prefs?.edit()?.putString("animated_background_style", style.name)?.apply()
    }

    fun updateCardOpacity(opacity: Float) {
        val clampedOpacity = opacity.coerceIn(0.3f, 1.0f)
        _settings.update { it.copy(cardOpacity = clampedOpacity) }
        prefs?.edit()?.putFloat("card_opacity", clampedOpacity)?.apply()
    }

    fun updateCardAccentGlowEnabled(enabled: Boolean) {
        _settings.update { it.copy(isCardAccentGlowEnabled = enabled) }
        prefs?.edit()?.putBoolean("card_accent_glow_enabled", enabled)?.apply()
    }

    fun updateAudioCuesVolume(volume: Float) {
        val clampedVolume = volume.coerceIn(0.0f, 1.0f)
        _settings.update { it.copy(audioCuesVolume = clampedVolume) }
        prefs?.edit()?.putFloat("audio_cues_volume", clampedVolume)?.apply()
    }

    fun updateAudioCuesEnabled(enabled: Boolean) {
        _settings.update { it.copy(isAudioCuesEnabled = enabled) }
        prefs?.edit()?.putBoolean("audio_cues_enabled", enabled)?.apply()
    }
}
