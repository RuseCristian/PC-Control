package com.example.pccontrol.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.pccontrol.ui.theme.ErrorRed
import com.example.pccontrol.ui.theme.PcIcons
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ProcessItem(
    val pid: Int,
    val name: String,
    val cpuPercent: Float,
    val memoryMb: Int,
    val user: String = "SYSTEM"
)

@Composable
fun ProcessViewerScreen(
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

    var isInitialLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSort by remember { mutableStateOf("CPU") }
    var killingProcess by remember { mutableStateOf<ProcessItem?>(null) }
    var processList by remember { mutableStateOf<List<ProcessItem>>(emptyList()) }

    LaunchedEffect(selectedSort) {
        listState.scrollToItem(0)
    }

    LaunchedEffect(searchQuery) {
        if (searchQuery.isEmpty()) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(connection) {
        if (connection != null) {
            while (isActive) {
                val polled = SshManager.getProcessList(connection)
                android.util.Log.d("ProcessViewer", "Polled ${polled.size} real running processes from ${connection.name}")
                processList = polled
                isInitialLoading = false
                delay(5000L)
            }
        } else {
            isInitialLoading = false
        }
    }

    val filteredProcesses = remember(processList, searchQuery, selectedSort) {
        val filtered = if (searchQuery.isBlank()) {
            processList
        } else {
            processList.filter {
                it.name.contains(searchQuery, ignoreCase = true) || it.pid.toString().contains(searchQuery)
            }
        }
        when (selectedSort) {
            "CPU" -> filtered.sortedByDescending { it.cpuPercent }
            "Memory" -> filtered.sortedByDescending { it.memoryMb }
            "Name" -> filtered.sortedBy { it.name.lowercase() }
            "PID" -> filtered.sortedBy { it.pid }
            else -> filtered.sortedBy { it.pid }
        }
    }

    if (killingProcess != null) {
        val proc = killingProcess!!
        AlertDialog(
            onDismissRequest = { killingProcess = null },
            title = {
                Text(text = "Kill Process '${proc.name}'?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Are you sure you want to terminate '${proc.name}' (PID ${proc.pid}) on $pcName?",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val targetProc = proc
                        killingProcess = null
                        scope.launch {
                            if (connection != null) {
                                SshManager.killProcess(connection, targetProc.pid)
                                processList = SshManager.getProcessList(connection)
                            } else {
                                processList = processList.filterNot { it.pid == targetProc.pid }
                            }
                        }
                    }
                ) {
                    Text("Kill Task", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        killingProcess = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    BaseScreenElement(
        title = "Process Viewer & Killer",
        subtitle = "Live Task Manager • $pcName",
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
            // Stats Bar
            BaseCard(
                modifier = Modifier.fillMaxWidth(),
                level = CardLevel.Primary,
                cardOpacity = cardOpacity,
                showAccentGlow = showAccentGlow,
                glowColor = pcAccentColor,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "${processList.size}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = pcAccentColor)
                        Text(text = "Processes", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(modifier = Modifier.height(24.dp).width(1.dp).background(MaterialTheme.colorScheme.outline))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val totalCpu = processList.sumOf { it.cpuPercent.toDouble() }.coerceAtMost(100.0)
                        Text(text = "%.1f%%".format(totalCpu), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF59E0B))
                        Text(text = "Total CPU", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(modifier = Modifier.height(24.dp).width(1.dp).background(MaterialTheme.colorScheme.outline))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val totalRamMb = processList.sumOf { it.memoryMb }
                        val ramText = if (totalRamMb >= 1024) "%.1f GB".format(totalRamMb / 1024.0) else "$totalRamMb MB"
                        Text(text = ramText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                        Text(text = "Total RAM", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Search Bar
            FormTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search process name or PID...",
                leadingIcon = PcIcons.Search,
                trailingIcon = if (searchQuery.isNotEmpty()) PcIcons.Clear else null,
                onTrailingIconClick = { searchQuery = "" },
                cardOpacity = cardOpacity,
                accentColor = pcAccentColor,
                modifier = Modifier.fillMaxWidth()
            )

            // Sorting Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("CPU", "Memory", "Name", "PID").forEach { sortOpt ->
                    val isSelected = sortOpt == selectedSort
                    BaseCard(
                        modifier = Modifier.weight(1f),
                        level = CardLevel.Nested,
                        selected = isSelected,
                        cardOpacity = cardOpacity,
                        showAccentGlow = showAccentGlow,
                        glowColor = pcAccentColor,
                        contentPadding = PaddingValues(vertical = 8.dp),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedSort = sortOpt
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = sortOpt,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) pcAccentColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Process List or Loading / Empty State
            if (isInitialLoading) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = pcAccentColor,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "Loading process list from $pcName...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (filteredProcesses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "No processes match '$searchQuery'" else "No running processes found.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(filteredProcesses, key = { "${it.pid}_${it.name}" }) { proc ->
                        BaseCard(
                            modifier = Modifier.fillMaxWidth(),
                            level = CardLevel.Primary,
                            cardOpacity = cardOpacity,
                            showAccentGlow = showAccentGlow,
                            glowColor = pcAccentColor,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = proc.name,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "PID ${proc.pid}",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "CPU: %.1f%%".format(proc.cpuPercent),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF59E0B)
                                        )
                                        Text(
                                            text = "RAM: ${proc.memoryMb} MB",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF10B981)
                                        )
                                        Text(
                                            text = "User: ${proc.user}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    LinearProgressIndicator(
                                        progress = { (proc.cpuPercent / 100f).coerceIn(0.05f, 1.0f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                        color = if (proc.cpuPercent > 30f) ErrorRed else pcAccentColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        killingProcess = proc
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ErrorRed.copy(alpha = 0.15f))
                                ) {
                                    Icon(
                                        imageVector = PcIcons.Clear,
                                        contentDescription = "Kill Task",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
