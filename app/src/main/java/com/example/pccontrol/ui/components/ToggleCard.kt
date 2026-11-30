package com.example.pccontrol.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.ui.theme.PcControlTheme

@Composable
fun ToggleCard(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    cardOpacity: Float = 1.0f
) {
    val haptic = LocalHapticFeedback.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceText = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantText = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant

    BaseCard(
        modifier = modifier.fillMaxWidth(),
        level = CardLevel.Nested,
        selected = false,
        showAccentGlow = false,
        cardOpacity = cardOpacity,
        enabled = enabled,
        onClick = if (enabled) { { onCheckedChange(!checked) } } else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) onSurfaceText else onSurfaceVariantText.copy(alpha = 0.6f)
                )
                if (!description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        fontSize = 11.sp,
                        color = if (enabled) onSurfaceVariantText else onSurfaceVariantText.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Switch(
                checked = checked,
                onCheckedChange = if (enabled) {
                    { newChecked ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCheckedChange(newChecked)
                    }
                } else null,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = primaryColor,
                    uncheckedThumbColor = onSurfaceVariantText,
                    uncheckedTrackColor = surfaceVariantColor
                )
            )
        }
    }
}

@Preview(name = "Toggle Card - Checked", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun ToggleCardCheckedPreview() {
    PcControlTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            ToggleCard(
                title = "Haptic Feedback",
                description = "Vibration on button taps, card drag-and-drop, tab switches, and long-press actions",
                checked = true,
                onCheckedChange = {}
            )
        }
    }
}

@Preview(name = "Toggle Card - Unchecked", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun ToggleCardUncheckedPreview() {
    PcControlTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            ToggleCard(
                title = "Audio Cues",
                description = "Sound effect feedback on button taps, card actions, status updates, and interactions",
                checked = false,
                onCheckedChange = {}
            )
        }
    }
}
