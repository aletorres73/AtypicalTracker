package com.example.atypicaltracker.domain.remote

import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.data.model.StockDetail
import com.example.atypicaltracker.data.remote.RemoteResultStock
import com.example.atypicaltracker.data.remote.RemoteResultStockDetail
import com.example.atypicaltracker.domain.service.StockService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockRepository @Inject constructor(private val db: StockService) {
    lateinit var stockName: String
    suspend fun fetchStock(): List<Stock> {
        return db.getStockCollection().map { it.toStockModel() }.sortedBy { it.name }
    }

    suspend fun fetchStockDetail(key: String): List<StockDetail> {
        return db.getStockDetailCollection(key).map { it.toStockDetailModel() }
            .sortedBy { it.id }
    }

    fun saveStockName(key: String) {
        stockName = key
    }
}

private fun RemoteResultStockDetail.toStockDetailModel() = StockDetail(
    id = stockId,
    name = product,
    color = color,
    production = production,
    stock = stock,
    image = image,
    notDispatched = notDispatched,
    price = price,
    module = module
)

private fun RemoteResultStock.toStockModel() = Stock(
    name = name,
    image = image ?: ""
)