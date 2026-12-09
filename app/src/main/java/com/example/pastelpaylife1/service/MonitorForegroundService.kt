package com.example.pastelpaylife1.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat

/**
 * Foreground service that keeps the process alive so the NotificationListenerService
 * and TTS keep working reliably in background/locked state.
 */
class MonitorForegroundService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        startAsForeground(DEFAULT_STATUS)
        acquireWakeLock()
        Log.i(TAG, "Foreground monitor started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val status = intent?.getStringExtra(EXTRA_STATUS) ?: DEFAULT_STATUS
        try {
            startAsForeground(status)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update foreground service: ${e.message}", e)
        }
        if (wakeLock?.isHeld != true) acquireWakeLock()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        releaseWakeLock()
        Log.i(TAG, "Foreground monitor stopped")
        super.onDestroy()
    }

    private fun startAsForeground(status: String) {
        val notification = MonitorServiceNotifier.build(this, status)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                MonitorServiceNotifier.NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(MonitorServiceNotifier.NOTIF_ID, notification)
        }
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            val wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Paylife:MonitorWakeLock")
            wl.setReferenceCounted(false)
            wl.acquire(10 * 60 * 1000L) // 10 min safety; renewed on startCommand
            wakeLock = wl
        } catch (e: Exception) {
            Log.w(TAG, "WakeLock not acquired: ${e.message}")
        }
    }

    private fun releaseWakeLock() {
        try {
            wakeLock?.let { if (it.isHeld) it.release() }
        } catch (_: Exception) { }
        wakeLock = null
    }

    companion object {
        private const val TAG = "MonitorFgService"
        private const val EXTRA_STATUS = "extra_status"
        private const val DEFAULT_STATUS = "Escuchando notificaciones de pago."

        fun start(context: Context, status: String = DEFAULT_STATUS) {
            try {
                val intent = Intent(context, MonitorForegroundService::class.java).apply {
                    putExtra(EXTRA_STATUS, status)
                }
                ContextCompat.startForegroundService(context, intent)
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo iniciar el servicio foreground: ${e.message}", e)
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, MonitorForegroundService::class.java))
            } catch (_: Exception) { }
        }

        fun updateStatus(context: Context, status: String) {
            // Reuse start() so it also works if service was not running.
            start(context, status)
        }
    }
}
