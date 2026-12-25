package ai.seven.app.hermes

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

// Layanan foreground: menjaga proses app (dan gateway Hermes di dalamnya) tetap hidup
// saat app tidak sedang dibuka. Notifikasi wajib ditampilkan selama layanan berjalan.
// Notifikasi hanya jujur selama gateway benar-benar hidup: dicek berkala, dan layanan berhenti
// sendiri bila gateway mati. Tidak START_STICKY: jika Android mematikan proses, gateway ikut mati
// dan layanan tidak boleh bangkit sendiri dengan notifikasi "berjalan" palsu.
class HermesService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val watch = object : Runnable {
        override fun run() {
            if (!HermesManager.running) { stopSelf(); return }
            handler.postDelayed(this, CHECK_MS)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        handler.removeCallbacks(watch)
        super.onDestroy()
    }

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
        handler.removeCallbacks(watch)
        handler.postDelayed(watch, CHECK_MS)
        return START_NOT_STICKY
    }

    companion object {
        private const val CHECK_MS = 10_000L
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
