package com.example.pccontrol.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.model.AccentColor
import com.example.pccontrol.model.AnimatedBackgroundStyle
import com.example.pccontrol.model.SettingsState
import com.example.pccontrol.model.ThemeMode
import com.example.pccontrol.ui.components.BaseCard
import com.example.pccontrol.ui.components.BaseScreenElement
import com.example.pccontrol.ui.components.CardLevel
import com.example.pccontrol.ui.components.ToggleCard
import com.example.pccontrol.ui.theme.PcControlTheme
import com.example.pccontrol.ui.theme.PcIcons
import com.example.pccontrol.viewmodel.SettingsViewModel
import kotlin.math.roundToInt

const val SETTINGS_SCREEN_ROUTE = "SettingsScreenRoute"

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settingsState by viewModel.settingsState.collectAsState()
    val haptic = LocalHapticFeedback.current

    SettingsScreenContent(
        settingsState = settingsState,
        onThemeModeSelect = { mode ->
            viewModel.performHapticIfEnabled(haptic, HapticFeedbackType.LongPress)
            viewModel.setThemeMode(mode)
        },
        onAccentColorSelect = { color ->
            viewModel.performHapticIfEnabled(haptic, HapticFeedbackType.LongPress)
            viewModel.setAccentColor(color)
        },
        onCardOpacitySelect = { opacity ->
            viewModel.setCardOpacity(opacity)
        },
        onCardAccentGlowToggle = { enabled ->
            viewModel.performHapticIfEnabled(haptic, HapticFeedbackType.LongPress)
            viewModel.setCardAccentGlowEnabled(enabled)
        },
        onHapticToggle = { enabled ->
            viewModel.performHapticIfEnabled(haptic, HapticFeedbackType.LongPress)
            viewModel.setHapticFeedbackEnabled(enabled)
        },
        onAudioCuesToggle = { enabled ->
            viewModel.performHapticIfEnabled(haptic, HapticFeedbackType.LongPress)
            viewModel.setAudioCuesEnabled(enabled)
        },
        onAnimatedBackgroundToggle = { enabled ->
            viewModel.performHapticIfEnabled(haptic, HapticFeedbackType.LongPress)
            viewModel.setAnimatedBackgroundEnabled(enabled)
        },
        onAnimatedBackgroundStyleSelect = { style ->
            viewModel.performHapticIfEnabled(haptic, HapticFeedbackType.LongPress)
            viewModel.setAnimatedBackgroundStyle(style)
        },
        onNavigateBack = {
            viewModel.performHapticIfEnabled(haptic, HapticFeedbackType.LongPress)
            onNavigateBack()
        },
        modifier = modifier
    )
}

