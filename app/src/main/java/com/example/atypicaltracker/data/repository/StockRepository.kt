package com.example.atypicaltracker.data.repository

import android.util.Log
import com.example.atypicaltracker.data.service.OrderService
import com.example.atypicaltracker.data.service.PdfApiService
import com.example.atypicaltracker.data.service.StockService
import com.example.atypicaltracker.domain.entities.ItemPdf
import com.example.atypicaltracker.domain.model.local.OrderRemoteResult
import com.example.atypicaltracker.domain.model.remote.toStockDetailModel
import com.example.atypicaltracker.domain.model.remote.toStockModel
import kotlinx.coroutines.flow.Flow
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockRepository @Inject constructor(
    private val db: StockService,
    private val dbOrder: OrderService,
    private val pdfApiService: PdfApiService
) {

    lateinit var stockId: String

    private var newOrder = OrderRemoteResult()

    fun loadingNewOrder(order: OrderRemoteResult) {
        newOrder = order
        Log.d("StockRepository", "Current order: $newOrder")
//        dbOrder.loadingNewOrder(order)
    }

    fun getCurrentOrder() = newOrder

    suspend fun sendItemsToGeneratePdf(items: List<ItemPdf>): Response<ResponseBody> {
        Log.d("PDF", "Items a enviar: ${items.joinToString { it.name }}")
        return pdfApiService.generatePdf(items)
    }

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
