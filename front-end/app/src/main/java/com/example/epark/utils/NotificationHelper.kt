package com.example.epark.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.epark.workers.ExpiryNotificationWorker
import java.util.concurrent.TimeUnit

/**
 * Centraliza la creación del canal de notificaciones y la programación/cancelación
 * de la notificación local de vencimiento de parqueo (Path A — sin Firebase).
 */
object NotificationHelper {
    const val CHANNEL_ID = "parking_expiry"
    private const val CHANNEL_NAME = "Vencimiento de parqueo"
    private const val NOTIFY_BEFORE_MINUTES = 10L

    /** Crea el canal de notificaciones (requerido en Android 8+). Llamar al arrancar la app. */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos cuando tu sesión de parqueo está por vencer"
            }
            context.getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
    }

    /**
     * Programa una notificación local que se dispara 10 minutos antes de que venza
     * la duración elegida por el conductor. Si ya había una programada para este
     * usuario, la reemplaza.
     */
    fun scheduleExpiryNotification(
        context: Context,
        userId: Int,
        durationHours: Int,
        zoneName: String,
        spaceNumber: String
    ) {
        val totalMinutes = durationHours * 60L
        val delayMinutes = (totalMinutes - NOTIFY_BEFORE_MINUTES).coerceAtLeast(1L)

        val data = workDataOf(
            ExpiryNotificationWorker.KEY_ZONE to zoneName,
            ExpiryNotificationWorker.KEY_SPACE to spaceNumber,
            ExpiryNotificationWorker.KEY_MINUTES_LEFT to NOTIFY_BEFORE_MINUTES.toInt()
        )

        val request = OneTimeWorkRequestBuilder<ExpiryNotificationWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueWorkName(userId),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /** Cancela la notificación programada (al finalizar/pagar la sesión antes de tiempo). */
    fun cancelExpiryNotification(context: Context, userId: Int) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueWorkName(userId))
    }

    /**
     * Notificación instantánea de confirmación al iniciar el parqueo.
     * Confirma al conductor que su sesión quedó activa (CU-14: alertas de eventos).
     */
    fun showSessionStartedNotification(context: Context, spaceNumber: String, zoneName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return // sin permiso no se puede notificar
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("✅ Parqueo iniciado")
            .setContentText("Tu sesión en el espacio #$spaceNumber ($zoneName) está activa. Te avisaremos antes de que venza.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        context.getSystemService(NotificationManager::class.java)
            ?.notify(STARTED_NOTIFICATION_ID, notification)
    }

    private const val STARTED_NOTIFICATION_ID = 1002

    private fun uniqueWorkName(userId: Int) = "parking_expiry_$userId"
}
