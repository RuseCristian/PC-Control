package com.example.pccontrol.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class AuthMethod(val label: String) {
    PASSWORD("Password"),
    PUBLIC_KEY("Public Key")
}

enum class WolMethod(val label: String) {
    STANDARD("Normal WoL"),
    EXTERNAL_HARDWARE("External Machine")
}

data class ConnectionConfig(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val hostAddress: String = "",
    val localAddress: String = "",
    val sshPort: Int = 22,
    val macAddress: String = "",
    val wolMethod: WolMethod = WolMethod.STANDARD,
    val externalWakeKey: String = "",
    val externalWakePort: Int = 9090,
    val sshUser: String = "",
    val authMethod: AuthMethod = AuthMethod.PASSWORD,
    val password: String = "",
    val publicKeyPathOrContent: String = "",
    val passphrase: String = "",
    val description: String = "",
    val os: String = "",
    val tags: List<String> = emptyList(),
    val accentColorHex: String = "#00F0FF",
    val isOnline: Boolean = false,
    val isChecking: Boolean = false,
    val displayOrder: Int = 0
) {
    val isValid: Boolean
        get() = name.isNotBlank() && hostAddress.isNotBlank() && sshUser.isNotBlank()
}

fun ConnectionConfig.getAccentColor(defaultColor: Color): Color {
    val hex = accentColorHex
    if (hex.isBlank() || hex.equals("NONE", ignoreCase = true) || hex.equals("THEME", ignoreCase = true)) {
        return defaultColor
    }
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        defaultColor
    }
}

