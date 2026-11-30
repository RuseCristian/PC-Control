package com.example.pccontrol.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.ui.theme.EmeraldGreen
import com.example.pccontrol.ui.theme.ErrorRed
import com.example.pccontrol.ui.theme.PcControlTheme
import com.example.pccontrol.ui.theme.PcIcons
import com.example.pccontrol.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConnectionCard(
    connection: ConnectionConfig,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true
) {
    val haptic = LocalHapticFeedback.current

    val defaultPrimary = MaterialTheme.colorScheme.primary
    val isNoColor = !showAccentGlow || connection.accentColorHex.isBlank() || connection.accentColorHex.equals("NONE", ignoreCase = true)
    val badgeColor = if (isNoColor) {
        null
    } else if (connection.accentColorHex.equals("THEME", ignoreCase = true)) {
        defaultPrimary
    } else {
        try {
            Color(android.graphics.Color.parseColor(connection.accentColorHex))
        } catch (e: Exception) {
            defaultPrimary
        }
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline
    val primaryTextColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    val isLightCard = surfaceColor.luminance() > 0.5f
    val tagTextColor = if (badgeColor != null) {
        if (isLightCard && badgeColor.luminance() > 0.35f) {
            Color(
                red = (badgeColor.red * 0.45f),
                green = (badgeColor.green * 0.45f),
                blue = (badgeColor.blue * 0.45f),
                alpha = 1f
            )
        } else {
            badgeColor
        }
    } else {
        secondaryTextColor
    }

    // Dot Animation based on status
    val infiniteTransition = rememberInfiniteTransition(label = "dotPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (connection.isChecking) 600 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (connection.isChecking) 600 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val dotColor = when {
        connection.isChecking -> WarningAmber
        connection.isOnline -> EmeraldGreen
        else -> ErrorRed
    }

    BaseCard(
        modifier = modifier,
        level = CardLevel.Primary,
        glowColor = badgeColor,
        showAccentGlow = showAccentGlow && !isNoColor,
        cardOpacity = cardOpacity,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Top Row: [Dot] Server Name (Left) + Pencil Icon (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Animated Status Dot directly next to Title
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(18.dp)
                    ) {
                        if (connection.isOnline || connection.isChecking) {
                            // Pulsing glowing aura ring behind dot
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .scale(pulseScale)
                                    .background(
                                        dotColor.copy(alpha = pulseAlpha),
                                        CircleShape
                                    )
                            )
                        } else {
                            // Soft static red glow ring for offline state
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .background(
                                        ErrorRed.copy(alpha = 0.25f),
                                        CircleShape
                                    )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(dotColor, CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = connection.name,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor,
                        maxLines = 1
                    )
                }

                // Top Right Pencil Edit Button
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEditClick()
                        }
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = PcIcons.Edit,
                        contentDescription = "Edit Connection",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Address Subheader Row
            val addressText = if (connection.sshUser.isNotBlank()) {
                "${connection.sshUser}@${connection.hostAddress}:${connection.sshPort}"
            } else {
                "${connection.hostAddress}:${connection.sshPort}"
            }

            Text(
                text = addressText,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                color = primaryTextColor.copy(alpha = 0.85f),
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Badges Row: [Status Badge] [OS Badge (Conditional)]
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val (statusText, statusBg, statusBorder, statusFg) = when {
                    connection.isChecking -> Quadruple(
                        "Checking...",
                        WarningAmber.copy(alpha = 0.12f),
                        WarningAmber.copy(alpha = 0.4f),
                        WarningAmber
                    )
                    connection.isOnline -> Quadruple(
                        "Online, SSH ready",
                        EmeraldGreen.copy(alpha = 0.12f),
                        EmeraldGreen.copy(alpha = 0.4f),
                        EmeraldGreen
                    )
                    else -> Quadruple(
                        "Offline",
                        ErrorRed.copy(alpha = 0.12f),
                        ErrorRed.copy(alpha = 0.4f),
                        ErrorRed
                    )
                }

                Box(
                    modifier = Modifier
                        .background(statusBg, RoundedCornerShape(8.dp))
                        .border(1.dp, statusBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusFg
                    )
                }

                // OS Badge: Only rendered if connection.os is non-blank
                if (connection.os.isNotBlank()) {
                    val osLower = connection.os.lowercase()
                    val osIcon = when {
                        osLower.contains("win") -> PcIcons.Windows
                        osLower.contains("ubuntu") || osLower.contains("linux") || osLower.contains("debian") || osLower.contains("fedora") || osLower.contains("raspbian") -> PcIcons.Linux
                        osLower.contains("mac") || osLower.contains("apple") || osLower.contains("darwin") -> PcIcons.Apple
                        else -> PcIcons.Terminal
                    }

                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .border(1.dp, outlineColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = osIcon,
                                contentDescription = null,
                                tint = secondaryTextColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = connection.os,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryTextColor
                            )
                        }
                    }
                }
            }

            // Tags Row (If tags are present)
            if (connection.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    connection.tags.forEach { tag ->
                        val tagBg = if (badgeColor != null) badgeColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        val tagBorder = if (badgeColor != null) badgeColor.copy(alpha = 0.4f) else outlineColor.copy(alpha = 0.6f)

                        Box(
                            modifier = Modifier
                                .background(tagBg, RoundedCornerShape(6.dp))
                                .border(1.dp, tagBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tagTextColor
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

@Preview(name = "Compact Card Online Preview", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun ConnectionCardOnlinePreview() {
    PcControlTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ConnectionCard(
                connection = ConnectionConfig(
                    name = "My Very Long Server Name",
                    hostAddress = "crazy-gaming-pc.go.ro",
                    sshUser = "admin",
                    sshPort = 22,
                    os = "Windows 11 Pro",
                    isOnline = true,
                    tags = listOf("Home", "Workstation"),
                    accentColorHex = "#FFB000"
                ),
                onClick = {},
                onEditClick = {},
                cardOpacity = 0.6f
            )
        }
    }
}

@Preview(name = "Compact Card Offline Red Dot Preview", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun ConnectionCardOfflinePreview() {
    PcControlTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ConnectionCard(
                connection = ConnectionConfig(
                    name = "New Blank Server",
                    hostAddress = "192.168.1.150",
                    sshUser = "root",
                    sshPort = 22,
                    os = "",
                    isOnline = false,
                    tags = listOf("Server")
                ),
                onClick = {},
                onEditClick = {},
                cardOpacity = 0.5f
            )
        }
    }
}

@Preview(name = "Compact Card Checking State Preview", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun ConnectionCardCheckingPreview() {
    PcControlTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ConnectionCard(
                connection = ConnectionConfig(
                    name = "AWS Bastion Gateway",
                    hostAddress = "ec2.aws.com",
                    sshUser = "ec2-user",
                    sshPort = 22,
                    os = "Amazon Linux 2023",
                    isOnline = false,
                    isChecking = true,
                    tags = listOf("AWS", "Cloud")
                ),
                onClick = {},
                onEditClick = {}
            )
        }
    }
}

@Preview(name = "Compact Card No Color Accent Preview", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun ConnectionCardNoColorPreview() {
    PcControlTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ConnectionCard(
                connection = ConnectionConfig(
                    name = "Unaccented Linux Node",
                    hostAddress = "10.0.0.50",
                    sshUser = "admin",
                    sshPort = 22,
                    os = "Debian 12 Bookworm",
                    isOnline = true,
                    tags = listOf("Infrastructure", "NoColor"),
                    accentColorHex = "NONE"
                ),
                onClick = {},
                onEditClick = {},
                cardOpacity = 0.6f
            )
        }
    }
}
