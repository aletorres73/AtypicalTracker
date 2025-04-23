package com.example.atypicaltracker.data.service

import android.util.Log
import com.example.atypicaltracker.domain.model.local.OrderDetailRemoteResult
import com.example.atypicaltracker.domain.model.local.OrderRemoteResult
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderService @Inject constructor(private val db: FirebaseFirestore) {

    companion object {
        const val COLLECTION_ORDERS = "orders"

        val OBJECT_ORDER = OrderRemoteResult::class.java
        val OBJET_ORDER_DETAIL = OrderDetailRemoteResult::class.java
    }

    suspend fun setNewOrder(order: OrderRemoteResult): Boolean {
        return try {
            db.collection(COLLECTION_ORDERS)
                .document(order.id)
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
}
