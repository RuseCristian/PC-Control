package com.example.pccontrol.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.ui.theme.PcIcons
import com.example.pccontrol.viewmodel.FormTab

@Composable
fun FormTabBar(
    selectedTab: FormTab,
    onTabSelect: (FormTab) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    cardOpacity: Float = 1.0f,
) {
    val onSurfaceText = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantText = MaterialTheme.colorScheme.onSurfaceVariant

    BaseCard(
        modifier = modifier.fillMaxWidth(),
        level = CardLevel.Nested,
        cardOpacity = cardOpacity,
        contentPadding = PaddingValues(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FormTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val icon = when (tab) {
                    FormTab.GENERAL -> PcIcons.Computer
                    FormTab.AUTH -> PcIcons.Lock
                    FormTab.ADVANCED -> PcIcons.Sliders
                }

                BaseCard(
                    modifier = Modifier.weight(1f),
                    level = CardLevel.Nested,
                    selected = isSelected,
                    glowColor = accentColor,
                    cardOpacity = cardOpacity,
                    contentPadding = PaddingValues(vertical = 10.dp),
                    onClick = { onTabSelect(tab) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) accentColor else onSurfaceVariantText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tab.title.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) onSurfaceText else onSurfaceVariantText
                        )
                    }
                }
            }
        }
    }
}
