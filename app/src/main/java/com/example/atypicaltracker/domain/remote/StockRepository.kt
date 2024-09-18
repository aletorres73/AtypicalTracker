package com.example.atypicaltracker.domain.remote

import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.data.remote.RemoteResult
import javax.inject.Inject

class StockRepository @Inject constructor(private val db: StockService) {
    suspend fun fetchStock(): List<Stock> {
        return db.getCollections().map { it.toStockModel() }.sortedBy { it.id }
    }
}

private fun RemoteResult.toStockModel() = Stock(
    id = stockId,
    name = product,
    color = color,
    production = production,
    stock = stock,
    image = image ?: ""
)