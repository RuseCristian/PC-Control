package com.example.pccontrol

import com.example.pccontrol.repository.ConnectionRepository
import com.example.pccontrol.viewmodel.ConnectionFormViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionFormViewModelTest {

    @Test
    fun testLoadForEditAndOsField() {
        val repository = ConnectionRepository()
        val viewModel = ConnectionFormViewModel()

        val item1 = repository.getConnectionById("1")
        assertNotNull(item1)
        assertEquals("Windows 11 Pro", item1?.os)
        assertTrue(item1?.publicKeyPathOrContent?.contains("EC PRIVATE KEY") == true)

        viewModel.loadForEdit("1", repository)
        val state = viewModel.uiState.value

        assertTrue(state.isEditMode)
        assertEquals("Home Pc", state.config.name)
        assertEquals("Windows 11 Pro", state.config.os)

        // Update OS
        viewModel.updateOs("Windows 11 Enterprise")
        assertEquals("Windows 11 Enterprise", viewModel.uiState.value.config.os)
    }

    @Test
    fun testDeleteConnection() {
        val repository = ConnectionRepository()
        val viewModel = ConnectionFormViewModel()

        assertNotNull(repository.getConnectionById("1"))

        viewModel.loadForEdit("1", repository)
        viewModel.deleteConnection(repository)

        assertNull(repository.getConnectionById("1"))
        assertEquals(0, repository.connections.value.size)
    }

    @Test
    fun testSaveNewConnectionWithOs() {
        val repository = ConnectionRepository()
        val viewModel = ConnectionFormViewModel()

        viewModel.loadForCreate()
        viewModel.updateName("Custom Server")
        viewModel.updateHostAddress("192.168.1.50")
        viewModel.updateSshUser("admin")
        viewModel.updateOs("Ubuntu 24.04 LTS")

        val initialCount = repository.connections.value.size
        val saved = viewModel.saveConnection(repository)

        assertTrue(saved)
        assertEquals(initialCount + 1, repository.connections.value.size)

        val newConn = repository.connections.value.last()
        assertEquals("Custom Server", newConn.name)
        assertEquals("Ubuntu 24.04 LTS", newConn.os)
    }

    @Test
    fun testSelectNoColorAccentBadge() {
        val repository = ConnectionRepository()
        val viewModel = ConnectionFormViewModel()

        viewModel.loadForCreate()
        viewModel.updateName("No Color Server")
        viewModel.updateHostAddress("10.0.0.10")
        viewModel.updateSshUser("admin")

        // Default accent color hex is #00F0FF
        assertEquals("#00F0FF", viewModel.uiState.value.config.accentColorHex)

        // Select "No Color" (NONE)
        viewModel.updateAccentColorHex("NONE")
        assertEquals("NONE", viewModel.uiState.value.config.accentColorHex)

        val saved = viewModel.saveConnection(repository)
        assertTrue(saved)

        val newConn = repository.connections.value.last()
        assertEquals("No Color Server", newConn.name)
        assertEquals("NONE", newConn.accentColorHex)
    }

    @Test
    fun testSelectThemeColorAccentBadge() {
        val repository = ConnectionRepository()
        val viewModel = ConnectionFormViewModel()

        viewModel.loadForCreate()
        viewModel.updateName("Theme Color Server")
        viewModel.updateHostAddress("10.0.0.11")
        viewModel.updateSshUser("admin")

        // Select "Current Theme Color" (THEME)
        viewModel.updateAccentColorHex("THEME")
        assertEquals("THEME", viewModel.uiState.value.config.accentColorHex)

        val saved = viewModel.saveConnection(repository)
        assertTrue(saved)

        val newConn = repository.connections.value.last()
        assertEquals("Theme Color Server", newConn.name)
        assertEquals("THEME", newConn.accentColorHex)
    }

    @Test
    fun testSelectSettingsStateAccentColors() {
        val viewModel = ConnectionFormViewModel()
        viewModel.loadForCreate()

        com.example.pccontrol.model.AccentColor.entries.forEach { color ->
            viewModel.updateAccentColorHex(color.hex)
            assertEquals(color.hex, viewModel.uiState.value.config.accentColorHex)
        }
    }

    @Test
    fun testUpdatePublicKeyPathOrContent() {
        val repository = ConnectionRepository()
        val viewModel = ConnectionFormViewModel()

        viewModel.loadForCreate()
        viewModel.updateName("Key Server")
        viewModel.updateHostAddress("10.0.0.12")
        viewModel.updateSshUser("root")

        val sampleKeyContent = "-----BEGIN OPENSSH PRIVATE KEY-----\nb3BlbnNzaC1rZXktdjEAAAAEbm9uZQ==\n-----END OPENSSH PRIVATE KEY-----"
        viewModel.updatePublicKeyPathOrContent(sampleKeyContent)

        assertEquals(sampleKeyContent, viewModel.uiState.value.config.publicKeyPathOrContent)

        val saved = viewModel.saveConnection(repository)
        assertTrue(saved)

        val newConn = repository.connections.value.last()
        assertEquals(sampleKeyContent, newConn.publicKeyPathOrContent)
    }

    @Test
    fun testUpdateExternalHardwareWakeSettings() {
        val repository = ConnectionRepository()
        val viewModel = ConnectionFormViewModel()

        viewModel.loadForCreate()
        viewModel.updateName("Hardware Wake Server")
        viewModel.updateHostAddress("10.0.0.15")
        viewModel.updateSshUser("admin")

        // Default WoL Method is STANDARD
        assertEquals(com.example.pccontrol.model.WolMethod.STANDARD, viewModel.uiState.value.config.wolMethod)

        // Select External Hardware Machine WoL
        viewModel.updateWolMethod(com.example.pccontrol.model.WolMethod.EXTERNAL_HARDWARE)
        viewModel.updateExternalWakeKey("SECRET_WAKE_KEY_123")
        viewModel.updateExternalWakePort("9090")

        assertEquals(com.example.pccontrol.model.WolMethod.EXTERNAL_HARDWARE, viewModel.uiState.value.config.wolMethod)
        assertEquals("SECRET_WAKE_KEY_123", viewModel.uiState.value.config.externalWakeKey)
        assertEquals(9090, viewModel.uiState.value.config.externalWakePort)

        val saved = viewModel.saveConnection(repository)
        assertTrue(saved)

        val newConn = repository.connections.value.last()
        assertEquals("Hardware Wake Server", newConn.name)
        assertEquals(com.example.pccontrol.model.WolMethod.EXTERNAL_HARDWARE, newConn.wolMethod)
        assertEquals("SECRET_WAKE_KEY_123", newConn.externalWakeKey)
        assertEquals(9090, newConn.externalWakePort)
    }
}
