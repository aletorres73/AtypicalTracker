package com.example.atypicaltracker.domain.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.atypicaltracker.domain.service.StockService.Companion.COLLECTION_STOCK
import com.google.firebase.firestore.DocumentChange
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject

@AndroidEntryPoint
class ListenerService : Service() {

    @Inject
    lateinit var firebaseService: FirebaseService
    private var index = 1
    private fun subscribeToStockUpdates() {
        val stockRef = firebaseService.getFirebaseService().collection(COLLECTION_STOCK)

        stockRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("StockService", "Error al escuchar cambios en stock", error)
                return@addSnapshotListener
            }

            if (snapshot != null && !snapshot.isEmpty) {
                // Verificar los cambios en los documentos
                for (change in snapshot.documentChanges) {
                    when (change.type) {
                        DocumentChange.Type.ADDED -> {
                            Log.i("StockService", "Documento agregado: ${change.document.id}")
                        }

                        DocumentChange.Type.MODIFIED -> {
                            Log.i("StockService", "Documento modificado: ${change.document.id}")
                            // Acceder a los campos que cambiaron
                            val changedFields = change.document.data
                            val article = change.document.getString("ARTICULO")
                            val comments = change.document.getString("COMENTARIOS")
                            Log.i("StockService", "Campos modificados: $changedFields")

                            // Enviar un Broadcast con los cambios
                            if (!comments.isNullOrEmpty()) {
                                val intent = Intent(this, StockUpdateReceiver::class.java)
                                intent.putExtra("changes", comments)
                                intent.putExtra("article", article)
                                intent.putExtra("comment_id", "comment_${change.document.id}")
                                intent.putExtra("index", index++)
                                sendBroadcast(intent)
                            }
                        }

                        DocumentChange.Type.REMOVED -> {
                            Log.i("StockService", "Documento eliminado: ${change.document.id}")
                        }
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        subscribeToStockUpdates() // Iniciar la suscripción a Firestore
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}