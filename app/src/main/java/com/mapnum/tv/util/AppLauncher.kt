package com.mapnum.tv.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.widget.Toast
import com.mapnum.tv.model.InstalledApp

object AppLauncher {

    /**
     * Loads all launchable applications installed on the Android TV / Google TV,
     * combining Leanback TV apps and standard Android apps.
     */
    fun getInstalledApps(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val map = LinkedHashMap<String, InstalledApp>()

        // 1. Query Android TV / Leanback launcher apps first
        val tvIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val tvResolveList = queryActivitiesCompat(pm, tvIntent)
        for (ri in tvResolveList) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == selfPkg) continue
            val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            map[pkg] = InstalledApp(pkg, label, isTvApp = true)
        }

        // 2. Query standard launcher apps (for sideloaded apps on TCL TV)
        val stdIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val stdResolveList = queryActivitiesCompat(pm, stdIntent)
        for (ri in stdResolveList) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == selfPkg || map.containsKey(pkg)) continue
            val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            map[pkg] = InstalledApp(pkg, label, isTvApp = false)
        }

        return map.values.sortedWith(
            compareByDescending<InstalledApp> { it.isTvApp }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.appName }
        )
    }

    fun loadAppIcon(context: Context, packageName: String): Drawable? {
        if (packageName.isBlank()) return null
        return try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Launches the target app reliably on Android 12, 13, 14 from an AccessibilityService.
     */
    fun launchApp(context: Context, packageName: String, appName: String, showToast: Boolean): Boolean {
        val pm = context.packageManager
        val launchIntent: Intent? =
            pm.getLeanbackLaunchIntentForPackage(packageName)
                ?: pm.getLaunchIntentForPackage(packageName)

        if (launchIntent == null) {
            Toast.makeText(
                context,
                "MAPNUM: Không tìm thấy ứng dụng $appName",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        )

        return try {
            context.startActivity(launchIntent)
            if (showToast) {
                Toast.makeText(context, "MAPNUM: Mở $appName", Toast.LENGTH_SHORT).show()
            }
            true
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "MAPNUM: Không thể mở $appName",
                Toast.LENGTH_SHORT
            ).show()
            false
        }
    }

    @Suppress("DEPRECATION")
    private fun queryActivitiesCompat(pm: PackageManager, intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            pm.queryIntentActivities(intent, 0)
        }
}
