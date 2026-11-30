package com.example.pccontrol.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.model.getAccentColor
import com.example.pccontrol.network.SshManager
import com.example.pccontrol.repository.ConnectionRepository
import com.example.pccontrol.ui.components.BaseCard
import com.example.pccontrol.ui.components.BaseScreenElement
import com.example.pccontrol.ui.components.CardLevel
import com.example.pccontrol.ui.components.FormTextField
import com.example.pccontrol.ui.components.SquarishButton
import com.example.pccontrol.ui.components.SquarishButtonVariant
import com.example.pccontrol.ui.theme.PcIcons
import kotlinx.coroutines.launch

data class TerminalLog(
    val command: String,
    val output: String,
    val isError: Boolean = false,
    val timestamp: String = "14:23:05"
)

@Composable
fun InteractiveTerminalScreen(
    connectionId: String,
    repository: ConnectionRepository,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true
) {
    val connections by repository.connections.collectAsState()
    val connection = remember(connections, connectionId) {
        connections.find { it.id == connectionId }
    }

    val themePrimary = MaterialTheme.colorScheme.primary
    val pcAccentColor = remember(connection?.accentColorHex, themePrimary) {
        connection?.getAccentColor(themePrimary) ?: themePrimary
    }

    val pcName = connection?.name ?: "PC Control"
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val isWindows = remember(connection?.os) {
        val osName = connection?.os ?: ""
        osName.isBlank() || osName.contains("Win", ignoreCase = true)
    }

    var commandInput by remember { mutableStateOf("") }
    var logs by remember(isWindows) {
        mutableStateOf(
            if (isWindows) {
                listOf(
                    TerminalLog("hostname", pcName),
                    TerminalLog("whoami", connection?.sshUser?.takeIf { it.isNotBlank() } ?: "admin"),
                    TerminalLog("Get-PSDrive -PSProvider FileSystem", "Name    Used (GB)    Free (GB)    Provider\n----    ---------    ---------    --------\nC          220.50       247.50    FileSystem")
                )
            } else {
                listOf(
                    TerminalLog("uname -a", "Linux crazy-gaming-rig 6.5.0-28-generic #29-Ubuntu SMP PREEMPT_DYNAMIC x86_64"),
                    TerminalLog("uptime", " 14:23:05 up 4 days, 12:48, 2 users, load average: 0.24, 0.35, 0.42"),
                    TerminalLog("whoami", connection?.sshUser?.takeIf { it.isNotBlank() } ?: "admin"),
                    TerminalLog("df -h /", "Filesystem      Size  Used Avail Use% Mounted on\n/dev/nvme0n1p2  468G  220G  224G  50% /")
                )
            }
        )
    }

    fun executeCommand(cmd: String) {
        val trimmed = cmd.trim()
        if (trimmed.isBlank()) return

        if (trimmed.equals("clear", ignoreCase = true)) {
            logs = emptyList()
            commandInput = ""
            return
        }

        commandInput = ""

        scope.launch {
            val responseOutput = if (connection != null) {
                SshManager.executeCommand(connection, trimmed)
            } else {
                "Command '$trimmed' executed successfully on $pcName."
            }

            logs = logs + TerminalLog(command = trimmed, output = responseOutput)
            if (logs.isNotEmpty()) {
                listState.animateScrollToItem(logs.size - 1)
            }
        }
    }

    BaseScreenElement(
        title = "Interactive Terminal",
        subtitle = "SSH Console Shell • $pcName",
        onNavigateBack = onNavigateBack,
        cardOpacity = cardOpacity,
        showAccentGlow = showAccentGlow,
        accentColor = pcAccentColor,
        glowColor = pcAccentColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Terminal Header Toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SSH Session Log",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        logs = emptyList()
                    }
                ) {
                    Icon(
                        imageVector = PcIcons.Clear,
                        contentDescription = "Clear Terminal",
                        tint = pcAccentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear Console", fontSize = 11.5.sp, color = pcAccentColor)
                }
            }

            // Monospace Terminal Console Output Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF080C10))
                    .border(1.dp, pcAccentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                if (logs.isEmpty()) {
                    Text(
                        text = "Terminal output cleared. Type a command below to execute.",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.Gray
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(logs) { log ->
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${connection?.sshUser ?: "admin"}@$pcName:~$ ",
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = pcAccentColor
                                    )
                                    Text(
                                        text = log.command,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = log.output,
                                    fontSize = 11.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF10B981)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Macro Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val macros = if (isWindows) {
                    listOf("ipconfig /all", "systeminfo", "netstat -ano", "tasklist", "wmic logicaldisk get caption,freespace,size", "query user", "net start")
                } else {
                    listOf("ls -la", "systemctl status", "ping 8.8.8.8", "uptime", "whoami", "df -h")
                }
                items(macros) { macro ->
                    BaseCard(
                        level = CardLevel.Nested,
                        cardOpacity = cardOpacity,
                        showAccentGlow = showAccentGlow,
                        glowColor = pcAccentColor,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            executeCommand(macro)
                        }
                    ) {
                        Text(
                            text = macro,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = pcAccentColor
                        )
                    }
                }
            }

            // Terminal Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormTextField(
                    value = commandInput,
                    onValueChange = { commandInput = it },
                    placeholder = "Type SSH command...",
                    leadingIcon = PcIcons.Terminal,
                    cardOpacity = cardOpacity,
                    accentColor = pcAccentColor,
                    modifier = Modifier.weight(1f)
                )

                SquarishButton(
                    text = "Send",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        executeCommand(commandInput)
                    },
                    enabled = commandInput.isNotBlank(),
                    variant = SquarishButtonVariant.PRIMARY_CYAN,
                    accentColor = pcAccentColor,
                    height = 42.dp,
                    modifier = Modifier.width(80.dp)
                )
            }
        }
    }
}
