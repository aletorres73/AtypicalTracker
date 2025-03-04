package com.example.atypicaltracker.domain.remote

import com.example.atypicaltracker.data.remote.toStockDetailModel
import com.example.atypicaltracker.data.remote.toStockModel
import com.example.atypicaltracker.domain.service.StockService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockRepository @Inject constructor(
    private val db: StockService,
//    private val listener : ListenerService
) {

    lateinit var stockId: String

    suspend fun fetchStockBySeason(onSeason: Boolean) = db.getStockCollectionByField(
        field = "TEMPORADA ACTUAL",
        value = onSeason
    ).map { it.toStockModel() }.sortedBy { it.name }

    suspend fun fetchStockDetail(key: String) =
        db.getStockDetailCollection(key).map { it.toStockDetailModel() }
            .sortedBy { it.id }

    suspend fun fetchArticleInfo(key: String) = db.getStockArticleInfo(key).toStockModel()


    fun saveStockId(key: String) {
        stockId = key
    }

    suspend fun lastUpdateDate() = db.getLastUpdateDate()

    fun lastUpdateListener(): Flow<String> = db.dataListener()
}
