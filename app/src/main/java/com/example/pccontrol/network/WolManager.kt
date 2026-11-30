package com.example.pccontrol.network

import android.util.Log
import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.model.WolMethod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

object WolManager {
    private const val TAG = "WolManager"
    const val DEFAULT_EXTERNAL_WAKE_KEY = "83HPbmQ9OcIsnJYLrHIly3LrVxekvkXn"
    const val DEFAULT_EXTERNAL_WAKE_PORT = 51234

    suspend fun wakePc(config: ConnectionConfig): String = withContext(Dispatchers.IO) {
        Log.i(TAG, "=== WAKE COMMAND DISPATCH ===")
        Log.i(TAG, "PC: '${config.name}' (ID: '${config.id}') | WoL Method: ${config.wolMethod}")
        Log.i(TAG, "Host Address: '${config.hostAddress}' | Local Address: '${config.localAddress}' | MAC: '${config.macAddress}'")
        if (config.wolMethod == WolMethod.EXTERNAL_HARDWARE) {
            sendExternalHardwareWakePacket(config)
        } else {
            sendStandardWolMagicPacket(config)
        }
    }

    suspend fun sendExternalHardwareWakePacket(config: ConnectionConfig): String = withContext(Dispatchers.IO) {
        val targetIp = config.hostAddress.ifBlank { config.localAddress }
        val port = if (config.externalWakePort > 0) config.externalWakePort else DEFAULT_EXTERNAL_WAKE_PORT
        val wakeKey = config.externalWakeKey.ifBlank { DEFAULT_EXTERNAL_WAKE_KEY }

        Log.i(TAG, "--- EXTERNAL HARDWARE WAKE DETAILS ---")
        Log.i(TAG, "Target IP: '$targetIp'")
        Log.i(TAG, "Target Port: $port (Configured: ${config.externalWakePort})")
        Log.i(TAG, "Wake Key: '$wakeKey' (Length: ${wakeKey.length}, IsDefault: ${wakeKey == DEFAULT_EXTERNAL_WAKE_KEY})")

        if (targetIp.isBlank()) {
            val msg = "External hardware Wake failed: No IP address configured"
            Log.w(TAG, msg)
            return@withContext msg
        }

        try {
            val bytes = wakeKey.toByteArray(Charsets.US_ASCII)
            Log.d(TAG, "Resolving IP address for '$targetIp'...")
            val address = InetAddress.getByName(targetIp)
            Log.d(TAG, "Resolved IP: ${address.hostAddress}. Creating UDP DatagramSocket to port $port...")

            DatagramSocket().use { socket ->
                val packet = DatagramPacket(bytes, bytes.size, address, port)
                socket.send(packet)
            }
            val successMsg = "Sent external Wake payload (${bytes.size} bytes) to $targetIp:$port"
            Log.i(TAG, successMsg)
            successMsg
        } catch (e: Exception) {
            val err = "Failed to send external Wake UDP packet to $targetIp:$port: ${e.message}"
            Log.e(TAG, err, e)
            err
        }
    }

    suspend fun sendStandardWolMagicPacket(config: ConnectionConfig): String = withContext(Dispatchers.IO) {
        val macStr = config.macAddress
        Log.i(TAG, "--- STANDARD WOL MAGIC PACKET DETAILS ---")
        Log.i(TAG, "Target MAC Address: '$macStr'")

        if (macStr.isBlank()) {
            val msg = "Standard WoL failed: MAC address is blank"
            Log.w(TAG, msg)
            return@withContext msg
        }

        val macBytes = parseMacAddress(macStr)
        if (macBytes == null || macBytes.size != 6) {
            val msg = "Standard WoL failed: Invalid MAC address '$macStr'"
            Log.w(TAG, msg)
            return@withContext msg
        }

        val formattedHexMac = macBytes.joinToString(":") { "%02X".format(it) }
        Log.d(TAG, "Parsed 6-byte MAC array: $formattedHexMac")

        try {
            val bytes = ByteArray(6 + 16 * 6)
            for (i in 0 until 6) {
                bytes[i] = 0xFF.toByte()
            }
            for (i in 6 until bytes.size step 6) {
                System.arraycopy(macBytes, 0, bytes, i, 6)
            }

            val targetIp = config.localAddress.ifBlank { config.hostAddress }.ifBlank { "255.255.255.255" }
            Log.d(TAG, "Resolving target IP address '$targetIp' for UDP broadcast (port 9)...")
            val address = InetAddress.getByName(targetIp)

            DatagramSocket().use { socket ->
                socket.broadcast = true
                val packet = DatagramPacket(bytes, bytes.size, address, 9)
                socket.send(packet)
            }
            val successMsg = "Sent Magic Packet WoL (${bytes.size} bytes) to MAC $macStr ($targetIp:9)"
            Log.i(TAG, successMsg)
            successMsg
        } catch (e: Exception) {
            val err = "Failed to send WoL Magic Packet to $macStr: ${e.message}"
            Log.e(TAG, err, e)
            err
        }
    }

    fun parseMacAddress(macStr: String): ByteArray? {
        val hex = macStr.replace(":", "").replace("-", "").replace(".", "")
        if (hex.length != 12) return null
        val bytes = ByteArray(6)
        return try {
            for (i in 0 until 6) {
                bytes[i] = hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
            bytes
        } catch (e: Exception) {
            null
        }
    }
}
