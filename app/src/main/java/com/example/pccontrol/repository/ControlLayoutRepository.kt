package com.example.pccontrol.repository

import android.content.Context
import com.example.pccontrol.model.control.ControlScreenConfig
import com.example.pccontrol.model.control.ControlSectionConfig
import com.example.pccontrol.model.control.ControlSectionType
import com.example.pccontrol.model.control.QuickActionConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

class ControlLayoutRepository(context: Context? = null) {

    private val prefs = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _configs = MutableStateFlow(loadConfigs())
    val configs: StateFlow<Map<String, ControlScreenConfig>> = _configs.asStateFlow()

    private fun loadConfigs(): Map<String, ControlScreenConfig> {
        val stored = prefs?.getString(KEY_LAYOUTS, null) ?: return emptyMap()
        val result = mutableMapOf<String, ControlScreenConfig>()
        return try {
            val root = JSONObject(stored)
            root.keys().forEach { pcId ->
                val json = root.getJSONObject(pcId)
                val sections = mutableListOf<ControlSectionConfig>()
                json.optJSONArray("sections")?.let { array ->
                    for (index in 0 until array.length()) {
                        val item = array.getJSONObject(index)
                        val type = try {
                            ControlSectionType.valueOf(item.optString("type"))
                        } catch (_: Exception) {
                            ControlSectionType.entries.firstOrNull { it.id == item.optString("type") }
                        }
                        if (type != null) {
                            sections += ControlSectionConfig(
                                type = type,
                                isVisible = item.optBoolean("isVisible", true),
                                displayOrder = item.optInt("displayOrder", sections.size)
                            )
                        }
                    }
                }
                val actions = mutableListOf<QuickActionConfig>()
                json.optJSONArray("quickActions")?.let { array ->
                    for (index in 0 until array.length()) {
                        val item = array.getJSONObject(index)
                        actions += QuickActionConfig(
                            id = item.optString("id"),
                            label = item.optString("label", ""),
                            command = item.optString("command", ""),
                            iconName = item.optString("iconName", "Power"),
                            colorHex = item.optString("colorHex", "#EF4444"),
                            requireConfirmation = item.optBoolean("requireConfirmation", true),
                            displayOrder = item.optInt("displayOrder", actions.size)
                        )
                    }
                }
                result[pcId] = ControlScreenConfig(
                    pcId = pcId,
                    sections = if (sections.isEmpty()) ControlScreenConfig.defaultSections() else sections.sortedBy { it.displayOrder },
                    quickActions = if (actions.isEmpty()) ControlScreenConfig.defaultQuickActions() else actions.sortedBy { it.displayOrder }
                )
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun persistConfigs(configs: Map<String, ControlScreenConfig>) {
        val prefs = prefs ?: return
        val root = JSONObject()
        configs.forEach { (pcId, config) ->
            val sections = JSONArray()
            config.sections.sortedBy { it.displayOrder }.forEach { section ->
                sections.put(JSONObject().apply {
                    put("type", section.type.name)
                    put("isVisible", section.isVisible)
                    put("displayOrder", section.displayOrder)
                })
            }
            val actions = JSONArray()
            config.quickActions.sortedBy { it.displayOrder }.forEach { action ->
                actions.put(JSONObject().apply {
                    put("id", action.id)
                    put("label", action.label)
                    put("command", action.command)
                    put("iconName", action.iconName)
                    put("colorHex", action.colorHex)
                    put("requireConfirmation", action.requireConfirmation)
                    put("displayOrder", action.displayOrder)
                })
            }
            root.put(pcId, JSONObject().apply {
                put("sections", sections)
                put("quickActions", actions)
            })
        }
        prefs.edit().putString(KEY_LAYOUTS, root.toString()).apply()
    }

    fun getConfig(pcId: String): ControlScreenConfig {
        return _configs.value[pcId] ?: ControlScreenConfig(pcId = pcId).also { newConfig ->
            _configs.update { current -> (current + (pcId to newConfig)).also(::persistConfigs) }
        }
    }

    fun updateConfig(config: ControlScreenConfig) {
        _configs.update { current -> (current + (config.pcId to config)).also(::persistConfigs) }
    }

    fun deleteConfig(pcId: String) {
        _configs.update { current -> (current - pcId).also(::persistConfigs) }
    }

    fun updateSections(pcId: String, sections: List<ControlSectionConfig>) {
        val currentConfig = getConfig(pcId)
        val orderedSections = sections.mapIndexed { index, sec -> sec.copy(displayOrder = index) }
        updateConfig(currentConfig.copy(sections = orderedSections))
    }

    fun addSection(pcId: String, sectionType: ControlSectionType) {
        val currentConfig = getConfig(pcId)
        if (currentConfig.sections.any { it.type == sectionType }) {
            val updated = currentConfig.sections.map { if (it.type == sectionType) it.copy(isVisible = true) else it }
            updateSections(pcId, updated)
        } else {
            val newSection = ControlSectionConfig(type = sectionType, isVisible = true, displayOrder = currentConfig.sections.size)
            updateSections(pcId, currentConfig.sections + newSection)
        }
    }

    fun removeSection(pcId: String, sectionType: ControlSectionType) {
        val currentConfig = getConfig(pcId)
        updateSections(pcId, currentConfig.sections.filterNot { it.type == sectionType })
    }

    fun moveSectionUp(pcId: String, index: Int) {
        if (index <= 0) return
        val currentConfig = getConfig(pcId)
        val mutable = currentConfig.sections.toMutableList()
        val temp = mutable[index]
        mutable[index] = mutable[index - 1]
        mutable[index - 1] = temp
        updateSections(pcId, mutable)
    }

    fun moveSectionDown(pcId: String, index: Int) {
        val currentConfig = getConfig(pcId)
        if (index >= currentConfig.sections.size - 1) return
        val mutable = currentConfig.sections.toMutableList()
        val temp = mutable[index]
        mutable[index] = mutable[index + 1]
        mutable[index + 1] = temp
        updateSections(pcId, mutable)
    }

    fun updateQuickActions(pcId: String, actions: List<QuickActionConfig>) {
        val currentConfig = getConfig(pcId)
        val orderedActions = actions.mapIndexed { index, act -> act.copy(displayOrder = index) }
        updateConfig(currentConfig.copy(quickActions = orderedActions))
    }

    fun addQuickAction(pcId: String, action: QuickActionConfig) {
        val currentConfig = getConfig(pcId)
        updateConfig(currentConfig.copy(quickActions = currentConfig.quickActions + action.copy(displayOrder = currentConfig.quickActions.size)))
    }

    fun updateQuickAction(pcId: String, action: QuickActionConfig) {
        val currentConfig = getConfig(pcId)
        updateConfig(currentConfig.copy(quickActions = currentConfig.quickActions.map { if (it.id == action.id) action else it }))
    }

    fun deleteQuickAction(pcId: String, actionId: String) {
        val currentConfig = getConfig(pcId)
        updateQuickActions(pcId, currentConfig.quickActions.filterNot { it.id == actionId })
    }

    fun moveQuickActionLeft(pcId: String, index: Int) {
        if (index <= 0) return
        val currentConfig = getConfig(pcId)
        val mutable = currentConfig.quickActions.toMutableList()
        val temp = mutable[index]
        mutable[index] = mutable[index - 1]
        mutable[index - 1] = temp
        updateQuickActions(pcId, mutable)
    }

    fun moveQuickActionRight(pcId: String, index: Int) {
        val currentConfig = getConfig(pcId)
        if (index >= currentConfig.quickActions.size - 1) return
        val mutable = currentConfig.quickActions.toMutableList()
        val temp = mutable[index]
        mutable[index] = mutable[index + 1]
        mutable[index + 1] = temp
        updateQuickActions(pcId, mutable)
    }

    companion object {
        private const val PREFS_NAME = "pc_control_preferences"
        private const val KEY_LAYOUTS = "control_layout_configs"
    }
}
