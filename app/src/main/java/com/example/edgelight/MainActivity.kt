package com.example.edgelight

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If overlay permission missing, send user to settings
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                "package:$packageName".toUri()
            )
            startActivity(intent)
        }

        setContent {
            EdgeLightApp(
                onNotificationAccessGranted = { restartNotificationListener() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(
                this,
                "Overlay permission required for edge lighting",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Some devices (Xiaomi, Samsung, etc.) need a manual "poke"
     * to reconnect NotificationListener after granting permission.
     */
    private fun restartNotificationListener() {
        val componentName = android.content.ComponentName(
            this,
            NotificationListener::class.java
        )
        packageManager.setComponentEnabledSetting(
            componentName,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
        packageManager.setComponentEnabledSetting(
            componentName,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
    }
}

@Composable
fun EdgeLightApp(onNotificationAccessGranted: () -> Unit = {}) {
    val context = LocalContext.current
    var hasNotificationPermission by remember {
        mutableStateOf(NotificationPermissionHelper.hasPermission(context))
    }
    var hasOverlayPermission by remember {
        mutableStateOf(Settings.canDrawOverlays(context))
    }

    // Detect when notification permission is granted and call callback
    LaunchedEffect(hasNotificationPermission) {
        if (hasNotificationPermission) {
            onNotificationAccessGranted()
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Overlay permission section
            if (!hasOverlayPermission) {
                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            "package:${context.packageName}".toUri()
                        )
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant Overlay Permission")
                }
            } else {
                Text("✅ Overlay permission granted")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Notification access section
            if (!hasNotificationPermission) {
                Button(
                    onClick = { NotificationPermissionHelper.openSettings(context) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant Notification Access")
                }
            } else {
                Text("✅ Notification access granted")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Test Blink button (lights only blink when device is locked)
            Button(
                onClick = {
                    val km =
                        context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
                    if (km.isKeyguardLocked) {
                        val intent = Intent(context, EdgeLightingActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } else {
                        Toast.makeText(
                            context,
                            "Lights only blink when device is locked",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                enabled = hasNotificationPermission && hasOverlayPermission,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Test Blink Now")
            }
        }
    }

    // Keep permissions in sync whenever user comes back
    LaunchedEffect(Unit) {
        snapshotFlow { NotificationPermissionHelper.hasPermission(context) }
            .collect { hasNotificationPermission = it }
    }
    LaunchedEffect(Unit) {
        snapshotFlow { Settings.canDrawOverlays(context) }
            .collect { hasOverlayPermission = it }
    }
}
