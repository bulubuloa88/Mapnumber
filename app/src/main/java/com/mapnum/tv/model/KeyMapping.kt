package com.mapnum.tv.model

enum class TriggerMode(val code: String) {
    SINGLE_PRESS("SINGLE"),
    LONG_PRESS("LONG");

    companion object {
        fun fromCode(code: String?): TriggerMode =
            entries.firstOrNull { it.code == code } ?: SINGLE_PRESS
    }
}

data class KeyMapping(
    val keyCode: Int,
    val scanCode: Int = 0,
    val keyLabel: String,
    val packageName: String = "",
    val appName: String = "",
    val triggerMode: TriggerMode = TriggerMode.SINGLE_PRESS,
    val isPreset: Boolean = false
) {
    val isAssigned: Boolean
        get() = packageName.isNotBlank()

    fun stableId(): String = if (keyCode != 0) "kc_$keyCode" else "sc_$scanCode"

    fun matches(eventKeyCode: Int, eventScanCode: Int): Boolean {
        return if (keyCode != 0) {
            eventKeyCode == keyCode
        } else {
            eventScanCode != 0 && eventScanCode == scanCode
        }
    }
}

data class InstalledApp(
    val packageName: String,
    val appName: String,
    val isTvApp: Boolean
)
