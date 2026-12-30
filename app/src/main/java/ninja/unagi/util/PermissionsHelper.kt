package ninja.unagi.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import ninja.unagi.scan.PermissionDenialState
import ninja.unagi.scan.PermissionStatus

object PermissionsHelper {
  private const val PREFS_NAME = "unagi_permissions"
  private const val KEY_SCAN_PERMISSION_REQUESTED = "scan_permission_requested"

  fun requiredPermissions(@Suppress("UNUSED_PARAMETER") continuousScanning: Boolean = false): List<String> {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      listOf(
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
      )
    } else {
      listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
      )
    }
  }

  fun foregroundPermissions(continuousScanning: Boolean = false): List<String> {
    return requiredPermissions(continuousScanning)
  }

  fun missingPermissions(context: Context, continuousScanning: Boolean = false): List<String> {
    return requiredPermissions(continuousScanning).filter { permission ->
      ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
    }
  }

  fun hasPermissions(context: Context, continuousScanning: Boolean = false): Boolean {
    return missingPermissions(context, continuousScanning).isEmpty()
  }

  fun markPermissionRequestAttempted(context: Context) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putBoolean(KEY_SCAN_PERMISSION_REQUESTED, true)
      .apply()
  }

  fun shouldOpenAppSettings(activity: Activity, continuousScanning: Boolean = false): Boolean {
    val missing = missingPermissions(activity, continuousScanning)
    if (missing.isEmpty()) {
      return false
    }

    val prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val hasRequestedBefore = prefs.getBoolean(KEY_SCAN_PERMISSION_REQUESTED, false)

    return hasRequestedBefore && missing.any { permission ->
      !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }
  }

  fun classifyMissingPermissions(
    activity: Activity,
    continuousScanning: Boolean = false
  ): List<PermissionStatus> {
    val missing = missingPermissions(activity, continuousScanning)
    if (missing.isEmpty()) return emptyList()

    val prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val scanRequested = prefs.getBoolean(KEY_SCAN_PERMISSION_REQUESTED, false)

    return missing.mapNotNull { permission ->
      val label = permissionLabel(permission) ?: return@mapNotNull null
      val denialState = when {
        !scanRequested -> PermissionDenialState.NOT_REQUESTED
        ActivityCompat.shouldShowRequestPermissionRationale(activity, permission) ->
          PermissionDenialState.DENIED_CAN_ASK
        else -> PermissionDenialState.PERMANENTLY_DENIED
      }
      PermissionStatus(permission = permission, label = label, denialState = denialState)
    }
  }

  private fun permissionLabel(permission: String): String? {
    return when (permission) {
      Manifest.permission.BLUETOOTH_SCAN,
      Manifest.permission.BLUETOOTH_CONNECT -> "Nearby devices"
      Manifest.permission.ACCESS_FINE_LOCATION,
      Manifest.permission.ACCESS_COARSE_LOCATION -> "Location"
      else -> null
    }
  }

  fun missingPermissionLabels(context: Context, continuousScanning: Boolean = false): List<String> {
    return missingPermissions(context, continuousScanning)
      .mapNotNull { permissionLabel(it) }
      .distinct()
  }

  fun isLocationServicesRequired(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.S
  }

  fun isLocationServicesEnabled(context: Context): Boolean {
    if (!isLocationServicesRequired()) {
      return true
    }

    val manager = context.getSystemService(LocationManager::class.java) ?: return false
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      manager.isLocationEnabled
    } else {
      @Suppress("DEPRECATION")
      manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
        manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }
  }
}
