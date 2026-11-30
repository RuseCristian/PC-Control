package com.example.pccontrol

import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.network.ConnectionHealthChecker
import com.example.pccontrol.repository.ConnectionRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionHealthCheckerTest {

    @Test
    fun testHomePcDefaultConfiguration() {
        val repository = ConnectionRepository()
        val homePc = repository.connections.value.first()

        assertEquals("Home Pc", homePc.name)
        assertEquals("crazy-gaming-pc.go.ro", homePc.hostAddress)
        assertEquals("192.168.1.133", homePc.localAddress)
        assertEquals(22, homePc.sshPort)
    }

    @Test
    fun testHostAddressSuccessMarkedOnline() {
        val repository = ConnectionRepository()
        val testedAddresses = mutableListOf<String>()

        val healthChecker = ConnectionHealthChecker(
            repository = repository,
            socketPinger = { address, _, timeoutMs ->
                testedAddresses.add(address)
                assertEquals(10_000, timeoutMs)
                address == "crazy-gaming-pc.go.ro"
            }
        )

        val pc = repository.connections.value.first()
        val isOnline = healthChecker.isPcOnline(pc)

        assertTrue(isOnline)
        assertEquals(listOf("crazy-gaming-pc.go.ro"), testedAddresses)
    }

    @Test
    fun testHostAddressFailsFallbackToLocalAddress() {
        val repository = ConnectionRepository()
        val testedAddresses = mutableListOf<String>()

        val healthChecker = ConnectionHealthChecker(
            repository = repository,
            socketPinger = { address, _, _ ->
                testedAddresses.add(address)
                address == "192.168.1.133"
            }
        )

        val pc = repository.connections.value.first()
        val isOnline = healthChecker.isPcOnline(pc)

        assertTrue(isOnline)
        assertEquals(listOf("crazy-gaming-pc.go.ro", "192.168.1.133"), testedAddresses)
    }

    @Test
    fun testBothAddressesFailMarkedOffline() {
        val repository = ConnectionRepository()
        val testedAddresses = mutableListOf<String>()

        val healthChecker = ConnectionHealthChecker(
            repository = repository,
            socketPinger = { address, _, _ ->
                testedAddresses.add(address)
                false
            }
        )

        val pc = repository.connections.value.first()
        val isOnline = healthChecker.isPcOnline(pc)

        assertFalse(isOnline)
        assertEquals(listOf("crazy-gaming-pc.go.ro", "192.168.1.133"), testedAddresses)
    }

    @Test
    fun testNoHostAddressUsesLocalAddress() {
        val repository = ConnectionRepository()
        val testedAddresses = mutableListOf<String>()

        val healthChecker = ConnectionHealthChecker(
            repository = repository,
            socketPinger = { address, _, _ ->
                testedAddresses.add(address)
                address == "192.168.1.50"
            }
        )

        val pc = ConnectionConfig(
            id = "test-1",
            name = "Local Only PC",
            hostAddress = "",
            localAddress = "192.168.1.50",
            sshPort = 22
        )

        val isOnline = healthChecker.isPcOnline(pc)

        assertTrue(isOnline)
        assertEquals(listOf("192.168.1.50"), testedAddresses)
    }

    @Test
    fun testPerformHealthCheckBatchUpdatesRepository() = runBlocking {
        val repository = ConnectionRepository()
        val healthChecker = ConnectionHealthChecker(
            repository = repository,
            socketPinger = { address, _, _ ->
                // Only Home Pc and Raspberry Pi NAS respond positively
                address == "crazy-gaming-pc.go.ro" || address == "192.168.1.200"
            }
        )

        val batchResult = healthChecker.performHealthCheckBatch()

        assertTrue(batchResult["1"] == true)
        assertTrue(repository.getConnectionById("1")?.isOnline == true)

        assertTrue(batchResult["4"] == true)
        assertTrue(repository.getConnectionById("4")?.isOnline == true)

        assertFalse(batchResult["3"] == true)
        assertFalse(repository.getConnectionById("3")?.isOnline == true)
    }

    @Test
    fun testCheckSingleConnectionUpdatesRepository() = runBlocking {
        val repository = ConnectionRepository()
        val healthChecker = ConnectionHealthChecker(
            repository = repository,
            socketPinger = { address, _, _ -> address == "crazy-gaming-pc.go.ro" }
        )

        assertFalse(repository.getConnectionById("1")?.isOnline == true)

        val result = healthChecker.checkSingleConnection("1")

        assertTrue(result)
        assertTrue(repository.getConnectionById("1")?.isOnline == true)
    }

    @Test
    fun testConfigChangedRestartsRoutineForPc() = runBlocking {
        val repository = ConnectionRepository()
        val testedAddresses = mutableListOf<String>()

        val healthChecker = ConnectionHealthChecker(
            repository = repository,
            socketPinger = { address, _, _ ->
                testedAddresses.add(address)
                address == "new-ip.domain.com"
            }
        )

        val pcOriginal = repository.getConnectionById("1")!!
        val pcUpdated = pcOriginal.copy(hostAddress = "new-ip.domain.com")

        repository.updateConnection(pcUpdated)
        healthChecker.onConnectionConfigChanged(pcUpdated)

        // Give the async coroutine a moment to complete
        kotlinx.coroutines.delay(100)

        assertTrue(testedAddresses.contains("new-ip.domain.com"))
        assertTrue(repository.getConnectionById("1")?.isOnline == true)
    }
}
