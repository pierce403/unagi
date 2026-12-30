package ninja.unagi.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

object BatteryOptimizationHelper {
  fun canRequestExemption(): Boolean {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
  }

  fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    if (!canRequestExemption()) {
      return true
    }
    val powerManager = context.getSystemService(PowerManager::class.java) ?: return false
    return powerManager.isIgnoringBatteryOptimizations(context.packageName)
  }

  fun requestIntent(context: Context): Intent? {
    if (!canRequestExemption()) {
      return null
    }
    val batterySettingsIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
    if (batterySettingsIntent.resolveActivity(context.packageManager) != null) {
      return batterySettingsIntent
    }
    return Intent(
      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
      Uri.parse("package:${context.packageName}")
    )
  }
}
