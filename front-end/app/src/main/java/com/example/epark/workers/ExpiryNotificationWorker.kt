package com.example.epark.workers

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.epark.utils.NotificationHelper

/**
 * Worker que muestra una notificación local cuando la sesión de parqueo
 * está por vencer. Se programa con WorkManager desde ParkingScreen.
 */
class ExpiryNotificationWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    companion object {
        const val KEY_ZONE = "zone"
        const val KEY_SPACE = "space"
        const val KEY_MINUTES_LEFT = "minutes_left"
        const val NOTIFICATION_ID = 1001
    }

    override fun doWork(): Result {
        val ctx = applicationContext
        val zone = inputData.getString(KEY_ZONE) ?: "tu zona"
        val space = inputData.getString(KEY_SPACE) ?: ""
        val minutesLeft = inputData.getInt(KEY_MINUTES_LEFT, 10)

        // En Android 13+ se requiere el permiso POST_NOTIFICATIONS para mostrar la notificación
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success() // sin permiso no se puede notificar, pero el trabajo no falla
        }

        val notification = NotificationCompat.Builder(ctx, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("⚠️ Tu parqueo está por vencer")
            .setContentText("Tu sesión en el espacio #$space ($zone) vence en $minutesLeft minutos.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)

        return Result.success()
    }
}
