package com.example.pccontrol.ui.screens

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.pccontrol.ui.components.BaseScreenElement
import com.example.pccontrol.ui.components.ConnectionCard
import com.example.pccontrol.ui.components.FormTextField
import com.example.pccontrol.ui.theme.PcIcons
import com.example.pccontrol.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onNavigateToSettings: () -> Unit = {},
    onNavigateToControl: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val connections by viewModel.filteredConnections.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val pullToRefreshState = rememberPullToRefreshState()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    var draggedItemId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val itemThresholdPx = with(density) { 60.dp.toPx() }

    BaseScreenElement(
        title = "PC Control",
        subtitle = "SSH & Remote Connection Manager",
        modifier = modifier,
        cardOpacity = cardOpacity,
        showAccentGlow = showAccentGlow,
        actions = {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onNavigateToSettings()
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = PcIcons.Sliders,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onNavigateToAdd()
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = PcIcons.ComputerAdd,
                    contentDescription = "Add Connection",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    ) {
        // Search Bar: Centered search field below the top bar
        FormTextField(
            value = searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            placeholder = "Search by name, host, user, or tag...",
            leadingIcon = PcIcons.Search,
            trailingIcon = if (searchQuery.isNotEmpty()) PcIcons.Clear else null,
            onTrailingIconClick = { viewModel.onSearchQueryChange("") },
            cardOpacity = cardOpacity,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Connection List with PullToRefresh Box
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = viewModel::onPullToRefresh,
            state = pullToRefreshState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullToRefreshState,
                    isRefreshing = isRefreshing,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
            if (connections.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = PcIcons.Computer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isBlank()) "No connections added yet" else "No matching connections found",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (searchQuery.isBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the + button to create a new SSH connection",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    itemsIndexed(
                        items = connections,
                        key = { _, item -> item.id }
                    ) { _, connection ->
                        val isDraggingThis = draggedItemId == connection.id

                        ConnectionCard(
                            connection = connection,
                            cardOpacity = cardOpacity,
                            showAccentGlow = showAccentGlow,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNavigateToControl(connection.id)
                            },
                            onEditClick = {
                                onNavigateToEdit(connection.id)
                            },
                            modifier = Modifier
                                .zIndex(if (isDraggingThis) 2f else 1f)
                                .graphicsLayer {
                                    translationY = if (isDraggingThis) dragOffsetY else 0f
                                }
                                .pointerInput(connection.id) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            draggedItemId = connection.id
                                            dragOffsetY = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val currentActiveId = draggedItemId ?: return@detectDragGesturesAfterLongPress
                                            val currentIdx = connections.indexOfFirst { it.id == currentActiveId }
                                            if (currentIdx == -1) return@detectDragGesturesAfterLongPress

                                            val minOffsetY = -currentIdx * itemThresholdPx
                                            val maxOffsetY = (connections.size - 1 - currentIdx) * itemThresholdPx
                                            val newOffsetY = dragOffsetY + dragAmount.y
                                            dragOffsetY = newOffsetY.coerceIn(minOffsetY, maxOffsetY)

                                            if (dragOffsetY >= itemThresholdPx && currentIdx < connections.size - 1) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.onReorder(currentIdx, currentIdx + 1)
                                                dragOffsetY -= itemThresholdPx
                                            } else if (dragOffsetY <= -itemThresholdPx && currentIdx > 0) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.onReorder(currentIdx, currentIdx - 1)
                                                dragOffsetY += itemThresholdPx
                                            }
                                        },
                                        onDragEnd = {
                                            draggedItemId = null
                                            dragOffsetY = 0f
                                        },
                                        onDragCancel = {
                                            draggedItemId = null
                                            dragOffsetY = 0f
                                        }
                                    )
                                }
                        )
                    }
                }
            }
        }
    }
}
