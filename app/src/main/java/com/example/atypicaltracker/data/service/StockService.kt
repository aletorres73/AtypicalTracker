package com.example.atypicaltracker.data.service

import android.util.Log
import com.example.atypicaltracker.domain.model.remote.RemoteResultStock
import com.example.atypicaltracker.domain.model.remote.RemoteResultStockDetail
import com.google.firebase.firestore.DocumentChange
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockService @Inject constructor(firebaseService: FirebaseService) {
    companion object {
        const val COLLECTION_STOCK_DETAIL = "stock"
        const val COLLECTION_STOCK = "articles"
        const val COLLECTION_DATE = "lastUpdate"
        const val FIELD_STOCK_NAME = "ID"

        val OBJECT_STOCK = RemoteResultStock::class.java
        val OBJECT_STOCK_DETAIL = RemoteResultStockDetail::class.java
    }

    private val db = firebaseService.getFirebaseService()

    suspend fun getStockDetailCollection(id: String): List<RemoteResultStockDetail> {
        return try {
            Log.i("getStockDetailCollection", "Id article: $id")
            val data = db
                .collection(COLLECTION_STOCK_DETAIL)
                .whereEqualTo(FIELD_STOCK_NAME, id)
                .get()
                .await()
                .documents
                .mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(OBJECT_STOCK_DETAIL)
                }
            Log.i("getStockDetailCollection", "Data from firestore: $data")
            data
        } catch (e: Exception) {
            Log.e("getStockDetailCollection", "firestore getCollections: ", e)
            emptyList()
        }
    }

    suspend fun getStockArticleInfo(id: String): RemoteResultStock {
        return try {
            Log.i("getStockDetailCollection", "Id article: $id")
            val data = db
                .collection(COLLECTION_STOCK)
                .whereEqualTo(FIELD_STOCK_NAME, id)
                .get()
                .await()
                .documents
                .firstOrNull()?.toObject(RemoteResultStock::class.java)
            Log.i("firestore", "Data from getStockArticleInfo: $data")
            data ?: RemoteResultStock()
        } catch (e: Exception) {
            Log.e("firestore", "Error fetching data from getStockArticleInfo", e)
            RemoteResultStock()
        }
    }

    suspend fun getStockCollectionByField(
        field: String,
        value: Boolean
    ): List<RemoteResultStock> {
        return try {
            val data = db
                .collection(COLLECTION_STOCK)
                .whereEqualTo(field, value)
                .get()
                .await()
                .documents
                .mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(OBJECT_STOCK)
                }
            Log.i("firestore", "getStockCollectionByField: $data")
            data
        } catch (e: Exception) {
            Log.e("firestore", "getStockCollectionByField: ", e)
            emptyList()
        }
    }

    suspend fun getLastUpdateDate(): String {
        return try {
            val data = db
                .collection(COLLECTION_DATE)
                .document("lastUpdate")
                .get()
                .await()
                .get("ULTIMA ACTUALIZACION").toString()
            data
        } catch (e: Exception) {
            Log.e("firestore", "getStockCollectionByField: ", e)
            ""
        }
    }

    fun dataListener(): Flow<String> = callbackFlow {
        val listener = db
            .collection(COLLECTION_DATE)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("StockService", "Error al escuchar cambios en stock", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    for (change in snapshot.documentChanges) {
                        when (change.type) {
                            DocumentChange.Type.ADDED -> {}
                            DocumentChange.Type.MODIFIED -> {
                                val result = change.document.get("ULTIMA ACTUALIZACION").toString()
                                Log.i("ListenerService", "Última actualización: $result")
                                trySend(result) // Emitir el valor a través del Flow
                            }

                            DocumentChange.Type.REMOVED -> {}
                        }
                    }
                }
            }
        awaitClose { listener.remove() }
    }
}