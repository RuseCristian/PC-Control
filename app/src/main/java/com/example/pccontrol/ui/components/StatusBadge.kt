package com.example.pccontrol.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.ui.theme.DeepPurple
import com.example.pccontrol.ui.theme.DeepPurpleDim
import com.example.pccontrol.ui.theme.ElectricCyan
import com.example.pccontrol.ui.theme.ElectricCyanDim
import com.example.pccontrol.ui.theme.EmeraldGreen
import com.example.pccontrol.ui.theme.EmeraldGreenDim
import com.example.pccontrol.ui.theme.WarningAmber

enum class StatusType {
    ONLINE,
    TURBO,
    OVERCLOCKED,
    WARNING,
    OFFLINE
}

@Composable
fun StatusBadge(
    status: StatusType,
    modifier: Modifier = Modifier,
    customText: String? = null
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val (brightAccentColor, darkAccentColor, defaultLabel) = when (status) {
        StatusType.ONLINE -> Triple(EmeraldGreen, EmeraldGreenDim, "ONLINE")
        StatusType.TURBO -> Triple(ElectricCyan, ElectricCyanDim, "TURBO")
        StatusType.OVERCLOCKED -> Triple(DeepPurple, DeepPurpleDim, "OVERCLOCKED")
        StatusType.WARNING -> Triple(WarningAmber, Color(0xFFC67800), "WARNING")
        StatusType.OFFLINE -> Triple(Color.Gray, Color(0xFF52525B), "OFFLINE")
    }

    val accentColor = brightAccentColor
    val textColor = if (isLight) darkAccentColor else brightAccentColor
    val labelText = customText ?: defaultLabel

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        modifier = modifier
            .background(
                color = accentColor.copy(alpha = if (isLight) 0.12f else 0.15f),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = textColor.copy(alpha = if (isLight) 0.4f else 0.6f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(if (status == StatusType.OFFLINE) 0.5f else alphaAnim)
                .background(textColor, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = labelText,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}
