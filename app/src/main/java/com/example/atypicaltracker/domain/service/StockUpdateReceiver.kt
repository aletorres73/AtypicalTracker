package com.example.atypicaltracker.domain.service

import android.app.NotificationChannel
import android.app.NotificationManager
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
        val index = intent.getIntExtra("index", 0)
        showNotification(
            context,
            "$article: $message",
            index
        )
    }

    private fun showNotification(
        context: Context,
        message: String,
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

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle("Actualizaciones de Stock")
                    .bigText(message)
            )
            .setContentText(message)
            .setGroup(GROUP_STOCK_UPDATE)
            .build()


        val summaryNotification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("Actualizaciones de Stock")

            .setGroup(GROUP_STOCK_UPDATE)
            .setGroupSummary(true)
            .build()

        notificationManager.notify(index, notification)
        notificationManager.notify(0, summaryNotification)
    }
}