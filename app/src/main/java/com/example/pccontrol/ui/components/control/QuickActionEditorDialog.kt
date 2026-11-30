package com.example.pccontrol.ui.components.control

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.model.control.QuickActionConfig
import com.example.pccontrol.ui.components.FormTextField
import com.example.pccontrol.ui.theme.PcIcons

object ControlIconMapper {
    val icons: Map<String, ImageVector> = mapOf(
        "Power" to PcIcons.Power,
        "Refresh" to PcIcons.Refresh,
        "Calculator" to PcIcons.Calculator,
        "Calc" to PcIcons.Calculator,
        "Lock" to PcIcons.Lock,
        "Terminal" to PcIcons.Terminal,
        "FolderOpen" to PcIcons.FolderOpen,
        "Bolt" to PcIcons.Bolt,
        "Computer" to PcIcons.Computer,
        "Cpu" to PcIcons.Cpu,
        "Wifi" to PcIcons.Wifi,
        "Settings" to PcIcons.Settings,
        "Key" to PcIcons.Key,
        "Tag" to PcIcons.Tag,
        "Speed" to PcIcons.Speed,
        "Sparkles" to PcIcons.Sparkles,
        "User" to PcIcons.User,
        "Document" to PcIcons.Document
    )

    fun getIcon(name: String): ImageVector {
        return icons[name] ?: PcIcons.Power
    }
}

@Composable
fun QuickActionEditorDialog(
    initialAction: QuickActionConfig?,
    onDismiss: () -> Unit,
    onSave: (label: String, command: String, iconName: String, colorHex: String, requireConfirmation: Boolean) -> Unit
) {
    var label by remember { mutableStateOf(initialAction?.label ?: "") }
    var command by remember { mutableStateOf(initialAction?.command ?: "") }
    var selectedIconName by remember { mutableStateOf(initialAction?.iconName ?: "Power") }
    var selectedColorHex by remember { mutableStateOf(initialAction?.colorHex ?: "#EF4444") }
    var requireConfirmation by remember { mutableStateOf(initialAction?.requireConfirmation ?: true) }

    val presetColors = listOf(
        "#EF4444", // Red
        "#F59E0B", // Amber
        "#10B981", // Emerald
        "#06B6D4", // Cyan
        "#00F0FF", // Bright Cyan
        "#A855F7", // Purple
        "#EC4899", // Pink
        "#FFFFFF"  // White
    )

    val isSaveEnabled = label.isNotBlank() && command.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialAction != null) "Edit Quick Action" else "New Quick Action",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(text = "Action Label *", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    FormTextField(
                        value = label,
                        onValueChange = { label = it },
                        placeholder = "e.g. Restart Docker",
                        leadingIcon = PcIcons.Edit
                    )
                }

                Column {
                    Text(text = "SSH Command *", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    FormTextField(
                        value = command,
                        onValueChange = { command = it },
                        placeholder = "e.g. systemctl restart docker",
                        leadingIcon = PcIcons.Terminal
                    )
                }

                Column {
                    Text(text = "Icon Symbol", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ControlIconMapper.icons.keys.take(5).forEach { iconName ->
                            val isSelected = iconName == selectedIconName
                            val iconVec = ControlIconMapper.getIcon(iconName)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedIconName = iconName },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconVec,
                                    contentDescription = iconName,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ControlIconMapper.icons.keys.drop(5).take(5).forEach { iconName ->
                            val isSelected = iconName == selectedIconName
                            val iconVec = ControlIconMapper.getIcon(iconName)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedIconName = iconName },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconVec,
                                    contentDescription = iconName,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Column {
                    Text(text = "Accent Color", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presetColors.forEach { hex ->
                            val isSelected = hex.equals(selectedColorHex, ignoreCase = true)
                            val parsedColor = try {
                                Color(android.graphics.Color.parseColor(hex))
                            } catch (e: Exception) {
                                MaterialTheme.colorScheme.primary
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(parsedColor)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorHex = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = PcIcons.Check,
                                        contentDescription = "Selected",
                                        tint = Color.Black,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Confirmation Prompt", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Ask confirmation before running command",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = requireConfirmation,
                        onCheckedChange = { requireConfirmation = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = isSaveEnabled,
                onClick = {
                    if (isSaveEnabled) {
                        onSave(label.trim(), command.trim(), selectedIconName, selectedColorHex, requireConfirmation)
                    }
                }
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
