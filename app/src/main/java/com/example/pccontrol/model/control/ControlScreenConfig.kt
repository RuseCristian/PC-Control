package com.example.pccontrol.model.control

data class ControlSectionConfig(
    val type: ControlSectionType,
    val isVisible: Boolean = true,
    val displayOrder: Int = 0
)

data class ControlScreenConfig(
    val pcId: String,
    val sections: List<ControlSectionConfig> = defaultSections(),
    val quickActions: List<QuickActionConfig> = defaultQuickActions()
) {
    companion object {
        fun defaultSections(): List<ControlSectionConfig> {
            return listOf(
                ControlSectionConfig(type = ControlSectionType.CONNECTION_INFO, isVisible = true, displayOrder = 0),
                ControlSectionConfig(type = ControlSectionType.QUICK_ACTIONS, isVisible = true, displayOrder = 1),
                ControlSectionConfig(type = ControlSectionType.MEDIA_CONTROL, isVisible = true, displayOrder = 2),
                ControlSectionConfig(type = ControlSectionType.POWER_TOYS, isVisible = true, displayOrder = 3),
                ControlSectionConfig(type = ControlSectionType.LIVE_METRICS, isVisible = true, displayOrder = 4)
            )
        }

        fun defaultQuickActions(): List<QuickActionConfig> {
            return listOf(
                QuickActionConfig(
                    id = "qa_shutdown",
                    label = "Shut Down",
                    command = "shutdown /s /t 0",
                    iconName = "Power",
                    colorHex = "#EF4444",
                    requireConfirmation = true,
                    displayOrder = 0
                ),
                QuickActionConfig(
                    id = "qa_restart",
                    label = "Restart",
                    command = "shutdown /r /t 0",
                    iconName = "Refresh",
                    colorHex = "#F59E0B",
                    requireConfirmation = true,
                    displayOrder = 1
                ),
                QuickActionConfig(
                    id = "qa_wake",
                    label = "Wake",
                    command = "WAKE",
                    iconName = "Bolt",
                    colorHex = "#10B981",
                    requireConfirmation = false,
                    displayOrder = 2
                ),
                QuickActionConfig(
                    id = "qa_lock",
                    label = "Lock",
                    command = "rundll32.exe user32.dll,LockWorkStation",
                    iconName = "Lock",
                    colorHex = "#00F0FF",
                    requireConfirmation = false,
                    displayOrder = 3
                ),
                QuickActionConfig(
                    id = "qa_sleep",
                    label = "Sleep",
                    command = "rundll32.exe powrprof.dll,SetSuspendState 0,1,0",
                    iconName = "Power",
                    colorHex = "#8B5CF6",
                    requireConfirmation = true,
                    displayOrder = 4
                ),
                QuickActionConfig(
                    id = "qa_hibernate",
                    label = "Hibernate",
                    command = "shutdown /h",
                    iconName = "Cpu",
                    colorHex = "#06B6D4",
                    requireConfirmation = true,
                    displayOrder = 5
                )
            )
        }
    }
}
