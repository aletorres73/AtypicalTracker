package com.example.atypicaltracker.domain.usescase

import com.example.atypicaltracker.data.repository.OrderRepository
import javax.inject.Inject

class OrdersUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    suspend fun getStock(onSeason: Boolean) = repository.getStock(onSeason)

    suspend fun getStockById(id: String) = repository.getStockById(id)

    suspend fun getLastOrderId() = repository.getLastOrderId()
}

