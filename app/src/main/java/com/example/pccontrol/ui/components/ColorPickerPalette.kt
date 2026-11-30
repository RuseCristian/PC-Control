package com.example.pccontrol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.pccontrol.model.AccentColor
import com.example.pccontrol.ui.theme.PcIcons

const val NO_COLOR_HEX = "NONE"
const val THEME_COLOR_HEX = "THEME"

val PresetPaletteColors = listOf(
    NO_COLOR_HEX,
    THEME_COLOR_HEX
) + AccentColor.entries.map { it.hex }

@Composable
fun ColorPickerPalette(
    selectedHex: String,
    onColorSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val borderSelectionColor = MaterialTheme.colorScheme.onSurface
    val isNoColorSelected = selectedHex.equals(NO_COLOR_HEX, ignoreCase = true)
    val isThemeSelected = selectedHex.equals(THEME_COLOR_HEX, ignoreCase = true)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PresetPaletteColors.chunked(7).forEach { colorRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                colorRow.forEach { hex ->
                    val isNoColorItem = hex.equals(NO_COLOR_HEX, ignoreCase = true)
                    val isThemeItem = hex.equals(THEME_COLOR_HEX, ignoreCase = true)

                    if (isNoColorItem) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .border(
                                    width = if (isNoColorSelected) 3.dp else 1.dp,
                                    color = if (isNoColorSelected) borderSelectionColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onColorSelect(NO_COLOR_HEX)
                                }
                        ) {
                            Icon(
                                imageVector = PcIcons.Clear,
                                contentDescription = "No Color",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else if (isThemeItem) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(
                                    width = if (isThemeSelected) 3.dp else 1.dp,
                                    color = if (isThemeSelected) borderSelectionColor else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onColorSelect(THEME_COLOR_HEX)
                                }
                        ) {
                            Icon(
                                imageVector = PcIcons.Palette,
                                contentDescription = "Same as Theme Color",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        val accentOption = AccentColor.entries.find { it.hex.equals(hex, ignoreCase = true) }
                        val color = accentOption?.primaryColor ?: try {
                            Color(android.graphics.Color.parseColor(hex))
                        } catch (e: Exception) {
                            MaterialTheme.colorScheme.primary
                        }
                        val onColor = accentOption?.onPrimaryColor ?: Color.White
                        val isSelected = hex.equals(selectedHex, ignoreCase = true)

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) borderSelectionColor else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onColorSelect(hex)
                                }
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = PcIcons.Check,
                                    contentDescription = "Selected",
                                    tint = onColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
