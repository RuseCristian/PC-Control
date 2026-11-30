package com.example.pccontrol.model.control

enum class ControlSectionType(
    val id: String,
    val title: String,
    val description: String
) {
    CONNECTION_INFO(
        id = "connection_info",
        title = "Connection Info",
        description = "Host IP, SSH user, local address, and MAC address metadata"
    ),
    QUICK_ACTIONS(
        id = "quick_actions",
        title = "Quick Actions",
        description = "Customizable grid of SSH command buttons"
    ),
    MEDIA_CONTROL(
        id = "media_control",
        title = "Media & Volume Control",
        description = "Playback controls, volume slider, and audio output switcher"
    ),
    POWER_TOYS(
        id = "power_toys",
        title = "Power Toys Tools",
        description = "File browser/editor, process viewer/killer, and interactive terminal"
    ),
    LIVE_METRICS(
        id = "live_metrics",
        title = "Live Metrics",
        description = "Real-time CPU load, RAM usage, and storage bars"
    )
}
