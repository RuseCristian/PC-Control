package com.example.pccontrol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.model.ThemeMode
import com.example.pccontrol.ui.theme.PcControlTheme

enum class CardLevel {
    Primary,
    Nested
}

@Composable
fun BaseCard(
    modifier: Modifier = Modifier,
    level: CardLevel = CardLevel.Primary,
    selected: Boolean = false,
    enabled: Boolean = true,
    cornerRadius: Dp = if (level == CardLevel.Primary) 18.dp else 12.dp,
    borderColor: Color? = null,
    glowColor: Color? = null,
    showAccentGlow: Boolean = true,
    cardOpacity: Float = 1.0f,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(if (level == CardLevel.Primary) 16.dp else 12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(cornerRadius)

    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val isLightCard = surfaceColor.luminance() > 0.5f

    // User opacity is the single source of truth.
    // Differentiate card level and selection via opaque tint overlay before applying cardOpacity,
    // guaranteeing that at cardOpacity = 1.0f, the background is 100% opaque.
    val opaqueSurface = when {
        selected -> {
            val tint = (glowColor ?: primaryColor).copy(alpha = if (isLightCard) 0.15f else 0.16f)
            tint.compositeOver(surfaceVariantColor)
        }
        level == CardLevel.Nested -> {
            val tint = onSurfaceColor.copy(alpha = if (isLightCard) 0.04f else 0.06f)
            tint.compositeOver(surfaceColor)
        }
        else -> surfaceColor
    }

    val cardBackgroundColor = opaqueSurface.copy(alpha = cardOpacity)

    // Border determination:
    // If selected, draw an accent-colored border.
    val effectiveBorderColor = when {
        selected -> borderColor ?: (glowColor ?: primaryColor)
        borderColor != null -> borderColor
        else -> if (isLightCard) {
            Color(0xFF8E959D).copy(alpha = if (level == CardLevel.Primary) 0.65f else 0.40f)
        } else {
            Color(0xFFC0C0C0).copy(alpha = if (level == CardLevel.Primary) 0.45f else 0.25f)
        }
    }

    val borderWidth = if (selected) 1.5.dp else 1.dp

    // Glass sheen: soft light gradient from top of card
    val glassSheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(
                alpha = if (isLightCard) {
                    if (level == CardLevel.Primary) 0.35f else 0.18f
                } else {
                    if (level == CardLevel.Primary) 0.08f else 0.04f
                }
            ),
            Color.Transparent
        )
    )

    // Glow logic:
    // Adjusted light mode glow alpha to 0.28f for balanced visibility on bright backgrounds.
    val innerGlowAlpha = if (isLightCard) 0.28f else 0.22f
    val shouldShowGlow = selected || (level == CardLevel.Primary && showAccentGlow && glowColor != null)
    val effectiveGlowColor = if (shouldShowGlow) {
        (glowColor ?: primaryColor).copy(alpha = innerGlowAlpha)
    } else {
        Color.Transparent
    }

    val glowRadiusFactor = if (isLightCard) 0.80f else 0.75f

    val cardModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .border(borderWidth, effectiveBorderColor, shape)
        .let { base ->
            if (onClick != null && enabled) {
                base.clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            } else base
        }

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = cardBackgroundColor,
        contentColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (effectiveGlowColor != Color.Transparent) {
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(effectiveGlowColor, Color.Transparent),
                                center = Offset(0f, 0f),
                                radius = size.width * glowRadiusFactor
                            )
                        )
                    }
                }
                .background(glassSheen)
                .padding(contentPadding),
            content = content
        )
    }
}

@Preview(name = "BaseCard Primary Dark", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun BaseCardPrimaryDarkPreview() {
    PcControlTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            BaseCard(level = CardLevel.Primary, glowColor = Color(0xFF00E5FF)) {
                Column {
                    Text("Primary Card Title", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Primary card content goes here.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Preview(name = "BaseCard Primary Light - Moderate Glow", showBackground = true, backgroundColor = 0xFFF4F4F6)
@Composable
fun BaseCardPrimaryLightPreview() {
    PcControlTheme(themeMode = ThemeMode.LIGHT) {
        Box(modifier = Modifier.padding(16.dp)) {
            BaseCard(level = CardLevel.Primary, glowColor = Color(0xFF00BCD4)) {
                Column {
                    Text("Primary Card Title (Light)", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Primary card content with balanced light glow.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Preview(name = "BaseCard Nested Unselected Dark", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun BaseCardNestedUnselectedDarkPreview() {
    PcControlTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            BaseCard(level = CardLevel.Nested, selected = false) {
                Text("Nested Card (Unselected)", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Preview(name = "BaseCard Nested Selected Light - Moderate Glow", showBackground = true, backgroundColor = 0xFFF4F4F6)
@Composable
fun BaseCardNestedSelectedLightPreview() {
    PcControlTheme(themeMode = ThemeMode.LIGHT) {
        Box(modifier = Modifier.padding(16.dp)) {
            BaseCard(level = CardLevel.Nested, selected = true, glowColor = Color(0xFF00BCD4)) {
                Text("Nested Card (Selected Light Glow)", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
