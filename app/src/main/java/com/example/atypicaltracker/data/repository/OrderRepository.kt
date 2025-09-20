package com.example.atypicaltracker.data.repository

import android.util.Log
import com.example.atypicaltracker.data.service.OrderService
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.domain.model.mappers.ordermappers.toOrderModel
import com.example.atypicaltracker.domain.model.mappers.ordermappers.toOrderRemoteResult
import com.example.atypicaltracker.domain.model.mappers.stockmappers.toStockDetailModel
import com.example.atypicaltracker.domain.model.mappers.stockmappers.toStockModel
import com.example.atypicaltracker.domain.model.remote.OrderRemoteResult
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

    suspend fun updateOrder(order: OrderModel, id: String): Boolean {
        Log.d("StockRepository", "Updating order: $order")
        Log.d("StockRepository", "New current order: $currentOrder")
        return service.updateOrder(order.toOrderRemoteResult(), id)
    }

    suspend fun getStock(onSeason: Boolean): List<StockModel> {
        return service.getStock(onSeason).map { it.toStockModel() }
    }

    suspend fun getStockById(id: String): List<StockDetail> {
        return service.getStockById(id).map { it.toStockDetailModel() }
    }

    suspend fun getLastOrderId(): Int? {
        return service.getLastIdOrder()
    }

    suspend fun getOrders(field: String, value: Boolean, userId: String): List<OrderModel> {
        return service.getOrders(field, value, userId).map { it.toOrderModel() }
    }

}

