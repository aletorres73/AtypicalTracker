package com.example.atypicaltracker.domain.usescase

import com.example.atypicaltracker.data.repository.OrderRepository
import com.example.atypicaltracker.domain.entities.OrderStatus
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.model.mappers.ordermappers.toOrderRemoteResult
import javax.inject.Inject

class OrdersUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    suspend fun getStock(onSeason: Boolean) = repository.getStock(onSeason)

    suspend fun getStockById(id: String) = repository.getStockById(id)

    suspend fun getLastOrderId() = repository.getLastOrderId()

    suspend fun sendOrder(order: OrderModel) = repository.setNewOrder(order.toOrderRemoteResult())

    suspend fun getOrders(orderStatus: OrderStatus, userId: String) =
        repository.getOrders(orderStatus.state, orderStatus.value, userId)

    suspend fun updateOrder(order: OrderModel, id: String) = repository.updateOrder(order, id)
}

