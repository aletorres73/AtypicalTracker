package com.example.atypicaltracker.data.service

import android.util.Log
import com.example.atypicaltracker.data.service.StockService.Companion.COLLECTION_STOCK_DETAIL
import com.example.atypicaltracker.data.service.StockService.Companion.FIELD_STOCK_NAME
import com.example.atypicaltracker.data.service.StockService.Companion.OBJECT_STOCK_DETAIL
import com.example.atypicaltracker.domain.model.remote.OrderDetailRemoteResult
import com.example.atypicaltracker.domain.model.remote.OrderRemoteResult
import com.example.atypicaltracker.domain.model.remote.RemoteResultStock
import com.example.atypicaltracker.domain.model.remote.RemoteResultStockDetail
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderService @Inject constructor(private val db: FirebaseFirestore) {

    companion object {
        const val COLLECTION_ORDERS = "orders"
        const val COLLECTION_STOCK = "stock"
        const val COLLECTION_ARTICLES = "articles"

        val OBJECT_ORDER = OrderRemoteResult::class.java
        val OBJET_ORDER_DETAIL = OrderDetailRemoteResult::class.java
        val OBJECT_STOCK = RemoteResultStock::class.java
    }

    suspend fun getStock(onSeason: Boolean): List<RemoteResultStock> {
        return try {
            val querySnapshot = db.collection(COLLECTION_ARTICLES)
                .whereEqualTo("TEMPORADA ACTUAL", onSeason)
                .get()
                .await()
                .mapNotNull {
                    it.toObject(OBJECT_STOCK)
                }
            Log.i("OrderService", "Stock fetched successfully: $querySnapshot")
            querySnapshot
        } catch (e: Exception) {
            Log.e("OrderService", "Error getting stock", e)
            emptyList()
        }
    }

    suspend fun getStockById(id: String): List<RemoteResultStockDetail> {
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

    suspend fun setNewOrder(order: OrderRemoteResult): Boolean {
        return try {
            db.collection(COLLECTION_ORDERS)
                .document(order.id.toString())
                .set(order)
                .await() // 🔄 Espera real
            Log.i("OrderService", "Order saved successfully")
            true
        } catch (e: Exception) {
            Log.e("OrderService", "Error saving order", e)
            false
        }
    }

    suspend fun updateOrder(currentOrder: Map<String, Any>, id: String): Boolean {
        return try {
            db.collection(COLLECTION_ORDERS)
                .document(id)
                .update(currentOrder)
                .await() // 🔄 Espera real
            Log.i("OrderService", "Order updated successfully")
            true
        } catch (e: Exception) {
            Log.e("OrderService", "Error updating order", e)
            false
        }
    }

    suspend fun getLastIdOrder(): Int? {
        return try {
            val querySnapshot = db.collection(COLLECTION_ORDERS)
                .orderBy("ID", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                querySnapshot.documents.first().getLong("ID")?.toInt()
            } else {
                null  // No hay pedidos aún
            }
        } catch (e: Exception) {
            Log.e("OrderService", "Error getting last id order", e)
            null
        }
    }

    suspend fun getOrders(field: String, value: Boolean, userId: String): List<OrderRemoteResult> {
        return try {
            Log.i("OrderService", "Field: $field, value: $value, userId: $userId")
            val querySnapshot = db.collection(COLLECTION_ORDERS)
                .whereEqualTo("ID USUARIO", userId)
                .whereEqualTo(field, value)
                .orderBy("ID", Query.Direction.DESCENDING)
                .get()
                .await()

            Log.i("OrderService", "Orders fetched successfully: $querySnapshot")

            querySnapshot.documents.mapNotNull { documentSnapshot ->
                documentSnapshot.toObject(OBJECT_ORDER)
            }
        } catch (e: Exception) {
            Log.e("OrderService", "Error getting orders", e)
            emptyList()
        }

    }
}
