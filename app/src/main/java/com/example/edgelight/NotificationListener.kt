package com.example.edgelight

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class NotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("NotificationListener", "✅ Listener connected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        Log.d("NotificationListener", "📩 Notification from: ${sbn?.packageName}")

        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val locked = km.isKeyguardLocked

        if (!locked) {
            Log.d("NotificationListener", "🔓 Device unlocked — ignoring (you asked for lock-only).")
            return
        }

        // Ensure overlay permission (quick check)
        if (!Settings.canDrawOverlays(applicationContext)) {
            Log.w("NotificationListener", "⚠️ Overlay permission not granted — open settings in app.")
            return
        }

        try {
            val activityIntent = Intent(applicationContext, EdgeLightingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("durationMs", 5000) // 5s default
            }
            applicationContext.startActivity(activityIntent)
            Log.d("NotificationListener", "🚀 Started EdgeLightingActivity (locked=$locked)")
        } catch (e: Exception) {
            Log.e("NotificationListener", "❌ Failed to start EdgeLightingActivity: ${e.message}")
        }
    }
}
