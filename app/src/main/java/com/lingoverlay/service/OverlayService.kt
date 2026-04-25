package com.lingoverlay.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import com.lingoverlay.ui.MainActivity

class OverlayService : Service() {

    companion object {
        private const val TAG = "Lingoverlay"
        const val ACTION_START = "com.lingoverlay.START"
        const val ACTION_STOP = "com.lingoverlay.STOP"
        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_PROJECTION_DATA = "extra_projection_data"
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "lingoverlay_service"
    }

    private var mediaProjection: MediaProjection? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Log.d(TAG, "OverlayService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> handleStart(intent)
            ACTION_STOP -> stopSelf()
        }
        return START_STICKY
    }

    private fun handleStart(intent: Intent) {
        val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, -1)
        val projectionData: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_PROJECTION_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_PROJECTION_DATA)
        }

        if (resultCode == -1 || projectionData == null) {
            Log.e(TAG, "Missing MediaProjection token — stopping service")
            stopSelf()
            return
        }

        startForeground(
            NOTIFICATION_ID,
            buildNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION,
        )

        mediaProjection = getSystemService<MediaProjectionManager>()!!
            .getMediaProjection(resultCode, projectionData)
            .also { Log.d(TAG, "MediaProjection acquired: $it") }
    }

    override fun onDestroy() {
        mediaProjection?.stop()
        mediaProjection = null
        Log.d(TAG, "OverlayService destroyed")
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Lingoverlay Overlay",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Active while screen overlay is running"
        }
        getSystemService<NotificationManager>()!!.createNotificationChannel(channel)
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle("Lingoverlay Active")
        .setContentText("Screen overlay is running")
        .setSmallIcon(android.R.drawable.ic_menu_view)
        .setOngoing(true)
        .setContentIntent(
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE,
            )
        )
        .build()
}
