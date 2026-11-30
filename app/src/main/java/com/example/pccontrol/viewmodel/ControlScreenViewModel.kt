package com.example.pccontrol.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.model.control.ControlScreenConfig
import com.example.pccontrol.model.control.ControlSectionType
import com.example.pccontrol.model.control.QuickActionConfig
import com.example.pccontrol.network.AudioState
import com.example.pccontrol.network.ConnectionHealthChecker
import com.example.pccontrol.network.MediaAction
import com.example.pccontrol.network.SshManager
import com.example.pccontrol.repository.ControlLayoutRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class ControlScreenUiState(
    val pcId: String = "",
    val config: ControlScreenConfig = ControlScreenConfig(pcId = ""),
    val isCustomizeMode: Boolean = false,
    val isAddSectionDialogOpen: Boolean = false,
    val editingQuickAction: QuickActionConfig? = null,
    val isQuickActionDialogOpen: Boolean = false,
    val confirmingQuickAction: QuickActionConfig? = null,
    val executedActionNotice: String? = null,
    val isRefreshing: Boolean = false
)

class ControlScreenViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ControlScreenUiState())
    val uiState: StateFlow<ControlScreenUiState> = _uiState.asStateFlow()

    private val _audioState = MutableStateFlow(AudioState())
    val audioState: StateFlow<AudioState> = _audioState.asStateFlow()

    private val _liveMetrics = MutableStateFlow(com.example.pccontrol.network.LiveMetrics())
    val liveMetrics: StateFlow<com.example.pccontrol.network.LiveMetrics> = _liveMetrics.asStateFlow()

    private val _isPlaying = MutableStateFlow(true)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private var isDraggingVolume = false
    private var audioPollingJob: Job? = null
    private var liveMetricsPollingJob: Job? = null

    private var layoutRepository: ControlLayoutRepository? = null

    fun initPc(pcId: String, repository: ControlLayoutRepository) {
        this.layoutRepository = repository
        val currentConfig = repository.getConfig(pcId)
        _uiState.value = _uiState.value.copy(
            pcId = pcId,
            config = currentConfig
        )
    }

    private fun refreshConfig() {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        if (pcId.isNotBlank()) {
            val updated = repo.getConfig(pcId)
            _uiState.value = _uiState.value.copy(config = updated)
        }
    }

    fun toggleCustomizeMode() {
        _uiState.value = _uiState.value.copy(
            isCustomizeMode = !_uiState.value.isCustomizeMode
        )
    }

    fun openAddSectionDialog() {
        _uiState.value = _uiState.value.copy(isAddSectionDialogOpen = true)
    }

    fun closeAddSectionDialog() {
        _uiState.value = _uiState.value.copy(isAddSectionDialogOpen = false)
    }

    fun addSection(sectionType: ControlSectionType) {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        repo.addSection(pcId, sectionType)
        refreshConfig()
        closeAddSectionDialog()
    }

    fun removeSection(sectionType: ControlSectionType) {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        repo.removeSection(pcId, sectionType)
        refreshConfig()
    }

    fun moveSectionUp(index: Int) {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        repo.moveSectionUp(pcId, index)
        refreshConfig()
    }

    fun moveSectionDown(index: Int) {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        repo.moveSectionDown(pcId, index)
        refreshConfig()
    }

    fun openCreateQuickActionDialog() {
        _uiState.value = _uiState.value.copy(
            editingQuickAction = null,
            isQuickActionDialogOpen = true
        )
    }

    fun openEditQuickActionDialog(action: QuickActionConfig) {
        _uiState.value = _uiState.value.copy(
            editingQuickAction = action,
            isQuickActionDialogOpen = true
        )
    }

    fun closeQuickActionDialog() {
        _uiState.value = _uiState.value.copy(
            isQuickActionDialogOpen = false,
            editingQuickAction = null
        )
    }

    fun saveQuickAction(
        label: String,
        command: String,
        iconName: String,
        colorHex: String,
        requireConfirmation: Boolean
    ) {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        val editing = _uiState.value.editingQuickAction

        if (editing != null) {
            val updated = editing.copy(
                label = label,
                command = command,
                iconName = iconName,
                colorHex = colorHex,
                requireConfirmation = requireConfirmation
            )
            repo.updateQuickAction(pcId, updated)
        } else {
            val created = QuickActionConfig(
                id = UUID.randomUUID().toString(),
                label = label,
                command = command,
                iconName = iconName,
                colorHex = colorHex,
                requireConfirmation = requireConfirmation
            )
            repo.addQuickAction(pcId, created)
        }
        refreshConfig()
        closeQuickActionDialog()
    }

    fun deleteQuickAction(actionId: String) {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        repo.deleteQuickAction(pcId, actionId)
        refreshConfig()
    }

    fun moveQuickActionLeft(index: Int) {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        repo.moveQuickActionLeft(pcId, index)
        refreshConfig()
    }

    fun moveQuickActionRight(index: Int) {
        val repo = layoutRepository ?: return
        val pcId = _uiState.value.pcId
        repo.moveQuickActionRight(pcId, index)
        refreshConfig()
    }

    fun onQuickActionClick(action: QuickActionConfig, connection: ConnectionConfig? = null) {
        Log.d("QuickAction", "Quick action clicked: '${action.label}' (command: '${action.command}', requireConfirmation: ${action.requireConfirmation})")
        if (action.requireConfirmation) {
            _uiState.value = _uiState.value.copy(confirmingQuickAction = action)
        } else {
            executeAction(action, connection)
        }
    }

    fun dismissConfirmationDialog() {
        Log.d("QuickAction", "Dismissed confirmation dialog for action: '${_uiState.value.confirmingQuickAction?.label}'")
        _uiState.value = _uiState.value.copy(confirmingQuickAction = null)
    }

    fun confirmAndExecuteQuickAction(connection: ConnectionConfig? = null) {
        val action = _uiState.value.confirmingQuickAction ?: return
        Log.d("QuickAction", "Confirmed execution for quick action: '${action.label}'")
        dismissConfirmationDialog()
        executeAction(action, connection)
    }

    private fun executeAction(action: QuickActionConfig, connection: ConnectionConfig? = null) {
        if (connection == null) {
            _uiState.value = _uiState.value.copy(executedActionNotice = "Cannot execute '${action.label}': PC connection is unavailable")
            return
        }

        Log.i("QuickAction", "Executing quick action '${action.label}' (command: '${action.command}') on PC '${connection.name}'")
        viewModelScope.launch {
            val isWakeAction = action.id == "qa_wake" ||
                    action.command.equals("WAKE", ignoreCase = true) ||
                    action.command.equals("wol.exe", ignoreCase = true) ||
                    action.command.equals("wol", ignoreCase = true) ||
                    action.label.equals("Wake", ignoreCase = true) ||
                    action.label.equals("Wake On LAN", ignoreCase = true)

            val result = if (isWakeAction) {
                com.example.pccontrol.network.WolManager.wakePc(connection)
            } else {
                SshManager.executeCommand(connection, action.command)
            }

            Log.d("QuickAction", "Quick action '${action.label}' finished with result: $result")
            if (!result.startsWith("Error", ignoreCase = true)) {
                _uiState.value = _uiState.value.copy(executedActionNotice = "'${action.label}' executed successfully")
            } else {
                _uiState.value = _uiState.value.copy(executedActionNotice = "Failed to execute '${action.label}': $result")
            }
        }
    }

    fun clearNotice() {
        _uiState.value = _uiState.value.copy(executedActionNotice = null)
    }

    fun onPullToRefresh(healthChecker: ConnectionHealthChecker? = null) {
        val pcId = _uiState.value.pcId
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            launch {
                if (pcId.isNotBlank()) {
                    healthChecker?.checkSingleConnection(pcId)
                } else {
                    healthChecker?.forceRefreshAll()
                }
            }
            delay(2000)
            _uiState.value = _uiState.value.copy(isRefreshing = false)
        }
    }

    fun startAudioStatePolling(connection: ConnectionConfig?) {
        audioPollingJob?.cancel()
        audioPollingJob = viewModelScope.launch {
            while (true) {
                try {
                    if (connection != null) {
                        val state = SshManager.getAudioState(connection)
                        if (!isDraggingVolume) {
                            _audioState.value = state
                        }
                    }
                } catch (e: Exception) {
                    Log.w("ControlViewModel", "Error fetching audio state: ${e.message}")
                }
                delay(5000)
            }
        }
    }

    fun stopAudioStatePolling() {
        audioPollingJob?.cancel()
        audioPollingJob = null
    }

    fun updateVolumeLocal(volume: Float) {
        isDraggingVolume = true
        _audioState.value = _audioState.value.copy(volume = volume)
    }

    fun setVolumeFinished(connection: ConnectionConfig?, volume: Float) {
        isDraggingVolume = false
        _audioState.value = _audioState.value.copy(volume = volume)
        val percent = (volume * 100).toInt().coerceIn(0, 100)
        if (connection == null) {
            _uiState.value = _uiState.value.copy(executedActionNotice = "Cannot set volume: PC connection is unavailable")
            return
        }
        viewModelScope.launch {
            val result = SshManager.setMasterVolumeDirect(connection, volume)
            if (!result.startsWith("Error", ignoreCase = true)) {
                _uiState.value = _uiState.value.copy(executedActionNotice = "Volume set to $percent% successfully")
            } else {
                _uiState.value = _uiState.value.copy(executedActionNotice = "Failed to set volume: $result")
            }
        }
    }

    fun toggleMute(connection: ConnectionConfig?) {
        if (connection == null) {
            _uiState.value = _uiState.value.copy(executedActionNotice = "Cannot toggle mute: PC connection is unavailable")
            return
        }
        val newMute = !_audioState.value.isMuted
        _audioState.value = _audioState.value.copy(isMuted = newMute)
        viewModelScope.launch {
            val result = SshManager.executeMediaCommand(connection, MediaAction.MUTE_TOGGLE)
            if (!result.startsWith("Error", ignoreCase = true)) {
                val stateText = if (newMute) "Muted" else "Unmuted"
                _uiState.value = _uiState.value.copy(executedActionNotice = "$stateText successfully")
            } else {
                _uiState.value = _uiState.value.copy(executedActionNotice = "Failed to toggle mute: $result")
            }
        }
    }

    fun sendMediaAction(connection: ConnectionConfig?, action: MediaAction) {
        if (connection == null) {
            _uiState.value = _uiState.value.copy(executedActionNotice = "Cannot execute media action: PC connection is unavailable")
            return
        }
        if (action == MediaAction.PLAY_PAUSE) {
            _isPlaying.value = !_isPlaying.value
        }
        viewModelScope.launch {
            val result = SshManager.executeMediaCommand(connection, action)
            if (!result.startsWith("Error", ignoreCase = true)) {
                val actionLabel = when (action) {
                    MediaAction.PLAY_PAUSE -> "Play/Pause"
                    MediaAction.PREVIOUS -> "Previous track"
                    MediaAction.NEXT -> "Next track"
                    MediaAction.MUTE_TOGGLE -> "Mute toggle"
                    MediaAction.VOLUME_UP -> "Volume up"
                    MediaAction.VOLUME_DOWN -> "Volume down"
                    MediaAction.SET_VOLUME -> "Volume"
                }
                _uiState.value = _uiState.value.copy(executedActionNotice = "$actionLabel executed successfully")
            } else {
                _uiState.value = _uiState.value.copy(executedActionNotice = "Media action failed: $result")
            }
        }
    }

    fun startLiveMetricsPolling(connection: ConnectionConfig?) {
        liveMetricsPollingJob?.cancel()
        liveMetricsPollingJob = viewModelScope.launch {
            while (true) {
                try {
                    _liveMetrics.value = if (connection != null) {
                        SshManager.getLiveMetrics(connection)
                    } else {
                        com.example.pccontrol.network.LiveMetrics()
                    }
                } catch (e: Exception) {
                    Log.w("ControlViewModel", "Error fetching live metrics: ${e.message}")
                    _liveMetrics.value = com.example.pccontrol.network.LiveMetrics()
                }
                delay(4000)
            }
        }
    }

    fun stopLiveMetricsPolling() {
        liveMetricsPollingJob?.cancel()
        liveMetricsPollingJob = null
    }
}
