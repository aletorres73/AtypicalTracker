package com.example.atypicaltracker.domain.service

import android.util.Log
import com.example.atypicaltracker.data.remote.RemoteResultStock
import com.example.atypicaltracker.data.remote.RemoteResultStockDetail
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockService @Inject constructor(firebaseService: FirebaseService) {
    companion object {
        const val COLLECTION_STOCK_DETAIL = "stock"
        const val COLLECTION_STOCK = "articles"
        const val FIELD_STOCK_NAME = "ID"

        val OBJECT_STOCK = RemoteResultStock::class.java
        val OBJECT_STOCK_DETAIL = RemoteResultStockDetail::class.java
    }

    private val db = firebaseService.getFirebaseService()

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
            Log.i("Firestore", "Data from firestore: $data")
            data
        } catch (e: Exception) {
            Log.e("Firestore", "firestore getCollections: ", e)
            emptyList()
        }
    }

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
}