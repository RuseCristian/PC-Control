package com.example.pccontrol.network

import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.repository.ConnectionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap

class ConnectionHealthChecker(
    private val repository: ConnectionRepository,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob()),
    private val socketPinger: (address: String, port: Int, timeoutMs: Int) -> Boolean = ::defaultSocketPinger
) {
    private var monitoringJob: Job? = null
    private val activeConnectionJobs = ConcurrentHashMap<String, Job>()

    @Synchronized
    fun startMonitoring() {
        if (monitoringJob?.isActive == true) return

        monitoringJob = coroutineScope.launch {
            while (isActive) {
                performHealthCheckBatch()
                delay(30_000)
            }
        }
    }

    @Synchronized
    fun stopMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = null
        activeConnectionJobs.values.forEach { it.cancel() }
        activeConnectionJobs.clear()
    }

    fun isRoutineRunningForConnection(id: String): Boolean {
        return activeConnectionJobs[id]?.isActive == true
    }

    suspend fun performHealthCheckBatch(): Map<String, Boolean> = withContext(Dispatchers.Default) {
        val currentConnections = repository.connections.value
        if (currentConnections.isEmpty()) return@withContext emptyMap()

        // Launch individual ping checks concurrently for all PCs at the same start time
        val statusResults = currentConnections.map { pc ->
            async(Dispatchers.IO) {
                val isOnline = isPcOnline(pc)
                repository.updateOnlineStatus(pc.id, isOnline)
                pc.id to isOnline
            }
        }.awaitAll().toMap()

        statusResults
    }

    suspend fun checkSingleConnection(id: String): Boolean = withContext(Dispatchers.IO) {
        val pc = repository.getConnectionById(id) ?: return@withContext false
        repository.updateCheckingStatus(id, true)
        val isOnline = isPcOnline(pc)
        repository.updateOnlineStatus(pc.id, isOnline)
        isOnline
    }

    @Synchronized
    fun onConnectionConfigChanged(pc: ConnectionConfig) {
        // If a health check routine is already running for this PC, cancel it
        val existingJob = activeConnectionJobs[pc.id]
        if (existingJob?.isActive == true) {
            existingJob.cancel()
        }

        // Launch a new routine to test the updated configuration
        val newJob = coroutineScope.launch {
            repository.resetStatusToOffline(pc.id)
            checkSingleConnection(pc.id)
        }
        activeConnectionJobs[pc.id] = newJob
    }

    suspend fun forceRefreshAll(): Map<String, Boolean> {
        repository.resetAllStatusesToOffline()
        return performHealthCheckBatch()
    }

    fun isPcOnline(pc: ConnectionConfig): Boolean {
        // 1. Try hostAddress if present with 10s timeout on SSH port
        if (pc.hostAddress.isNotBlank()) {
            if (socketPinger(pc.hostAddress, pc.sshPort, 10_000)) {
                return true
            }
        }

        // 2. If hostAddress was blank or failed, try localAddress if present & distinct
        if (pc.localAddress.isNotBlank() && pc.localAddress != pc.hostAddress) {
            if (socketPinger(pc.localAddress, pc.sshPort, 10_000)) {
                return true
            }
        }

        return false
    }

    companion object {
        fun defaultSocketPinger(address: String, port: Int, timeoutMs: Int): Boolean {
            return try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(address, port), timeoutMs)
                    true
                }
            } catch (e: Exception) {
                false
            }
        }
    }
}
