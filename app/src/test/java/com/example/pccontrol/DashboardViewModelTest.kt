package com.example.pccontrol

import com.example.pccontrol.repository.ConnectionRepository
import com.example.pccontrol.viewmodel.DashboardViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardViewModelTest {

    @Test
    fun testReorderConnections() {
        val repository = ConnectionRepository()
        repository.addConnection(com.example.pccontrol.model.ConnectionConfig(id = "2", name = "Ubuntu 22 Server"))
        val viewModel = DashboardViewModel(repository)

        val initialList = repository.connections.value
        assertEquals(2, initialList.size)
        assertEquals("Home Pc", initialList[0].name)
        assertEquals("Ubuntu 22 Server", initialList[1].name)

        // Reorder index 0 to index 1
        viewModel.onReorder(0, 1)

        val reorderedList = repository.connections.value
        assertEquals("Ubuntu 22 Server", reorderedList[0].name)
        assertEquals("Home Pc", reorderedList[1].name)
    }

    @Test
    fun testReorderOutOfBoundsIndex() {
        val repository = ConnectionRepository()
        val viewModel = DashboardViewModel(repository)

        val initialList = repository.connections.value
        viewModel.onReorder(-1, 0)
        assertEquals(initialList, repository.connections.value)

        viewModel.onReorder(0, 100)
        assertEquals(initialList, repository.connections.value)
    }

    @Test
    fun testDragOffsetBoundsCalculation() {
        val listSize = 15
        val itemThresholdPx = 100f

        // Top item (idx 0)
        var currentIdx = 0
        var minOffsetY = -currentIdx * itemThresholdPx
        var maxOffsetY = (listSize - 1 - currentIdx) * itemThresholdPx
        assertEquals(0f, minOffsetY, 0.001f)
        assertEquals(1400f, maxOffsetY, 0.001f)

        // Dragging top item UP by -150px should clamp to 0px (strict top boundary, never past search bar)
        var dragOffsetY = (-150f).coerceIn(minOffsetY, maxOffsetY)
        assertEquals(0f, dragOffsetY, 0.001f)

        // Middle item (idx 7)
        currentIdx = 7
        minOffsetY = -currentIdx * itemThresholdPx
        maxOffsetY = (listSize - 1 - currentIdx) * itemThresholdPx
        assertEquals(-700f, minOffsetY, 0.001f)
        assertEquals(700f, maxOffsetY, 0.001f)

        // Bottom item (idx 14)
        currentIdx = 14
        minOffsetY = -currentIdx * itemThresholdPx
        maxOffsetY = (listSize - 1 - currentIdx) * itemThresholdPx
        assertEquals(-1400f, minOffsetY, 0.001f)
        assertEquals(0f, maxOffsetY, 0.001f)

        // Dragging bottom item DOWN by +150px should clamp to 0px (strict bottom boundary)
        dragOffsetY = (150f).coerceIn(minOffsetY, maxOffsetY)
        assertEquals(0f, dragOffsetY, 0.001f)
    }
}
