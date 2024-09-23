package com.example.atypicaltracker.domain.remote

import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.data.model.StockDetail
import com.example.atypicaltracker.data.remote.RemoteResultStock
import com.example.atypicaltracker.data.remote.RemoteResultStockDetail
import com.example.atypicaltracker.domain.service.StockService
import javax.inject.Inject

class StockRepository @Inject constructor(private val db: StockService) {
    suspend fun fetchStock(): List<Stock> {
        return db.getStockCollection().map { it.toStockModel() }.sortedBy { it.name }
    }
    suspend fun fetchStockDetail(): List<StockDetail>{
        return db.getStockDetailCollection().map{it.toStockDetailModel()}.sortedBy { it.id }
    }
}

private fun RemoteResultStockDetail.toStockDetailModel() = StockDetail(
    id = stockId,
    name = product,
    color = color,
    production = production,
    stock = stock,
    image = image ?: ""
)

private fun RemoteResultStock.toStockModel() = Stock(
    name = name,
    image = image ?: ""
)