package com.example.edgelight

import android.content.Context
import android.provider.Settings
import android.text.TextUtils

object NotificationPermissionHelper {

    fun hasPermission(context: Context): Boolean {
        val pkgName = context.packageName
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        )
        return !TextUtils.isEmpty(flat) && flat!!.contains(pkgName)
    }

    fun openSettings(context: Context) {
        val intent = android.content.Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }
}
