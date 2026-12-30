package ninja.unagi.scan

import android.app.ForegroundServiceStartNotAllowedException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import ninja.unagi.util.DebugLog
import ninja.unagi.util.PermissionsHelper

class ContinuousScanBootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
      return
    }
    if (!ContinuousScanPreferences.isEnabled(context) || !StartOnBootPreferences.isEnabled(context)) {
      DebugLog.log("Boot completed received; continuous scan autostart disabled")
      return
    }
    if (!PermissionsHelper.hasPermissions(context, continuousScanning = true)) {
      DebugLog.log(
        "Boot completed received; skipping continuous scan autostart due to missing permissions",
        level = Log.WARN
      )
      return
    }
    DebugLog.log("Boot completed received; starting continuous scan service")
    try {
      ContinuousScanService.start(context)
    } catch (e: SecurityException) {
      DebugLog.log(
        "Boot completed continuous scan autostart denied by permissions: ${e.message}",
        level = Log.WARN
      )
    } catch (e: IllegalStateException) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && e is ForegroundServiceStartNotAllowedException) {
        DebugLog.log(
          "Boot completed continuous scan autostart deferred by OS FGS restrictions: ${e.message}",
          level = Log.WARN
        )
      } else {
        DebugLog.log(
          "Boot completed continuous scan autostart failed: ${e.message}",
          level = Log.WARN
        )
      }
    }
  }
}