@Composable
fun SettingsScreenContent(
    settingsState: SettingsState,
    onThemeModeSelect: (ThemeMode) -> Unit,
    onAccentColorSelect: (AccentColor) -> Unit,
    onCardOpacitySelect: (Float) -> Unit,
    onCardAccentGlowToggle: (Boolean) -> Unit,
    onHapticToggle: (Boolean) -> Unit,
    onAudioCuesToggle: (Boolean) -> Unit,
    onAnimatedBackgroundToggle: (Boolean) -> Unit,
    onAnimatedBackgroundStyleSelect: (AnimatedBackgroundStyle) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceText = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantText = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant

    BaseScreenElement(
        title = "Settings",
        modifier = modifier,
        cardOpacity = settingsState.cardOpacity,
        showAccentGlow = settingsState.isCardAccentGlowEnabled,
        onNavigateBack = onNavigateBack
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // CARD 1: Appearance & Theme
            item {
                BaseCard(
                    modifier = Modifier.fillMaxWidth(),
                    level = CardLevel.Primary,
                    cardOpacity = settingsState.cardOpacity,
                    glowColor = settingsState.accentColor.primaryColor,
                    showAccentGlow = settingsState.isCardAccentGlowEnabled
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Section Header
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = PcIcons.Palette,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "APPEARANCE & THEME",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceVariantText,
                                letterSpacing = 0.8.sp
                            )
                        }

                        // Subheading: Theme Mode
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Theme Mode",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurfaceText
                            )

                            ThemeMode.entries.forEach { mode ->
                                val isSelected = mode == settingsState.themeMode

                                BaseCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    level = CardLevel.Nested,
                                    selected = isSelected,
                                    cardOpacity = settingsState.cardOpacity,
                                    glowColor = settingsState.accentColor.primaryColor,
                                    onClick = { onThemeModeSelect(mode) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onThemeModeSelect(mode) },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = primaryColor,
                                                unselectedColor = onSurfaceVariantText
                                            )
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mode.title,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (isSelected) onSurfaceText else onSurfaceVariantText
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = mode.description,
                                                fontSize = 11.sp,
                                                color = onSurfaceVariantText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Subheading: Accent Color Palette
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Accent Color Palette",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurfaceText
                            )
                            Text(
                                text = "Select a primary accent color to dynamically update the active app theme",
                                fontSize = 11.sp,
                                color = onSurfaceVariantText
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                AccentColor.entries.chunked(4).forEach { rowColors ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowColors.forEach { colorOption ->
                                            val isSelected = colorOption == settingsState.accentColor

                                            BaseCard(
                                                modifier = Modifier.weight(1f),
                                                level = CardLevel.Nested,
                                                selected = isSelected,
                                                cardOpacity = settingsState.cardOpacity,
                                                glowColor = colorOption.primaryColor,
                                                onClick = { onAccentColorSelect(colorOption) }
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(colorOption.primaryColor)
                                                            .border(
                                                                width = if (isSelected) 2.dp else 0.dp,
                                                                color = Color.White,
                                                                shape = CircleShape
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = PcIcons.Check,
                                                                contentDescription = "Selected",
                                                                tint = colorOption.onPrimaryColor,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(6.dp))

                                                    Text(
                                                        text = colorOption.label,
                                                        fontSize = 10.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) onSurfaceText else onSurfaceVariantText,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2,
                                                        minLines = 2,
                                                        lineHeight = 12.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Subheading: Card Surface Opacity
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Card Surface Opacity",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = onSurfaceText
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Adjust transparency of card surfaces (30% to 100%)",
                                        fontSize = 11.sp,
                                        color = onSurfaceVariantText
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${(settingsState.cardOpacity * 100).roundToInt()}%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }

                            Slider(
                                value = settingsState.cardOpacity * 100f,
                                onValueChange = { value ->
                                    onCardOpacitySelect(value / 100f)
                                },
                                valueRange = 30f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = primaryColor,
                                    activeTrackColor = primaryColor,
                                    inactiveTrackColor = surfaceVariantColor
                                )
                            )
                        }

                        // Subheading: Card Accent Color Glow Toggle
                        ToggleCard(
                            title = "Card Accent Glow",
                            description = "Show colored accent glows and tag highlights on cards",
                            checked = settingsState.isCardAccentGlowEnabled,
                            onCheckedChange = onCardAccentGlowToggle,
                            cardOpacity = settingsState.cardOpacity
                        )
                    }
                }
            }

            // CARD 2: Touch & Interaction
            item {
                BaseCard(
                    modifier = Modifier.fillMaxWidth(),
                    level = CardLevel.Primary,
                    cardOpacity = settingsState.cardOpacity,
                    glowColor = settingsState.accentColor.primaryColor,
                    showAccentGlow = settingsState.isCardAccentGlowEnabled
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Section Header
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = PcIcons.Sliders,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TOUCH & INTERACTION",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceVariantText,
                                letterSpacing = 0.8.sp
                            )
                        }

                        // Haptic Feedback Toggle
                        ToggleCard(
                            title = "Haptic Feedback",
                            description = "Vibration on button taps, card drag-and-drop, tab switches, and long-press actions",
                            checked = settingsState.isHapticFeedbackEnabled,
                            onCheckedChange = onHapticToggle,
                            cardOpacity = settingsState.cardOpacity
                        )

                        // Audio Cues Toggle
                        ToggleCard(
                            title = "Audio Cues",
                            description = "Sound effect feedback on button taps, card actions, status updates, and interactions",
                            checked = settingsState.isAudioCuesEnabled,
                            onCheckedChange = onAudioCuesToggle,
                            cardOpacity = settingsState.cardOpacity
                        )
                    }
                }
            }

            // CARD 3: Display & Animation
            item {
                BaseCard(
                    modifier = Modifier.fillMaxWidth(),
                    level = CardLevel.Primary,
                    cardOpacity = settingsState.cardOpacity,
                    glowColor = settingsState.accentColor.primaryColor,
                    showAccentGlow = settingsState.isCardAccentGlowEnabled
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Section Header
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = PcIcons.Sparkles,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DISPLAY & ANIMATION",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceVariantText,
                                letterSpacing = 0.8.sp
                            )
                        }

                        // Animated Background Toggle
                        ToggleCard(
                            title = "Animated Background",
                            description = "Enable dynamic 3D motion backgrounds rendered behind app screens",
                            checked = settingsState.isAnimatedBackgroundEnabled,
                            onCheckedChange = onAnimatedBackgroundToggle,
                            cardOpacity = settingsState.cardOpacity
                        )

                        // Animated Background Style Selection
                        if (settingsState.isAnimatedBackgroundEnabled) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Ambient Motion Preset",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = onSurfaceText
                                )

                                AnimatedBackgroundStyle.entries.forEach { styleOption ->
                                    val isSelected = styleOption == settingsState.animatedBackgroundStyle

                                    BaseCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        level = CardLevel.Nested,
                                        selected = isSelected,
                                        cardOpacity = settingsState.cardOpacity,
                                        glowColor = settingsState.accentColor.primaryColor,
                                        onClick = { onAnimatedBackgroundStyleSelect(styleOption) }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { onAnimatedBackgroundStyleSelect(styleOption) },
                                                colors = RadioButtonDefaults.colors(
                                                    selectedColor = primaryColor,
                                                    unselectedColor = onSurfaceVariantText
                                                )
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = styleOption.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = if (isSelected) onSurfaceText else onSurfaceVariantText
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = styleOption.description,
                                                    fontSize = 11.sp,
                                                    color = onSurfaceVariantText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(name = "Settings Screen Preview - Dark", showBackground = true, backgroundColor = 0xFF101010, widthDp = 412, heightDp = 915)
@Composable
fun SettingsScreenPreviewDark() {
    PcControlTheme(themeMode = ThemeMode.DARK) {
        SettingsScreenContent(
            settingsState = SettingsState(
                themeMode = ThemeMode.DARK,
                accentColor = AccentColor.CYAN,
                isHapticFeedbackEnabled = true,
                isAudioCuesEnabled = true,
                isAnimatedBackgroundEnabled = true,
                animatedBackgroundStyle = AnimatedBackgroundStyle.CYBER_WARP_STREAM,
                cardOpacity = 0.9f
            ),
            onThemeModeSelect = {},
            onAccentColorSelect = {},
            onCardOpacitySelect = {},
            onCardAccentGlowToggle = {},
            onHapticToggle = {},
            onAudioCuesToggle = {},
            onAnimatedBackgroundToggle = {},
            onAnimatedBackgroundStyleSelect = {},
            onNavigateBack = {}
        )
    }
}

@Preview(name = "Settings Screen Preview - Light", showBackground = true, backgroundColor = 0xFFF4F4F6, widthDp = 412, heightDp = 915)
@Composable
fun SettingsScreenPreviewLight() {
    PcControlTheme(themeMode = ThemeMode.LIGHT) {
        SettingsScreenContent(
            settingsState = SettingsState(
                themeMode = ThemeMode.LIGHT,
                accentColor = AccentColor.CYAN,
                isHapticFeedbackEnabled = true,
                isAudioCuesEnabled = true,
                isAnimatedBackgroundEnabled = true,
                animatedBackgroundStyle = AnimatedBackgroundStyle.CYBER_WARP_STREAM,
                cardOpacity = 0.9f
            ),
            onThemeModeSelect = {},
            onAccentColorSelect = {},
            onCardOpacitySelect = {},
            onCardAccentGlowToggle = {},
            onHapticToggle = {},
            onAudioCuesToggle = {},
            onAnimatedBackgroundToggle = {},
            onAnimatedBackgroundStyleSelect = {},
            onNavigateBack = {}
        )
    }
}
