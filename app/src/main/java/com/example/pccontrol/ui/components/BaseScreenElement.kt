package com.example.pccontrol.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.tooling.preview.Preview
import com.example.pccontrol.model.AnimatedBackgroundStyle
import com.example.pccontrol.ui.theme.PcIcons

val LocalAnimatedBackgroundEnabled = compositionLocalOf { true }
val LocalAnimatedBackgroundStyle = compositionLocalOf { AnimatedBackgroundStyle.CYBER_WARP_STREAM }

@Composable
fun BaseScreenElement(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    navigationIcon: ImageVector = PcIcons.ArrowLeft,
    navigationIconDescription: String = "Back",
    headerIcon: (@Composable () -> Unit)? = null,
    isAnimatedBackgroundEnabled: Boolean = LocalAnimatedBackgroundEnabled.current,
    animatedBackgroundStyle: AnimatedBackgroundStyle = LocalAnimatedBackgroundStyle.current,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true,
    glowColor: Color? = null,
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val onSurfaceText = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantText = MaterialTheme.colorScheme.onSurfaceVariant

    AnimatedBackground(
        modifier = modifier.fillMaxSize(),
        enabled = isAnimatedBackgroundEnabled,
        style = animatedBackgroundStyle,
        accentColor = accentColor
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            floatingActionButton = floatingActionButton
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Standardized Top Bar Glassy Header
                BaseCard(
                    modifier = Modifier.fillMaxWidth(),
                    level = CardLevel.Primary,
                    cornerRadius = 16.dp,
                    cardOpacity = cardOpacity,
                    showAccentGlow = showAccentGlow,
                    glowColor = glowColor ?: accentColor,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (onNavigateBack != null) {
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onNavigateBack()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = navigationIcon,
                                        contentDescription = navigationIconDescription,
                                        tint = onSurfaceText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            if (headerIcon != null) {
                                headerIcon()
                                Spacer(modifier = Modifier.width(10.dp))
                            }

                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = title,
                                    fontSize = if (subtitle != null) 18.sp else 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onSurfaceText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (subtitle != null) {
                                    Text(
                                        text = subtitle,
                                        fontSize = 12.sp,
                                        color = onSurfaceVariantText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            actions()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                content()
            }
        }
    }
}

@Preview(name = "BaseScreenElement Dark Header", showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun BaseScreenElementPreview() {
    com.example.pccontrol.ui.theme.PcControlTheme {
        BaseScreenElement(
            title = "PC Control",
            subtitle = "SSH & Remote Connection Manager",
            cardOpacity = 0.9f,
            showAccentGlow = true,
            actions = {
                IconButton(
                    onClick = {},
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = PcIcons.Sliders,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        ) {
            Text("Screen Body Content", color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(16.dp))
        }
    }
}
