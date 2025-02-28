package com.example.atypicaltracker.domain.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.atypicaltracker.R

class StockUpdateReceiver : BroadcastReceiver() {

    companion object {
        const val GROUP_STOCK_UPDATE = "com.example.atypicaltracker.ACTION_STOCK_UPDATE"
        const val CHANNEL_ID = "stock_channel"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val message = intent.getStringExtra("changes") ?: "Hay cambios en el stock."
        val article = intent.getStringExtra("article") ?: "No se pudo obtener el artículo."
        val commentId = intent.getStringExtra("comment_id") ?: System.currentTimeMillis().toString()
        val index = intent.getIntExtra("index", 0)
        showNotification(
            context,
            "$article: $message",
            commentId,
            index
        )
    }

    private fun showNotification(
        context: Context,
        message: String,
        commentId: String,
        index: Int
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Crear el canal solo en Android 8.0+ (API 26+)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Actualizaciones de Stock",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notificaciones sobre cambios en el stock"
        }
        notificationManager.createNotificationChannel(channel)

        // Notificación individual
        val intent = Intent(context, StockUpdateReceiver::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent =
            PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle("Actualizaciones de Stock")
                    .bigText(message)
            )
//            .setContentTitle(title)
            .setContentText(message)
            .setGroup(GROUP_STOCK_UPDATE)
//            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
//            .setContentIntent(pendingIntent)
            .build()


        // Crear la notificación resumen del grupo
        val summaryNotification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("Actualizaciones de Stock")
//            .setContentText("Tienes nuevas actualizaciones en varios artículos.")
            /*            .setStyle(
                            NotificationCompat.InboxStyle()
                                .setSummaryText("Comentarios recientes")
                        ) // Opcional, mejora la visualización*/
            .setGroup(GROUP_STOCK_UPDATE)
            .setGroupSummary(true)
//            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(index, notification)
        notificationManager.notify(0, summaryNotification)
    }
}