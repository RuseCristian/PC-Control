package com.example.pccontrol.viewmodel

import androidx.lifecycle.ViewModel
import com.example.pccontrol.model.AuthMethod
import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.model.WolMethod
import com.example.pccontrol.network.ConnectionHealthChecker
import com.example.pccontrol.repository.ConnectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

enum class FormTab(val title: String) {
    GENERAL("General"),
    AUTH("Auth"),
    ADVANCED("Advanced")
}

data class ConnectionFormState(
    val config: ConnectionConfig = ConnectionConfig(),
    val initialSnapshot: ConnectionConfig = ConnectionConfig(),
    val isEditMode: Boolean = false,
    val selectedTab: FormTab = FormTab.GENERAL,
    val tagInput: String = "",
    val isPasswordVisible: Boolean = false,
    val saveSuccess: Boolean = false
) {
    val isValid: Boolean
        get() = config.name.isNotBlank() &&
                config.hostAddress.isNotBlank() &&
                config.sshUser.isNotBlank()

    val isDirty: Boolean
        get() = if (isEditMode) {
            config != initialSnapshot
        } else {
            isValid
        }
}

class ConnectionFormViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ConnectionFormState())
    val uiState: StateFlow<ConnectionFormState> = _uiState.asStateFlow()

    fun loadForEdit(id: String, repository: ConnectionRepository) {
        val existing = repository.getConnectionById(id)
        if (existing != null) {
            _uiState.value = ConnectionFormState(
                config = existing,
                initialSnapshot = existing,
                isEditMode = true
            )
        }
    }

    fun loadForCreate() {
        val newConfig = ConnectionConfig(id = UUID.randomUUID().toString())
        _uiState.value = ConnectionFormState(
            config = newConfig,
            initialSnapshot = newConfig,
            isEditMode = false
        )
    }

    fun selectTab(tab: FormTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(name = name)
        )
    }

    fun updateHostAddress(host: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(hostAddress = host)
        )
    }

    fun updateLocalAddress(local: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(localAddress = local)
        )
    }

    fun updateSshPort(portStr: String) {
        val port = portStr.toIntOrNull() ?: 22
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(sshPort = port)
        )
    }

    fun updateMacAddress(mac: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(macAddress = mac)
        )
    }

    fun updateWolMethod(method: WolMethod) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(wolMethod = method)
        )
    }

    fun updateExternalWakeKey(key: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(externalWakeKey = key)
        )
    }

    fun updateExternalWakePort(portStr: String) {
        val port = portStr.toIntOrNull() ?: 9090
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(externalWakePort = port)
        )
    }

    fun updateSshUser(user: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(sshUser = user)
        )
    }

    fun updateAuthMethod(method: AuthMethod) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(authMethod = method)
        )
    }

    fun updatePassword(pwd: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(password = pwd)
        )
    }

    fun updatePublicKeyPathOrContent(key: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(publicKeyPathOrContent = key)
        )
    }

    fun updatePassphrase(passphrase: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(passphrase = passphrase)
        )
    }

    fun updateDescription(desc: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(description = desc)
        )
    }

    fun updateOs(os: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(os = os)
        )
    }

    fun updateTagInput(input: String) {
        _uiState.value = _uiState.value.copy(tagInput = input)
    }

    fun addTag() {
        val input = _uiState.value.tagInput.trim()
        if (input.isNotBlank() && !_uiState.value.config.tags.contains(input)) {
            val updatedTags = _uiState.value.config.tags + input
            _uiState.value = _uiState.value.copy(
                config = _uiState.value.config.copy(tags = updatedTags),
                tagInput = ""
            )
        }
    }

    fun removeTag(tag: String) {
        val updatedTags = _uiState.value.config.tags.filterNot { it == tag }
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(tags = updatedTags)
        )
    }

    fun updateAccentColorHex(hex: String) {
        _uiState.value = _uiState.value.copy(
            config = _uiState.value.config.copy(accentColorHex = hex)
        )
    }

    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            isPasswordVisible = !_uiState.value.isPasswordVisible
        )
    }

    fun saveConnection(
        repository: ConnectionRepository,
        healthChecker: ConnectionHealthChecker? = null
    ): Boolean {
        val currentState = _uiState.value
        if (!currentState.isValid) return false

        val isEditMode = currentState.isEditMode
        val isModified = currentState.isDirty
        val savedConfig = currentState.config

        if (isEditMode) {
            repository.updateConnection(savedConfig)
        } else {
            repository.addConnection(savedConfig)
        }

        if (!isEditMode || isModified) {
            healthChecker?.onConnectionConfigChanged(savedConfig)
        }

        _uiState.value = _uiState.value.copy(saveSuccess = true)
        return true
    }

    fun deleteConnection(repository: ConnectionRepository) {
        val id = _uiState.value.config.id
        if (id.isNotBlank()) {
            repository.deleteConnection(id)
        }
    }
}
