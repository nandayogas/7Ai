package ai.seven.app.hermes

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder

// Layanan foreground: menjaga proses app (dan gateway Hermes di dalamnya) tetap hidup
// saat app tidak sedang dibuka. Notifikasi wajib ditampilkan selama layanan berjalan.
class HermesService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Hermes Agent", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, CHANNEL)
            .setContentTitle("7Ai")
            .setContentText("Hermes Agent berjalan di background")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
        startForeground(NOTIF_ID, n)
        return START_STICKY
    }

    companion object {
        private const val CHANNEL = "hermes"
        private const val NOTIF_ID = 7

        fun start(ctx: Context) {
            val i = Intent(ctx, HermesService::class.java)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, HermesService::class.java))
        }
    }
}
