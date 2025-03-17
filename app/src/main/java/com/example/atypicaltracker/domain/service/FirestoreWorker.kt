package com.example.atypicaltracker.domain.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.atypicaltracker.R
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.firestore
import kotlin.random.Random

class FirestoreWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val firestore = Firebase.firestore

    override suspend fun doWork(): Result {
        return try {
            // Observar cambios en la colección de Firestore
            Log.i("FirestoreWorker", "Observando cambios en la colección de Firestore")
            observeFirestoreChanges()
            Result.success()
        } catch (e: Exception) {
            Log.e("FirestoreWorker", "Error en doWork: ${e.message}")
            Result.failure()
        }
    }

    private fun observeFirestoreChanges() {
        val stockRef = firestore.collection(StockService.COLLECTION_STOCK)

        stockRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("FirestoreWorker", "Error al escuchar cambios en stock", error)
                return@addSnapshotListener
            }

            if (snapshot != null && !snapshot.isEmpty) {
                for (change in snapshot.documentChanges) {
                    when (change.type) {
                        DocumentChange.Type.ADDED -> {
                            Log.i(
                                "FirestoreWorker",
                                "Documento ${change.document.id} agregado: ${change.document.data}"
                            )
                        }

                        DocumentChange.Type.MODIFIED -> {
                            Log.i("FirestoreWorker", "Documento modificado: ${change.document.id}")
                            val changedFields = change.document.data
                            val article = change.document.getString("ARTICULO")
                            val comments = change.document.getString("COMENTARIOS")
                            Log.i("FirestoreWorker", "Campos modificados: $changedFields")

                            if (!comments.isNullOrEmpty()) {
                                Log.i("FirestoreWorker", "Enviando notificación")
                                sendNotification(applicationContext, article, comments)
                            }
                        }

                        DocumentChange.Type.REMOVED -> {
                            Log.i("FirestoreWorker", "Documento eliminado: ${change.document.id}")
                        }
                    }
                }
            }
        }
    }

    private fun sendNotification(context: Context, article: String?, comments: String) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Crear un canal de notificación (necesario para Android 8.0 y superior)
        val channelId = "stock_updates_channel"
        val channel = NotificationChannel(
            channelId,
            "Actualizaciones de Stock",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notificaciones sobre cambios en el stock"
        }
        notificationManager.createNotificationChannel(channel)

        // Crear la notificación
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stock_notification)
            .setContentTitle("Actualización de Stock")
            .setContentText("$article: $comments")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        // Mostrar la notificación
        notificationManager.notify(Random.nextInt(1000), notification)
    }
}