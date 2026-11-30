package com.example.pccontrol.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.model.control.ControlSectionType
import com.example.pccontrol.network.ConnectionHealthChecker
import com.example.pccontrol.network.MediaAction
import com.example.pccontrol.repository.ConnectionRepository
import com.example.pccontrol.repository.ControlLayoutRepository
import com.example.pccontrol.ui.components.BaseScreenElement
import com.example.pccontrol.ui.components.SquarishButton
import com.example.pccontrol.ui.components.SquarishButtonVariant
import com.example.pccontrol.ui.components.StatusBadge
import com.example.pccontrol.ui.components.StatusType
import com.example.pccontrol.ui.components.control.AddSectionDialog
import com.example.pccontrol.ui.components.control.ControlIconMapper
import com.example.pccontrol.ui.components.control.QuickActionEditorDialog
import com.example.pccontrol.ui.theme.ErrorRed
import com.example.pccontrol.ui.theme.PcControlTheme
import com.example.pccontrol.ui.theme.PcIcons
import com.example.pccontrol.viewmodel.ControlScreenViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlScreen(
    connectionId: String,
    repository: ConnectionRepository,
    healthChecker: ConnectionHealthChecker? = null,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToFileBrowser: (String) -> Unit = {},
    onNavigateToProcessViewer: (String) -> Unit = {},
    onNavigateToInteractiveTerminal: (String) -> Unit = {},
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true,
    layoutRepository: ControlLayoutRepository? = null,
    controlViewModel: ControlScreenViewModel = viewModel()
) {
    val context = LocalContext.current.applicationContext
    val effectiveLayoutRepository = remember(layoutRepository, context) {
        layoutRepository ?: ControlLayoutRepository(context)
    }

    val connections by repository.connections.collectAsState()
    val connection = remember(connections, connectionId) {
        connections.find { it.id == connectionId }
    }

    LaunchedEffect(connectionId, connection) {
        controlViewModel.initPc(connectionId, effectiveLayoutRepository)
        controlViewModel.startAudioStatePolling(connection)
        controlViewModel.startLiveMetricsPolling(connection)
    }

    DisposableEffect(connectionId) {
        onDispose {
            controlViewModel.stopAudioStatePolling()
            controlViewModel.stopLiveMetricsPolling()
        }
    }

    val uiState by controlViewModel.uiState.collectAsState()
    val pcName = connection?.name ?: "PC Control"

    ControlScreenContent(
        title = pcName,
        connection = connection,
        uiState = uiState,
        controlViewModel = controlViewModel,
        healthChecker = healthChecker,
        onNavigateBack = onNavigateBack,
        onNavigateToFileBrowser = onNavigateToFileBrowser,
        onNavigateToProcessViewer = onNavigateToProcessViewer,
        onNavigateToInteractiveTerminal = onNavigateToInteractiveTerminal,
        cardOpacity = cardOpacity,
        showAccentGlow = showAccentGlow,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlScreenContent(
    title: String,
    connection: ConnectionConfig?,
    uiState: com.example.pccontrol.viewmodel.ControlScreenUiState = com.example.pccontrol.viewmodel.ControlScreenUiState(),
    controlViewModel: ControlScreenViewModel? = null,
    healthChecker: ConnectionHealthChecker? = null,
    onNavigateBack: () -> Unit,
    onNavigateToFileBrowser: (String) -> Unit = {},
    onNavigateToProcessViewer: (String) -> Unit = {},
    onNavigateToInteractiveTerminal: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.executedActionNotice) {
        val notice = uiState.executedActionNotice
        if (!notice.isNullOrBlank()) {
            Toast.makeText(context, notice, Toast.LENGTH_SHORT).show()
            controlViewModel?.clearNotice()
        }
    }

    val surfaceBg = MaterialTheme.colorScheme.surface.copy(alpha = cardOpacity)

    val themePrimary = MaterialTheme.colorScheme.primary
    val connectionAccentColor = remember(connection?.accentColorHex, themePrimary) {
        val hex = connection?.accentColorHex
        if (hex.isNullOrBlank() || hex.equals("NONE", ignoreCase = true)) {
            null
        } else if (hex.equals("THEME", ignoreCase = true)) {
            themePrimary
        } else {
            try {
                Color(android.graphics.Color.parseColor(hex))
            } catch (e: Exception) {
                themePrimary
            }
        }
    }

    val accentColor = connectionAccentColor ?: MaterialTheme.colorScheme.primary

    // Dialogs
    if (uiState.isAddSectionDialogOpen && controlViewModel != null) {
        val usedTypes = uiState.config.sections.map { it.type }.toSet()
        val availableTypes = ControlSectionType.entries.filterNot { usedTypes.contains(it) }
        AddSectionDialog(
            availableSections = availableTypes,
            onDismiss = { controlViewModel.closeAddSectionDialog() },
            onAddSection = { sectionType -> controlViewModel.addSection(sectionType) }
        )
    }

    if (uiState.isQuickActionDialogOpen && controlViewModel != null) {
        QuickActionEditorDialog(
            initialAction = uiState.editingQuickAction,
            onDismiss = { controlViewModel.closeQuickActionDialog() },
            onSave = { label, command, iconName, colorHex, requireConfirmation ->
                controlViewModel.saveQuickAction(label, command, iconName, colorHex, requireConfirmation)
            }
        )
    }

    if (uiState.confirmingQuickAction != null && controlViewModel != null) {
        val actionToConfirm = uiState.confirmingQuickAction
        AlertDialog(
            onDismissRequest = { controlViewModel.dismissConfirmationDialog() },
            title = {
                Text(text = "Run '${actionToConfirm.label}'?", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Are you sure you want to execute this command on $title?",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = actionToConfirm.command,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        controlViewModel.confirmAndExecuteQuickAction(connection)
                    }
                ) {
                    Text("Run Command", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        controlViewModel.dismissConfirmationDialog()
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    BaseScreenElement(
        title = title,
        subtitle = if (uiState.isCustomizeMode) "Customize Layout & Actions Mode" else null,
        onNavigateBack = onNavigateBack,
        headerIcon = {
            Icon(
                imageVector = PcIcons.Computer,
                contentDescription = "Desktop",
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        },
        cardOpacity = cardOpacity,
        showAccentGlow = showAccentGlow,
        accentColor = accentColor,
        modifier = modifier,
        actions = {
            StatusBadge(
                status = if (connection?.isOnline == true) StatusType.ONLINE else StatusType.OFFLINE
            )
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    controlViewModel?.toggleCustomizeMode()
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = PcIcons.Sliders,
                    contentDescription = "Customize Layout",
                    tint = if (uiState.isCustomizeMode) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    ) {
        val pullToRefreshState = rememberPullToRefreshState()

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = {
                controlViewModel?.onPullToRefresh(healthChecker)
            },
            state = pullToRefreshState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullToRefreshState,
                    isRefreshing = uiState.isRefreshing,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    color = accentColor,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                val visibleSections = uiState.config.sections
                    .filter { it.isVisible }
                    .sortedBy { it.displayOrder }

            visibleSections.forEachIndexed { index, sectionConfig ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Section Header with Customize Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectionConfig.type.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (uiState.isCustomizeMode && controlViewModel != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (index > 0) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            controlViewModel.moveSectionUp(index)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = PcIcons.ArrowUp,
                                            contentDescription = "Move Up",
                                            tint = accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                if (index < visibleSections.size - 1) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            controlViewModel.moveSectionDown(index)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = PcIcons.ArrowDown,
                                            contentDescription = "Move Down",
                                            tint = accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        controlViewModel.removeSection(sectionConfig.type)
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = PcIcons.Trash,
                                        contentDescription = "Remove Section",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Section Content Body
                    when (sectionConfig.type) {
                        ControlSectionType.CONNECTION_INFO -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(surfaceBg)
                                    .border(
                                        1.dp,
                                        if (showAccentGlow) accentColor.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(14.dp)
                            ) {
                                Column {
                                    val descriptionText = connection?.description?.takeIf { it.isNotBlank() }
                                        ?: "Primary gaming rig and workstation."
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = PcIcons.Info,
                                            contentDescription = "Info",
                                            tint = accentColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = descriptionText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    val mutedIconTint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    val tealHighlight = Color(0xFF06B6D4)

                                    val userText = connection?.sshUser?.takeIf { it.isNotBlank() } ?: "admin"
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = PcIcons.User,
                                            contentDescription = "User",
                                            tint = mutedIconTint,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "User: ", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = userText, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    val host = connection?.hostAddress?.takeIf { it.isNotBlank() } ?: "crazy-gaming-pc.go.ro"
                                    val port = connection?.sshPort ?: 22
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = PcIcons.Wifi,
                                            contentDescription = "Public IP",
                                            tint = mutedIconTint,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Public IP: ", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = "$host:$port", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = tealHighlight)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    val localIpText = connection?.localAddress?.takeIf { it.isNotBlank() } ?: "192.168.1.133"
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = PcIcons.Lan,
                                            contentDescription = "Local IP",
                                            tint = mutedIconTint,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Local IP: ", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = localIpText, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    val macText = connection?.macAddress?.takeIf { it.isNotBlank() } ?: "A4:83:E7:01:2C:90"
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = PcIcons.Tag,
                                            contentDescription = "MAC",
                                            tint = mutedIconTint,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "MAC: ", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = macText, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }

                        ControlSectionType.QUICK_ACTIONS -> {
                            val sortedActions = uiState.config.quickActions.sortedBy { it.displayOrder }

                            if (uiState.isCustomizeMode && controlViewModel != null) {
                                SquarishButton(
                                    text = "Add Quick Action",
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        controlViewModel.openCreateQuickActionDialog()
                                    },
                                    icon = PcIcons.Plus,
                                    variant = SquarishButtonVariant.PRIMARY_CYAN,
                                    accentColor = accentColor,
                                    height = 36.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            if (sortedActions.isEmpty()) {
                                Text(
                                    text = "No Quick Actions configured. Tap 'Add Quick Action' to create one.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                sortedActions.chunked(3).forEach { actionRow ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        actionRow.forEach { act ->
                                            val parsedColor = try {
                                                Color(android.graphics.Color.parseColor(act.colorHex))
                                            } catch (e: Exception) {
                                                accentColor
                                            }

                                            Box(modifier = Modifier.weight(1f)) {
                                                ControlActionButton(
                                                    icon = ControlIconMapper.getIcon(act.iconName),
                                                    label = act.label,
                                                    color = parsedColor,
                                                    cardOpacity = cardOpacity,
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        if (uiState.isCustomizeMode && controlViewModel != null) {
                                                            controlViewModel.openEditQuickActionDialog(act)
                                                        } else if (controlViewModel != null) {
                                                            controlViewModel.onQuickActionClick(act, connection)
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                )

                                                if (uiState.isCustomizeMode && controlViewModel != null) {
                                                    Row(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(4.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(22.dp)
                                                                .clip(CircleShape)
                                                                .background(ErrorRed)
                                                                .clickable {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    controlViewModel.deleteQuickAction(act.id)
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = PcIcons.Trash,
                                                                contentDescription = "Delete",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (actionRow.size < 3) {
                                            repeat(3 - actionRow.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ControlSectionType.MEDIA_CONTROL -> {
                            var isPlaying by remember { mutableStateOf(true) }
                            var isMuted by remember { mutableStateOf(false) }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(surfaceBg)
                                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                // Playback & Volume Action Buttons Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            controlViewModel?.sendMediaAction(connection, MediaAction.PREVIOUS)
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = PcIcons.SkipPrevious,
                                            contentDescription = "Previous Track",
                                            tint = accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(accentColor)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                isPlaying = !isPlaying
                                                controlViewModel?.sendMediaAction(connection, MediaAction.PLAY_PAUSE)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) PcIcons.Pause else PcIcons.Play,
                                            contentDescription = if (isPlaying) "Pause" else "Play",
                                            tint = Color.Black,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            controlViewModel?.sendMediaAction(connection, MediaAction.NEXT)
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = PcIcons.SkipNext,
                                            contentDescription = "Next Track",
                                            tint = accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            isMuted = !isMuted
                                            controlViewModel?.sendMediaAction(connection, MediaAction.MUTE_TOGGLE)
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMuted) PcIcons.VolumeMute else PcIcons.VolumeHigh,
                                            contentDescription = "Mute Toggle",
                                            tint = if (isMuted) ErrorRed else accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            controlViewModel?.sendMediaAction(connection, MediaAction.VOLUME_DOWN)
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = PcIcons.Minus,
                                            contentDescription = "Volume Down (-3%)",
                                            tint = accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            controlViewModel?.sendMediaAction(connection, MediaAction.VOLUME_UP)
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = PcIcons.Plus,
                                            contentDescription = "Volume Up (+3%)",
                                            tint = accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        ControlSectionType.POWER_TOYS -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ControlActionButton(
                                    icon = PcIcons.FolderOpen,
                                    label = "Files",
                                    color = Color(0xFF06B6D4),
                                    cardOpacity = cardOpacity,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onNavigateToFileBrowser(connection?.id ?: "")
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                ControlActionButton(
                                    icon = PcIcons.Cpu,
                                    label = "Tasks",
                                    color = Color(0xFFEF4444),
                                    cardOpacity = cardOpacity,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onNavigateToProcessViewer(connection?.id ?: "")
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                ControlActionButton(
                                    icon = PcIcons.Terminal,
                                    label = "Terminal",
                                    color = Color(0xFFA855F7),
                                    cardOpacity = cardOpacity,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onNavigateToInteractiveTerminal(connection?.id ?: "")
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        ControlSectionType.LIVE_METRICS -> {
                            val liveMetricsState = controlViewModel?.liveMetrics?.collectAsState()
                            val liveMetrics = liveMetricsState?.value ?: com.example.pccontrol.network.LiveMetrics()

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(surfaceBg)
                                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                    .padding(vertical = 16.dp, horizontal = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    CircularMetricIndicator(
                                        label = "CPU Load",
                                        valueText = "${liveMetrics.cpuUsage.toInt()}%",
                                        progress = liveMetrics.cpuUsage / 100f,
                                        color = accentColor,
                                        icon = PcIcons.Cpu,
                                        modifier = Modifier.weight(1f)
                                    )

                                    CircularMetricIndicator(
                                        label = "RAM Usage",
                                        valueText = "${liveMetrics.ramUsage.toInt()}%",
                                        progress = liveMetrics.ramUsage / 100f,
                                        color = Color(0xFF10B981),
                                        icon = PcIcons.Memory,
                                        subText = liveMetrics.ramText.takeIf { it.isNotBlank() },
                                        modifier = Modifier.weight(1f)
                                    )

                                    CircularMetricIndicator(
                                        label = "GPU Usage",
                                        valueText = "${liveMetrics.gpuUsage.toInt()}%",
                                        progress = liveMetrics.gpuUsage / 100f,
                                        color = Color(0xFF8B5CF6),
                                        icon = PcIcons.Gpu,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.isCustomizeMode && controlViewModel != null) {
                Spacer(modifier = Modifier.height(8.dp))
                SquarishButton(
                    text = "Add Section to Control Screen",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        controlViewModel.openAddSectionDialog()
                    },
                    icon = PcIcons.Plus,
                    variant = SquarishButtonVariant.SECONDARY_DARK,
                    accentColor = accentColor,
                    height = 42.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
}

@Composable
fun ControlActionButton(
    icon: ImageVector,
    label: String,
    color: Color,
    cardOpacity: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = cardOpacity))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun CircularMetricIndicator(
    label: String,
    valueText: String,
    progress: Float,
    color: Color,
    icon: ImageVector,
    subText: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(70.dp)
        ) {
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            val strokeWidth = 6.5.dp

            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = strokeWidth.toPx()
                val diameter = size.minDimension - strokePx
                val topLeft = androidx.compose.ui.geometry.Offset(strokePx / 2, strokePx / 2)
                val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)

                // Track Arc
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokePx, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )

                // Progress Arc
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = (progress.coerceIn(0f, 1f) * 360f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokePx, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )
            }

            Text(
                text = valueText,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier.height(14.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            if (subText != null) {
                Text(
                    text = subText,
                    fontSize = 9.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Control Screen Preview", showBackground = true, backgroundColor = 0xFF101010, widthDp = 412, heightDp = 915)
@Composable
fun ControlScreenPreview() {
    val sampleConnection = ConnectionConfig(
        id = "1",
        name = "Home Pc",
        hostAddress = "crazy-gaming-pc.go.ro",
        localAddress = "192.168.1.133",
        sshPort = 22,
        sshUser = "admin",
        description = "Primary gaming rig and workstation.",
        isOnline = true
    )

    PcControlTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ControlScreenContent(
                title = sampleConnection.name,
                connection = sampleConnection,
                onNavigateBack = {}
            )
        }
    }
}
