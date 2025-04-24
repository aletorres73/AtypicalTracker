package com.example.atypicaltracker.data.repository

import android.util.Log
import com.example.atypicaltracker.data.service.OrderService
import com.example.atypicaltracker.domain.model.local.OrderRemoteResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(private val service: OrderService) {

    private var currentOrder = OrderRemoteResult()

    suspend fun setNewOrder(order: OrderRemoteResult): Boolean {
        currentOrder = order
        Log.d("StockRepository", "Current order: $currentOrder")
        return service.setNewOrder(currentOrder)
    }

    suspend fun updateOrder(order: Map<String, Any>, id: String): Boolean {
        Log.d("StockRepository", "Updating order: $order")
        Log.d("StockRepository", "New current order: $currentOrder")
        return service.updateOrder(order, id)
    }

    fun getCurrentOrder() = currentOrder

}