package com.example.pccontrol.repository

import android.content.Context
import com.example.pccontrol.model.AuthMethod
import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.model.WolMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ConnectionRepository(context: Context? = null) {

    private val prefs = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _connections = MutableStateFlow(loadConnections())

    val connections: StateFlow<List<ConnectionConfig>> = _connections.asStateFlow()

    private fun loadConnections(): List<ConnectionConfig> {
        val stored = prefs?.getString(KEY_CONNECTIONS, null) ?: return listOf(defaultConnection())
        return try {
            val array = JSONArray(stored)
            if (array.length() == 0) emptyList() else {
                (0 until array.length()).map { index ->
                    val json = array.getJSONObject(index)
                    ConnectionConfig(
                        id = json.optString("id", UUID.randomUUID().toString()),
                        name = json.optString("name", ""),
                        hostAddress = json.optString("hostAddress", ""),
                        localAddress = json.optString("localAddress", ""),
                        sshPort = json.optInt("sshPort", 22),
                        macAddress = json.optString("macAddress", ""),
                        wolMethod = enumValueOrDefault(json.optString("wolMethod"), WolMethod::valueOf, WolMethod.STANDARD),
                        externalWakeKey = json.optString("externalWakeKey", ""),
                        externalWakePort = json.optInt("externalWakePort", 9090),
                        sshUser = json.optString("sshUser", ""),
                        authMethod = enumValueOrDefault(json.optString("authMethod"), AuthMethod::valueOf, AuthMethod.PASSWORD),
                        password = json.optString("password", ""),
                        publicKeyPathOrContent = json.optString("publicKeyPathOrContent", ""),
                        passphrase = json.optString("passphrase", ""),
                        description = json.optString("description", ""),
                        os = json.optString("os", ""),
                        tags = json.optJSONArray("tags")?.let { tags ->
                            (0 until tags.length()).map { tags.optString(it) }
                        } ?: emptyList(),
                        accentColorHex = json.optString("accentColorHex", "#00F0FF"),
                        isOnline = false,
                        isChecking = false,
                        displayOrder = json.optInt("displayOrder", 0)
                    )
                }.sortedBy { it.displayOrder }
            }
        } catch (_: Exception) {
            listOf(defaultConnection())
        }
    }

    private fun defaultConnection(): ConnectionConfig = ConnectionConfig(
        id = "1",
        name = "Home Pc",
        hostAddress = "crazy-gaming-pc.go.ro",
        localAddress = "192.168.1.133",
        sshPort = 22,
        macAddress = "A4:83:E7:01:2C:90",
        sshUser = "ruse",
        authMethod = AuthMethod.PUBLIC_KEY,
        password = "",
        publicKeyPathOrContent = "",
        wolMethod = WolMethod.EXTERNAL_HARDWARE,
        externalWakeKey = "83HPbmQ9OcIsnJYLrHIly3LrVxekvkXn",
        externalWakePort = 51234,
        description = "Primary gaming rig and workstation.",
        os = "Windows 11 Pro",
        tags = listOf("Home"),
        accentColorHex = "#00F0FF",
        isOnline = false,
        displayOrder = 0
    )

    private fun persistConnections(connections: List<ConnectionConfig>) {
        val prefs = prefs ?: return
        val array = JSONArray()
        connections.sortedBy { it.displayOrder }.forEach { config ->
            val json = JSONObject().apply {
                put("id", config.id)
                put("name", config.name)
                put("hostAddress", config.hostAddress)
                put("localAddress", config.localAddress)
                put("sshPort", config.sshPort)
                put("macAddress", config.macAddress)
                put("wolMethod", config.wolMethod.name)
                put("externalWakeKey", config.externalWakeKey)
                put("externalWakePort", config.externalWakePort)
                put("sshUser", config.sshUser)
                put("authMethod", config.authMethod.name)
                put("password", config.password)
                put("publicKeyPathOrContent", config.publicKeyPathOrContent)
                put("passphrase", config.passphrase)
                put("description", config.description)
                put("os", config.os)
                put("tags", JSONArray(config.tags))
                put("accentColorHex", config.accentColorHex)
                put("displayOrder", config.displayOrder)
            }
            array.put(json)
        }
        prefs.edit().putString(KEY_CONNECTIONS, array.toString()).apply()
    }

    private fun <T : Enum<T>> enumValueOrDefault(
        value: String,
        parser: (String) -> T,
        default: T
    ): T = try { if (value.isBlank()) default else parser(value) } catch (_: Exception) { default }

    fun getConnectionById(id: String): ConnectionConfig? = _connections.value.find { it.id == id }

    fun addConnection(config: ConnectionConfig) {
        _connections.update { list ->
            val newConfig = config.copy(
                id = if (config.id.isBlank()) UUID.randomUUID().toString() else config.id,
                displayOrder = list.size,
                isOnline = false,
                isChecking = false
            )
            (list + newConfig).also(::persistConnections)
        }
    }

    fun updateConnection(updated: ConnectionConfig) {
        _connections.update { list ->
            list.map { if (it.id == updated.id) updated.copy(isChecking = it.isChecking, isOnline = it.isOnline) else it }
                .also(::persistConnections)
        }
    }

    fun deleteConnection(id: String) {
        _connections.update { list ->
            list.filterNot { it.id == id }
                .mapIndexed { index, config -> config.copy(displayOrder = index) }
                .also(::persistConnections)
        }
    }

    fun reorderConnections(fromIndex: Int, toIndex: Int) {
        _connections.update { list ->
            val currentList = list.toMutableList()
            if (fromIndex in currentList.indices && toIndex in currentList.indices) {
                val item = currentList.removeAt(fromIndex)
                currentList.add(toIndex, item)
                currentList.mapIndexed { index, config -> config.copy(displayOrder = index) }
                    .also(::persistConnections)
            } else list
        }
    }

    fun toggleOnlineStatus(id: String) {
        _connections.update { list -> list.map { if (it.id == id) it.copy(isOnline = !it.isOnline) else it } }
    }

    fun updateOnlineStatus(id: String, isOnline: Boolean) {
        _connections.update { list -> list.map { pc -> if (pc.id == id) pc.copy(isOnline = isOnline, isChecking = false) else pc } }
    }

    fun updateCheckingStatus(id: String, isChecking: Boolean) {
        _connections.update { list -> list.map { pc -> if (pc.id == id) pc.copy(isChecking = isChecking) else pc } }
    }

    fun resetStatusToOffline(id: String) {
        _connections.update { list -> list.map { pc -> if (pc.id == id && pc.isOnline) pc.copy(isOnline = false) else pc } }
    }

    fun resetAllStatusesToOffline() {
        _connections.update { list -> list.map { pc -> if (pc.isOnline) pc.copy(isOnline = false) else pc } }
    }

    fun updateOnlineStatuses(statuses: Map<String, Boolean>) {
        _connections.update { list -> list.map { pc ->
            val newStatus = statuses[pc.id]
            if (newStatus != null && pc.isOnline != newStatus) pc.copy(isOnline = newStatus) else pc
        } }
    }

    companion object {
        private const val PREFS_NAME = "pc_control_preferences"
        private const val KEY_CONNECTIONS = "pc_card_connections"
    }
}
