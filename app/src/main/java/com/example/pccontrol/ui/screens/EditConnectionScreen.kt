package com.example.pccontrol.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.pccontrol.network.ConnectionHealthChecker
import com.example.pccontrol.repository.ConnectionRepository
import com.example.pccontrol.viewmodel.ConnectionFormViewModel

@Composable
fun EditConnectionScreen(
    connectionId: String,
    viewModel: ConnectionFormViewModel,
    repository: ConnectionRepository,
    onNavigateBack: () -> Unit,
    healthChecker: ConnectionHealthChecker? = null,
    modifier: Modifier = Modifier,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(connectionId) {
        viewModel.loadForEdit(connectionId, repository)
    }

    ConnectionFormScreenContent(
        title = "Edit Connection",
        actionButtonText = "Done",
        uiState = uiState,
        repository = repository,
        viewModel = viewModel,
        onNavigateBack = onNavigateBack,
        healthChecker = healthChecker,
        cardOpacity = cardOpacity,
        showAccentGlow = showAccentGlow,
        modifier = modifier
    )
}
