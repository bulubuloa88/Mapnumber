package com.mapnum.tv.service

import android.os.Handler
import android.os.Looper

object KeyCaptureBus {

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    var isServiceConnected: Boolean = false

    @Volatile
    var onCaptureListener: ((keyCode: Int, scanCode: Int) -> Unit)? = null

    val isCapturing: Boolean
        get() = onCaptureListener != null

    fun dispatchCapturedKey(keyCode: Int, scanCode: Int): Boolean {
        val listener = onCaptureListener ?: return false
        mainHandler.post {
            listener.invoke(keyCode, scanCode)
        }
        return true
    }
}
