package com.example.pccontrol.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SquarishButtonVariant {
    PRIMARY_CYAN,
    PRIMARY_EMERALD,
    PRIMARY_PURPLE,
    OUTLINE,
    SECONDARY_DARK,
    DANGER
}

/**
 * Button styled to match BaseCard (Nested level): same corner radius, tint, border colors and
 * glass sheen. No glow; buttons are small nested elements, so the glow stays reserved for
 * top-level cards. [buttonOpacity] is applied once to a fully opaque color, so 1.0f is always solid.
 * [showAccentGlow] is kept for source compatibility and is now ignored.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun SquarishButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    variant: SquarishButtonVariant = SquarishButtonVariant.PRIMARY_CYAN,
    enabled: Boolean = true,
    cornerRadius: Dp = 12.dp,
    height: Dp = 44.dp,
    accentColor: Color? = null,
    showAccentGlow: Boolean = false,
    buttonOpacity: Float = 1.0f
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(cornerRadius)

    val surfaceColor = MaterialTheme.colorScheme.surface
    val isLight = surfaceColor.luminance() > 0.5f

    val primaryAccent = accentColor ?: MaterialTheme.colorScheme.primary
    val onPrimaryAccent = MaterialTheme.colorScheme.onPrimary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceText = MaterialTheme.colorScheme.onSurface

    // Same border and tint recipe as BaseCard (Nested / selected).
    val nestedBorderColor =
        if (isLight) Color(0xFF8E959D).copy(alpha = 0.40f) else Color(0xFFC0C0C0).copy(alpha = 0.25f)

    val nestedSurface = onSurfaceText
        .copy(alpha = if (isLight) 0.04f else 0.06f)
        .compositeOver(surfaceColor)

    val accentSurface = primaryAccent
        .copy(alpha = if (isLight) 0.15f else 0.16f)
        .compositeOver(surfaceVariant)

    val (containerColor, contentColor, border) = when (variant) {
        SquarishButtonVariant.PRIMARY_CYAN -> Triple(
            primaryAccent,
            onPrimaryAccent,
            null
        )
        SquarishButtonVariant.PRIMARY_EMERALD -> Triple(
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.onSecondary,
            null
        )
        SquarishButtonVariant.PRIMARY_PURPLE -> Triple(
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.onTertiary,
            null
        )
        // Looks like a "selected" BaseCard: accent tint plus accent border.
        SquarishButtonVariant.OUTLINE -> Triple(
            accentSurface.copy(alpha = buttonOpacity),
            primaryAccent,
            BorderStroke(1.5.dp, primaryAccent)
        )
        // Looks like a Nested BaseCard.
        SquarishButtonVariant.SECONDARY_DARK -> Triple(
            nestedSurface.copy(alpha = buttonOpacity),
            onSurfaceText,
            BorderStroke(1.dp, nestedBorderColor)
        )
        SquarishButtonVariant.DANGER -> Triple(
            MaterialTheme.colorScheme.error,
            MaterialTheme.colorScheme.onError,
            null
        )
    }

    // Same sheen as BaseCard Nested: soft light falling from the top.
    val glassSheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isLight) 0.18f else 0.04f),
            Color.Transparent
        )
    )

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        // The sheen is drawn as an overlay on the Button itself, so it never
        // affects measurement. The button keeps its natural, content-based width.
        modifier = modifier
            .height(height)
            .drawWithContent {
                drawContent()
                drawRoundRect(
                    brush = glassSheen,
                    cornerRadius = CornerRadius(cornerRadius.toPx())
                )
            },
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = surfaceVariant.copy(alpha = 0.5f),
            disabledContentColor = onSurfaceText.copy(alpha = 0.5f)
        ),
        border = border,
        // Same padding as the original button.
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
            Text(
                text = text.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}