package com.example.atypicaltracker.domain.remote

import com.example.atypicaltracker.data.model.StockDetail
import com.example.atypicaltracker.data.model.StockModel
import com.example.atypicaltracker.data.remote.toStockDetailModel
import com.example.atypicaltracker.data.remote.toStockModel
import com.example.atypicaltracker.domain.service.StockService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockRepository @Inject constructor(private val db: StockService) {
    lateinit var stockId: String
    suspend fun fetchStockBySeason(onSeason: Boolean): List<StockModel> {
        return db.getStockCollectionByField(
            field = "TEMPORADA ACTUAL",
            value = onSeason
        ).map { it.toStockModel() }.sortedBy { it.name }
    }

    suspend fun fetchStockDetail(key: String): List<StockDetail> {
        return db.getStockDetailCollection(key).map { it.toStockDetailModel() }
            .sortedBy { it.id }
    }

    suspend fun fetchArticleInfo(key: String): StockModel {
        return db.getStockArticleInfo(key).toStockModel()
    }

    fun saveStockId(key: String) {
        stockId = key
    }
}
