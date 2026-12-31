package com.mapnum.tv.ui

import android.app.Dialog
import android.content.ComponentName
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.KeyEvent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.mapnum.tv.R
import com.mapnum.tv.data.MappingStore
import com.mapnum.tv.databinding.ActivityMainBinding
import com.mapnum.tv.databinding.DialogAppPickerBinding
import com.mapnum.tv.databinding.DialogKeyCaptureBinding
import com.mapnum.tv.databinding.DialogKeyOptionsBinding
import com.mapnum.tv.databinding.DialogSettingsBinding
import com.mapnum.tv.model.KeyMapping
import com.mapnum.tv.model.TriggerMode
import com.mapnum.tv.service.KeyCaptureBus
import com.mapnum.tv.service.MapnumAccessibilityService
import com.mapnum.tv.util.AppLauncher
import com.mapnum.tv.util.KeyNameHelper
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var store: MappingStore
    private lateinit var adapter: KeyMappingAdapter
    private val bgExecutor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        store = MappingStore(this)

        adapter = KeyMappingAdapter(this) { mapping ->
            onKeyCardClicked(mapping)
        }

        binding.rvMappings.layoutManager = GridLayoutManager(this, 2)
        binding.rvMappings.adapter = adapter

        binding.btnAccessibility.setOnClickListener {
            openAccessibilitySettings()
        }

        binding.btnAddKey.setOnClickListener {
            showKeyCaptureDialog()
        }

        binding.btnToggleMaster.setOnClickListener {
            store.masterEnabled = !store.masterEnabled
            refreshStatusUI()
            val msg = if (store.masterEnabled) "MAPNUM đã BẬT" else "MAPNUM đã TẠM DỪNG"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        binding.btnSettings.setOnClickListener {
            showSettingsDialog()
        }

        refreshAll()
    }

    override fun onResume() {
        super.onResume()
        refreshStatusUI()
        refreshList()
    }

    override fun onDestroy() {
        KeyCaptureBus.onCaptureListener = null
        bgExecutor.shutdownNow()
        super.onDestroy()
    }

    private fun refreshAll() {
        refreshStatusUI()
        refreshList()
    }

    private fun refreshList() {
        val mappings = store.getAllMappings()
        adapter.submitList(mappings)
        val assignedCount = mappings.count { it.isAssigned }
        binding.tvListHeader.text =
            "Danh sách phím Remote ($assignedCount phím đã gán — Nhấn OK trên một phím để chọn ứng dụng)"
    }

    private fun refreshStatusUI() {
        val accessibilityOn = isAccessibilityServiceEnabled()
        val masterOn = store.masterEnabled

        binding.btnToggleMaster.text = if (masterOn) {
            getString(R.string.btn_toggle_on)
        } else {
            getString(R.string.btn_toggle_off)
        }

        when {
            !accessibilityOn -> {
                binding.tvServiceStatus.text = getString(R.string.status_inactive)
                binding.statusDot.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.tv_red))
            }
            !masterOn -> {
                binding.tvServiceStatus.text = getString(R.string.status_paused)
                binding.statusDot.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.tv_amber))
            }
            else -> {
                binding.tvServiceStatus.text = getString(R.string.status_active)
                binding.statusDot.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.tv_green))
            }
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        if (KeyCaptureBus.isServiceConnected) return true
        val expectedComponent = ComponentName(this, MapnumAccessibilityService::class.java)
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val componentStr = splitter.next()
            val enabledComponent = ComponentName.unflattenFromString(componentStr)
            if (enabledComponent != null && enabledComponent == expectedComponent) {
                return true
            }
        }
        return false
    }

    private fun openAccessibilitySettings() {
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
                Toast.makeText(
                    this,
                    "Hãy vào Hệ thống → Hỗ trợ tiếp cận → Bật MAPNUM",
                    Toast.LENGTH_LONG
                ).show()
            } catch (_: Exception) {
                Toast.makeText(
                    this,
                    "Không thể mở Cài đặt TV tự động",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun onKeyCardClicked(mapping: KeyMapping) {
        if (!mapping.isAssigned) {
            showAppPickerDialog(mapping)
        } else {
            showKeyOptionsDialog(mapping)
        }
    }

    private fun showKeyOptionsDialog(mapping: KeyMapping) {
        val dialog = Dialog(this, R.style.Theme_MapnumTV_Dialog)
        val dBinding = DialogKeyOptionsBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)

        dBinding.tvOptionTitle.text = mapping.keyLabel
        dBinding.tvOptionSubtitle.text = "Đang gán: ${mapping.appName.ifBlank { mapping.packageName }}"

        fun updateTriggerButtonText(mode: TriggerMode) {
            val label = when (mode) {
                TriggerMode.SINGLE_PRESS -> "Kiểu kích hoạt: Nhấn 1 lần (Nhấn OK để đổi)"
                TriggerMode.LONG_PRESS -> "Kiểu kích hoạt: Nhấn giữ 0.5s (Nhấn OK để đổi)"
            }
            dBinding.btnOptToggleTrigger.text = label
        }

        var current = mapping
        updateTriggerButtonText(current.triggerMode)

        dBinding.btnOptChooseApp.setOnClickListener {
            dialog.dismiss()
            showAppPickerDialog(current)
        }

        dBinding.btnOptToggleTrigger.setOnClickListener {
            val nextMode = if (current.triggerMode == TriggerMode.SINGLE_PRESS) {
                TriggerMode.LONG_PRESS
            } else {
                TriggerMode.SINGLE_PRESS
            }
            current = current.copy(triggerMode = nextMode)
            store.saveMapping(current)
            updateTriggerButtonText(nextMode)
            refreshList()
        }

        dBinding.btnOptClear.setOnClickListener {
            store.clearMapping(current)
            refreshList()
            dialog.dismiss()
            Toast.makeText(this, "Đã xóa gán ${current.keyLabel}", Toast.LENGTH_SHORT).show()
        }

        dBinding.btnOptClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
        dBinding.btnOptChooseApp.requestFocus()
    }

    private fun showAppPickerDialog(mapping: KeyMapping) {
        val dialog = Dialog(this, R.style.Theme_MapnumTV_Dialog)
        val dBinding = DialogAppPickerBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)

        dBinding.tvPickerTitle.text = "Chọn ứng dụng cho ${mapping.keyLabel}"
        dBinding.tvPickerSubtitle.text = "Đang tải danh sách ứng dụng trên TV..."

        val appAdapter = AppPickerAdapter(this) { app ->
            val updated = mapping.copy(
                packageName = app.packageName,
                appName = app.appName
            )
            store.saveMapping(updated)
            refreshList()
            dialog.dismiss()
            Toast.makeText(
                this,
                "Đã gán ${mapping.keyLabel} → ${app.appName}",
                Toast.LENGTH_SHORT
            ).show()
        }

        dBinding.rvApps.layoutManager = LinearLayoutManager(this)
        dBinding.rvApps.adapter = appAdapter

        dBinding.btnCancelPicker.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()

        bgExecutor.execute {
            val apps = AppLauncher.getInstalledApps(this)
            runOnUiThread {
                if (!dialog.isShowing) return@runOnUiThread
                dBinding.tvPickerSubtitle.text = "Tìm thấy ${apps.size} ứng dụng — Nhấn OK để chọn"
                appAdapter.submitList(apps)
                dBinding.rvApps.post {
                    dBinding.rvApps.getChildAt(0)?.requestFocus()
                }
            }
        }
    }

    private fun showKeyCaptureDialog() {
        val dialog = Dialog(this, R.style.Theme_MapnumTV_Dialog)
        val dBinding = DialogKeyCaptureBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)

        var capturedKeyCode = -1
        var capturedScanCode = 0

        fun handleCapturedKey(keyCode: Int, scanCode: Int) {
            if (KeyNameHelper.isProtectedKey(keyCode)) {
                dBinding.tvCapturedKeyInfo.text =
                    "Không thể gán phím điều hướng/hệ thống (${KeyNameHelper.getDisplayName(keyCode, scanCode)})"
                dBinding.btnCaptureConfirm.isEnabled = false
                return
            }

            capturedKeyCode = keyCode
            capturedScanCode = scanCode
            val displayName = KeyNameHelper.getDisplayName(keyCode, scanCode)
            dBinding.tvCapturedKeyInfo.text = "$displayName\n(keyCode=$keyCode, scanCode=$scanCode)"
            dBinding.btnCaptureConfirm.isEnabled = true
            dBinding.btnCaptureConfirm.requestFocus()
        }

        // Capture via AccessibilityService when enabled (captures vendor TCL keys too)
        KeyCaptureBus.onCaptureListener = { kc, sc ->
            if (dialog.isShowing) {
                handleCapturedKey(kc, sc)
            }
        }

        // Fallback capture directly inside Dialog when AccessibilityService is not yet enabled
        dialog.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    dialog.dismiss()
                    return@setOnKeyListener true
                }
                // Allow navigating Cancel/Confirm buttons with DPAD once captured
                if (KeyNameHelper.isProtectedKey(keyCode)) {
                    return@setOnKeyListener false
                }
                handleCapturedKey(keyCode, event.scanCode)
                return@setOnKeyListener true
            }
            false
        }

        dialog.setOnDismissListener {
            KeyCaptureBus.onCaptureListener = null
        }

        dBinding.btnCaptureCancel.setOnClickListener {
            dialog.dismiss()
        }

        dBinding.btnCaptureConfirm.setOnClickListener {
            if (capturedKeyCode >= 0) {
                val existing = store.getAllMappings().firstOrNull {
                    it.matches(capturedKeyCode, capturedScanCode)
                }
                val target = existing ?: KeyMapping(
                    keyCode = capturedKeyCode,
                    scanCode = capturedScanCode,
                    keyLabel = KeyNameHelper.getDisplayName(capturedKeyCode, capturedScanCode),
                    isPreset = false
                )
                dialog.dismiss()
                showAppPickerDialog(target)
            }
        }

        dialog.show()
    }

    private fun showSettingsDialog() {
        val dialog = Dialog(this, R.style.Theme_MapnumTV_Dialog)
        val dBinding = DialogSettingsBinding.inflate(layoutInflater)
        dialog.setContentView(dBinding.root)

        fun updateLabels() {
            dBinding.btnSettingSkipInput.text =
                "Không chặn phím số khi đang nhập văn bản: ${if (store.skipInTextInput) "BẬT" else "TẮT"}"
            dBinding.btnSettingToast.text =
                "Hiện thông báo nhỏ khi mở ứng dụng: ${if (store.showLaunchToast) "BẬT" else "TẮT"}"
        }

        updateLabels()

        dBinding.btnSettingSkipInput.setOnClickListener {
            store.skipInTextInput = !store.skipInTextInput
            updateLabels()
        }

        dBinding.btnSettingToast.setOnClickListener {
            store.showLaunchToast = !store.showLaunchToast
            updateLabels()
        }

        dBinding.btnSettingResetAll.setOnClickListener {
            store.clearAllMappings()
            refreshList()
            Toast.makeText(this, "Đã xóa toàn bộ cấu hình phím", Toast.LENGTH_SHORT).show()
        }

        dBinding.btnSettingClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
        dBinding.btnSettingClose.requestFocus()
    }
}
