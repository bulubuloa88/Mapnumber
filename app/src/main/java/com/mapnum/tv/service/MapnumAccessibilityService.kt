package com.mapnum.tv.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.mapnum.tv.data.MappingStore
import com.mapnum.tv.model.KeyMapping
import com.mapnum.tv.model.TriggerMode
import com.mapnum.tv.util.AppLauncher
import com.mapnum.tv.util.KeyNameHelper

/**
 * Core AccessibilityService for MAPNUM on TCL Google TV / Android TV (Android 12, 13, 14).
 * Listens to hardware remote key events via flagRequestFilterKeyEvents and launches mapped apps.
 */
class MapnumAccessibilityService : AccessibilityService() {

    private lateinit var store: MappingStore
    private val mainHandler = Handler(Looper.getMainLooper())

    // Tracks keys consumed on ACTION_DOWN so their corresponding ACTION_UP is also consumed
    private val consumedKeys = HashSet<String>()

    // Tracks pending long-press runnable
    private var pendingLongPressKeyId: String? = null
    private var pendingLongPressRunnable: Runnable? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        store = MappingStore(this)
        KeyCaptureBus.isServiceConnected = true

        // Reinforce key event filtering at runtime (important on some TCL Android TV 12/13/14 builds)
        serviceInfo = (serviceInfo ?: AccessibilityServiceInfo()).apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            notificationTimeout = 100
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Not needed for key remapping; kept minimal for zero TV UI lag.
    }

    override fun onInterrupt() {
        cancelPendingLongPress()
        consumedKeys.clear()
    }

    override fun onDestroy() {
        KeyCaptureBus.isServiceConnected = false
        cancelPendingLongPress()
        consumedKeys.clear()
        super.onDestroy()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val keyCode = event.keyCode
        val scanCode = event.scanCode

        // 1. If MAPNUM UI is actively capturing a remote key, forward non-protected keys to the capture dialog
        if (KeyCaptureBus.isCapturing) {
            if (KeyNameHelper.isProtectedKey(keyCode)) {
                return false // Keep DPAD / OK / BACK working so user can confirm or cancel the dialog
            }
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                KeyCaptureBus.dispatchCapturedKey(keyCode, scanCode)
            }
            return true
        }

        // 2. Respect master on/off switch
        if (!::store.isInitialized) {
            store = MappingStore(this)
        }
        if (!store.masterEnabled) {
            return false
        }

        // 3. Never intercept critical navigation keys
        if (KeyNameHelper.isProtectedKey(keyCode)) {
            return false
        }

        // 4. Check if this key is mapped to an app
        val mapping = store.findMappingForKey(keyCode, scanCode) ?: return false

        // 5. Optional safeguard: do not hijack number keys while typing in an EditText (Wi-Fi/Search/PIN)
        if (store.skipInTextInput && KeyNameHelper.isNumberKey(keyCode) && isTextInputFocused()) {
            return false
        }

        val keyId = mapping.stableId()

        return when (mapping.triggerMode) {
            TriggerMode.SINGLE_PRESS -> handleSinglePress(event, mapping, keyId)
            TriggerMode.LONG_PRESS -> handleLongPress(event, mapping, keyId)
        }
    }

    private fun handleSinglePress(event: KeyEvent, mapping: KeyMapping, keyId: String): Boolean {
        return when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    consumedKeys.add(keyId)
                    launchMappedApp(mapping)
                }
                true
            }
            KeyEvent.ACTION_UP -> {
                consumedKeys.remove(keyId)
                true
            }
            else -> false
        }
    }

    private fun handleLongPress(event: KeyEvent, mapping: KeyMapping, keyId: String): Boolean {
        return when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    cancelPendingLongPress()
                    consumedKeys.add(keyId)
                    pendingLongPressKeyId = keyId
                    val runnable = Runnable {
                        pendingLongPressKeyId = null
                        pendingLongPressRunnable = null
                        launchMappedApp(mapping)
                    }
                    pendingLongPressRunnable = runnable
                    mainHandler.postDelayed(runnable, store.longPressMs)
                }
                true
            }
            KeyEvent.ACTION_UP -> {
                if (pendingLongPressKeyId == keyId) {
                    cancelPendingLongPress()
                }
                consumedKeys.remove(keyId)
                true
            }
            else -> false
        }
    }

    private fun cancelPendingLongPress() {
        pendingLongPressRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingLongPressRunnable = null
        pendingLongPressKeyId = null
    }

    private fun launchMappedApp(mapping: KeyMapping) {
        mainHandler.post {
            AppLauncher.launchApp(
                context = this,
                packageName = mapping.packageName,
                appName = mapping.appName.ifBlank { mapping.packageName },
                showToast = store.showLaunchToast
            )
        }
    }

    private fun isTextInputFocused(): Boolean {
        return try {
            val root = rootInActiveWindow ?: return false
            val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
            focused.isEditable
        } catch (_: Exception) {
            false
        }
    }
}
