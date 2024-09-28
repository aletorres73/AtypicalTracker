package com.example.atypicaltracker.domain.service

import android.util.Log
import com.example.atypicaltracker.data.remote.RemoteResultStock
import com.example.atypicaltracker.data.remote.RemoteResultStockDetail
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockService @Inject constructor() {
    companion object {
        const val COLLECTION_STOCK_DETAIL = "SincronizarStock"
        const val COLLECTION_STOCK = "Articulos"
        const val FIELD_STOCK_NAME = "ARTICULO"

        val OBJECT_STOCK = RemoteResultStock::class.java
        val OBJECT_STOCK_DETAIL = RemoteResultStockDetail::class.java
    }

    private val db = Firebase.firestore

    suspend fun getStockCollection(): List<RemoteResultStock> {
        return try {
             val data = db
                .collection(COLLECTION_STOCK)
                .get()
                .await()
                .documents
                .mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(OBJECT_STOCK)
                }
            Log.i("Firestore", "Data from firestore: $data" )
            data
        } catch (e: Exception) {
            Log.e("Firestore", "firestore getCollections: ", e)
            emptyList()
        }
    }

    suspend fun getStockDetailCollection(nameStock: String): List<RemoteResultStockDetail> {
        return try {
            Log.i("getStockDetailCollection", "stockName: $nameStock")
            val data = db
                .collection(COLLECTION_STOCK_DETAIL)
                .whereEqualTo(FIELD_STOCK_NAME, nameStock)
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
}