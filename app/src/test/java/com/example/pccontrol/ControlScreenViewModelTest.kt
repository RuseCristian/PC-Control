package com.example.pccontrol

import com.example.pccontrol.model.control.ControlSectionType
import com.example.pccontrol.repository.ControlLayoutRepository
import com.example.pccontrol.viewmodel.ControlScreenViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlScreenViewModelTest {

    @Test
    fun testInitPcAndDefaultSections() {
        val repository = ControlLayoutRepository()
        val viewModel = ControlScreenViewModel()

        viewModel.initPc("1", repository)
        val state = viewModel.uiState.value

        assertEquals("1", state.pcId)
        assertEquals(5, state.config.sections.size)
        assertEquals(6, state.config.quickActions.size)
        assertFalse(state.isCustomizeMode)

        // Verify Row 1 Col 1 is Shut Down (index 0) and Row 1 Col 3 is Wake (index 2)
        val shutdownAction = state.config.quickActions[0]
        assertEquals("qa_shutdown", shutdownAction.id)
        assertEquals("Shut Down", shutdownAction.label)

        val wakeAction = state.config.quickActions[2]
        assertEquals("qa_wake", wakeAction.id)
        assertEquals("Wake", wakeAction.label)
        assertEquals("WAKE", wakeAction.command)
    }

    @Test
    fun testSectionMoveAndRemoval() {
        val repository = ControlLayoutRepository()
        val viewModel = ControlScreenViewModel()

        viewModel.initPc("1", repository)

        // Move Quick Actions section up (index 1 -> 0)
        val initialFirstSection = viewModel.uiState.value.config.sections[0].type
        assertEquals(ControlSectionType.CONNECTION_INFO, initialFirstSection)

        viewModel.moveSectionUp(1)
        val newFirstSection = viewModel.uiState.value.config.sections[0].type
        assertEquals(ControlSectionType.QUICK_ACTIONS, newFirstSection)

        // Remove Media Control section
        viewModel.removeSection(ControlSectionType.MEDIA_CONTROL)
        val remainingSections = viewModel.uiState.value.config.sections.map { it.type }
        assertFalse(remainingSections.contains(ControlSectionType.MEDIA_CONTROL))

        // Add Power Toys section back
        viewModel.addSection(ControlSectionType.MEDIA_CONTROL)
        val updatedSections = viewModel.uiState.value.config.sections.map { it.type }
        assertTrue(updatedSections.contains(ControlSectionType.MEDIA_CONTROL))
    }

    @Test
    fun testQuickActionCRUDAndConfirmation() {
        val repository = ControlLayoutRepository()
        val viewModel = ControlScreenViewModel()

        viewModel.initPc("1", repository)

        // Add a new custom Quick Action
        viewModel.saveQuickAction(
            label = "Restart Docker",
            command = "systemctl restart docker",
            iconName = "Refresh",
            colorHex = "#06B6D4",
            requireConfirmation = true
        )

        val actions = viewModel.uiState.value.config.quickActions
        assertEquals(7, actions.size)

        val newAction = actions.find { it.label == "Restart Docker" }
        assertNotNull(newAction)
        assertEquals("systemctl restart docker", newAction?.command)
        assertTrue(newAction?.requireConfirmation == true)

        // Test clicking action with confirmation prompt enabled
        viewModel.onQuickActionClick(newAction!!)
        assertEquals(newAction, viewModel.uiState.value.confirmingQuickAction)

        // Confirm and execute
        viewModel.confirmAndExecuteQuickAction()
        assertNull(viewModel.uiState.value.confirmingQuickAction)

        // Delete Quick Action
        viewModel.deleteQuickAction(newAction.id)
        assertEquals(6, viewModel.uiState.value.config.quickActions.size)
    }

    @Test
    fun testPullToRefreshState() = kotlinx.coroutines.runBlocking {
        val repository = ControlLayoutRepository()
        val viewModel = ControlScreenViewModel()

        viewModel.initPc("1", repository)
        assertFalse(viewModel.uiState.value.isRefreshing)

        viewModel.onPullToRefresh(null)
        assertTrue(viewModel.uiState.value.isRefreshing)

        kotlinx.coroutines.delay(2200)
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun testWolManagerHardwareAndStandard() = kotlinx.coroutines.runBlocking {
        val externalConfig = com.example.pccontrol.model.ConnectionConfig(
            id = "test_ext",
            name = "Ext PC",
            localAddress = "192.168.1.128",
            wolMethod = com.example.pccontrol.model.WolMethod.EXTERNAL_HARDWARE,
            externalWakeKey = "83HPbmQ9OcIsnJYLrHIly3LrVxekvkXn",
            externalWakePort = 51234
        )

        val resExt = com.example.pccontrol.network.WolManager.wakePc(externalConfig)
        assertTrue(resExt.contains("Sent external Wake payload to 192.168.1.128:51234"))

        val standardConfig = com.example.pccontrol.model.ConnectionConfig(
            id = "test_std",
            name = "Std PC",
            localAddress = "192.168.1.100",
            macAddress = "A4:83:E7:01:2C:90",
            wolMethod = com.example.pccontrol.model.WolMethod.STANDARD
        )

        val resStd = com.example.pccontrol.network.WolManager.wakePc(standardConfig)
        assertTrue(resStd.contains("Sent Magic Packet WoL to MAC A4:83:E7:01:2C:90"))
    }

    @Test
    fun testAudioStatePollingAndSimulatedDefaults() = kotlinx.coroutines.runBlocking {
        val viewModel = ControlScreenViewModel()
        viewModel.startAudioStatePolling(null)
        kotlinx.coroutines.delay(100)

        val audioState = viewModel.audioState.value
        assertEquals(0.50f, audioState.volume, 0.01f)
        assertFalse(audioState.isMuted)

        viewModel.stopAudioStatePolling()
    }

    @Test
    fun testVolumeDragAndUpdateFinished() {
        val viewModel = ControlScreenViewModel()
        viewModel.updateVolumeLocal(0.85f)
        assertEquals(0.85f, viewModel.audioState.value.volume, 0.01f)

        viewModel.setVolumeFinished(null, 0.40f)
        assertEquals(0.40f, viewModel.audioState.value.volume, 0.01f)
    }

    @Test
    fun testMuteToggle() {
        val viewModel = ControlScreenViewModel()
        assertFalse(viewModel.audioState.value.isMuted)

        viewModel.toggleMute(null)
        assertTrue(viewModel.audioState.value.isMuted)
    }

    @Test
    fun testSendMediaActionPlayPause() {
        val viewModel = ControlScreenViewModel()
        assertTrue(viewModel.isPlaying.value)

        viewModel.sendMediaAction(null, com.example.pccontrol.network.MediaAction.PLAY_PAUSE)
        assertFalse(viewModel.isPlaying.value)

        viewModel.sendMediaAction(null, com.example.pccontrol.network.MediaAction.PLAY_PAUSE)
        assertTrue(viewModel.isPlaying.value)
    }
}
