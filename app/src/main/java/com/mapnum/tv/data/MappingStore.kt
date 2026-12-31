package com.mapnum.tv.data

import android.content.Context
import android.view.KeyEvent
import com.mapnum.tv.model.KeyMapping
import com.mapnum.tv.model.TriggerMode
import com.mapnum.tv.util.KeyNameHelper
import org.json.JSONArray
import org.json.JSONObject

class MappingStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var masterEnabled: Boolean
        get() = prefs.getBoolean(KEY_MASTER_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_MASTER_ENABLED, value).apply()

    var skipInTextInput: Boolean
        get() = prefs.getBoolean(KEY_SKIP_IN_TEXT, true)
        set(value) = prefs.edit().putBoolean(KEY_SKIP_IN_TEXT, value).apply()

    var showLaunchToast: Boolean
        get() = prefs.getBoolean(KEY_SHOW_TOAST, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_TOAST, value).apply()

    var longPressMs: Long
        get() = prefs.getLong(KEY_LONG_PRESS_MS, 500L)
        set(value) = prefs.edit().putLong(KEY_LONG_PRESS_MS, value).apply()

    fun getAllMappings(): List<KeyMapping> {
        val savedMap = loadSavedMappings().associateBy { it.stableId() }.toMutableMap()
        val result = mutableListOf<KeyMapping>()

        // 1. Always include preset TCL remote keys (1..9, 0, Red, Green, Yellow, Blue)
        for (preset in defaultPresets()) {
            val existing = savedMap.remove(preset.stableId())
            if (existing != null) {
                result.add(existing.copy(isPreset = true))
            } else {
                result.add(preset)
            }
        }

        // 2. Append any custom captured remote keys
        result.addAll(savedMap.values)
        return result
    }

    fun getActiveAssignedMappings(): List<KeyMapping> {
        return loadSavedMappings().filter { it.isAssigned }
    }

    fun findMappingForKey(keyCode: Int, scanCode: Int): KeyMapping? {
        return loadSavedMappings().firstOrNull { it.isAssigned && it.matches(keyCode, scanCode) }
    }

    fun saveMapping(mapping: KeyMapping) {
        val list = loadSavedMappings().toMutableList()
        val idx = list.indexOfFirst { it.stableId() == mapping.stableId() }
        if (idx >= 0) {
            list[idx] = mapping
        } else {
            list.add(mapping)
        }
        persistMappings(list)
    }

    fun clearMapping(mapping: KeyMapping) {
        val list = loadSavedMappings().toMutableList()
        list.removeAll { it.stableId() == mapping.stableId() }
        persistMappings(list)
    }

    fun clearAllMappings() {
        prefs.edit().remove(KEY_MAPPINGS_JSON).apply()
    }

    private fun loadSavedMappings(): List<KeyMapping> {
        val raw = prefs.getString(KEY_MAPPINGS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<KeyMapping>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val keyCode = obj.optInt("keyCode", 0)
                val scanCode = obj.optInt("scanCode", 0)
                val label = obj.optString("keyLabel", KeyNameHelper.getDisplayName(keyCode, scanCode))
                list.add(
                    KeyMapping(
                        keyCode = keyCode,
                        scanCode = scanCode,
                        keyLabel = label,
                        packageName = obj.optString("packageName", ""),
                        appName = obj.optString("appName", ""),
                        triggerMode = TriggerMode.fromCode(obj.optString("triggerMode")),
                        isPreset = obj.optBoolean("isPreset", false)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistMappings(list: List<KeyMapping>) {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("keyCode", item.keyCode)
                put("scanCode", item.scanCode)
                put("keyLabel", item.keyLabel)
                put("packageName", item.packageName)
                put("appName", item.appName)
                put("triggerMode", item.triggerMode.code)
                put("isPreset", item.isPreset)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_MAPPINGS_JSON, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "mapnum_prefs"
        private const val KEY_MAPPINGS_JSON = "mappings_json"
        private const val KEY_MASTER_ENABLED = "master_enabled"
        private const val KEY_SKIP_IN_TEXT = "skip_in_text"
        private const val KEY_SHOW_TOAST = "show_toast"
        private const val KEY_LONG_PRESS_MS = "long_press_ms"

        private fun defaultPresets(): List<KeyMapping> {
            val codes = listOf(
                KeyEvent.KEYCODE_1,
                KeyEvent.KEYCODE_2,
                KeyEvent.KEYCODE_3,
                KeyEvent.KEYCODE_4,
                KeyEvent.KEYCODE_5,
                KeyEvent.KEYCODE_6,
                KeyEvent.KEYCODE_7,
                KeyEvent.KEYCODE_8,
                KeyEvent.KEYCODE_9,
                KeyEvent.KEYCODE_0,
                KeyEvent.KEYCODE_PROG_RED,
                KeyEvent.KEYCODE_PROG_GREEN,
                KeyEvent.KEYCODE_PROG_YELLOW,
                KeyEvent.KEYCODE_PROG_BLUE
            )
            return codes.map { code ->
                KeyMapping(
                    keyCode = code,
                    scanCode = 0,
                    keyLabel = KeyNameHelper.getDisplayName(code),
                    isPreset = true
                )
            }
        }
    }
}
