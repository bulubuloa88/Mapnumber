package com.mapnum.tv.util

import android.view.KeyEvent

object KeyNameHelper {

    /**
     * Critical navigation / system keys that must NOT be remapped so the user
     * can never lose control of their TCL Google TV / Android TV.
     */
    private val PROTECTED_KEY_CODES = setOf(
        KeyEvent.KEYCODE_DPAD_UP,
        KeyEvent.KEYCODE_DPAD_DOWN,
        KeyEvent.KEYCODE_DPAD_LEFT,
        KeyEvent.KEYCODE_DPAD_RIGHT,
        KeyEvent.KEYCODE_DPAD_CENTER,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_BACK,
        KeyEvent.KEYCODE_HOME,
        KeyEvent.KEYCODE_POWER,
        KeyEvent.KEYCODE_SLEEP,
        KeyEvent.KEYCODE_WAKEUP,
        KeyEvent.KEYCODE_VOLUME_UP,
        KeyEvent.KEYCODE_VOLUME_DOWN,
        KeyEvent.KEYCODE_VOLUME_MUTE,
        KeyEvent.KEYCODE_ASSIST,
        KeyEvent.KEYCODE_VOICE_ASSIST
    )

    fun isProtectedKey(keyCode: Int): Boolean = keyCode in PROTECTED_KEY_CODES

    fun isNumberKey(keyCode: Int): Boolean =
        keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 ||
            keyCode in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9

    fun getDisplayName(keyCode: Int, scanCode: Int = 0): String {
        return when (keyCode) {
            KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_NUMPAD_0 -> "Phím số 0"
            KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_NUMPAD_1 -> "Phím số 1"
            KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_NUMPAD_2 -> "Phím số 2"
            KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_NUMPAD_3 -> "Phím số 3"
            KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_NUMPAD_4 -> "Phím số 4"
            KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_NUMPAD_5 -> "Phím số 5"
            KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_NUMPAD_6 -> "Phím số 6"
            KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_NUMPAD_7 -> "Phím số 7"
            KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_NUMPAD_8 -> "Phím số 8"
            KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_NUMPAD_9 -> "Phím số 9"
            KeyEvent.KEYCODE_PROG_RED -> "Phím Đỏ"
            KeyEvent.KEYCODE_PROG_GREEN -> "Phím Xanh lá"
            KeyEvent.KEYCODE_PROG_YELLOW -> "Phím Vàng"
            KeyEvent.KEYCODE_PROG_BLUE -> "Phím Xanh dương"
            KeyEvent.KEYCODE_INFO -> "Phím Info"
            KeyEvent.KEYCODE_GUIDE -> "Phím Guide / EPG"
            KeyEvent.KEYCODE_MENU -> "Phím Menu"
            KeyEvent.KEYCODE_SETTINGS -> "Phím Cài đặt"
            KeyEvent.KEYCODE_TV_INPUT -> "Phím Nguồn (Input)"
            KeyEvent.KEYCODE_TV -> "Phím Live TV"
            KeyEvent.KEYCODE_BOOKMARK -> "Phím Bookmark"
            KeyEvent.KEYCODE_CAPTIONS -> "Phím Phụ đề (CC)"
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> "Phím Play / Pause"
            KeyEvent.KEYCODE_MEDIA_REWIND -> "Phím Tua lùi"
            KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> "Phím Tua tới"
            KeyEvent.KEYCODE_MEDIA_STOP -> "Phím Stop"
            KeyEvent.KEYCODE_CHANNEL_UP -> "Phím Kênh +"
            KeyEvent.KEYCODE_CHANNEL_DOWN -> "Phím Kênh -"
            KeyEvent.KEYCODE_LAST_CHANNEL -> "Phím Kênh trước"
            KeyEvent.KEYCODE_UNKNOWN -> "Phím Remote (Scan #$scanCode)"
            else -> {
                val raw = KeyEvent.keyCodeToString(keyCode).removePrefix("KEYCODE_")
                "Phím $raw"
            }
        }
    }

    fun getShortBadge(keyCode: Int, scanCode: Int = 0): String {
        return when (keyCode) {
            KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_NUMPAD_0 -> "0"
            KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_NUMPAD_1 -> "1"
            KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_NUMPAD_2 -> "2"
            KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_NUMPAD_3 -> "3"
            KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_NUMPAD_4 -> "4"
            KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_NUMPAD_5 -> "5"
            KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_NUMPAD_6 -> "6"
            KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_NUMPAD_7 -> "7"
            KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_NUMPAD_8 -> "8"
            KeyEvent.KEYCODE_9, KeyEvent.KEYCODE_NUMPAD_9 -> "9"
            KeyEvent.KEYCODE_PROG_RED -> "ĐỎ"
            KeyEvent.KEYCODE_PROG_GREEN -> "X.LÁ"
            KeyEvent.KEYCODE_PROG_YELLOW -> "VÀNG"
            KeyEvent.KEYCODE_PROG_BLUE -> "X.DƯƠNG"
            KeyEvent.KEYCODE_UNKNOWN -> "SC$scanCode"
            else -> {
                val raw = KeyEvent.keyCodeToString(keyCode).removePrefix("KEYCODE_")
                if (raw.length <= 6) raw else raw.take(6)
            }
        }
    }
}
