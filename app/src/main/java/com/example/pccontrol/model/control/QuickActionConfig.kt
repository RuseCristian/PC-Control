package com.example.pccontrol.model.control

import java.util.UUID

data class QuickActionConfig(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val command: String,
    val iconName: String = "Power",
    val colorHex: String = "#EF4444",
    val requireConfirmation: Boolean = true,
    val displayOrder: Int = 0
)
