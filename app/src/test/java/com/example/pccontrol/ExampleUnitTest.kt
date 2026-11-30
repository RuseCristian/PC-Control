package com.example.pccontrol

import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.network.SshManager
import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testIsWindowsHostDefaultAndSpecificOS() {
        val blankConfig = ConnectionConfig(os = "")
        assertTrue(SshManager.isWindowsHost(blankConfig))

        val winConfig = ConnectionConfig(os = "Windows 11 Pro")
        assertTrue(SshManager.isWindowsHost(winConfig))

        val win10Config = ConnectionConfig(os = "win10")
        assertTrue(SshManager.isWindowsHost(win10Config))

        val ubuntuConfig = ConnectionConfig(os = "Ubuntu 24.04")
        assertFalse(SshManager.isWindowsHost(ubuntuConfig))
    }
}