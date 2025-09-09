package com.example.atypicaltracker.data.repository

import android.util.Log
import com.example.atypicaltracker.data.service.HTMLPreviewService
import com.example.atypicaltracker.data.service.PdfApiService
import com.example.atypicaltracker.data.service.StockService
import com.example.atypicaltracker.domain.entities.ItemPdf
import com.example.atypicaltracker.domain.model.mappers.stockmappers.toStockDetailModel
import com.example.atypicaltracker.domain.model.mappers.stockmappers.toStockModel
import com.example.atypicaltracker.domain.model.remote.HTMLApiModel
import kotlinx.coroutines.flow.Flow
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockRepository @Inject constructor(
    private val db: StockService,
    private val pdfApiService: PdfApiService,
    private val htmlPreviewService: HTMLPreviewService
) {

    lateinit var stockId: String

    suspend fun sendItemsToGeneratePdf(items: List<ItemPdf>): Response<ResponseBody> {
        Log.d("PDF", "Items a enviar: ${items.joinToString { it.name }}")
        return pdfApiService.generatePdf(items)
    }

    suspend fun sendItemsToGenerateHtml(items: List<HTMLApiModel>): Response<ResponseBody> {
//            val items = stockList.map { it.toApiModel() }
        /*            val response = htmlPreviewService.generateHtmlPreview(items)

        if (response.isSuccessful) {
            response
        } else {
            // Podés loguear el error si querés
            Log.e("HTML", "Error: ${response.errorBody()?.string()}")
            null
        }
    } catch (e: Exception) {
        Log.e("HTML", "Excepción al enviar items: ${e.message}")
        null
    }*/
        Log.d("HTML", "Items a enviar: ${items.joinToString { it.name }}")
        return htmlPreviewService.generateHtmlPreview(items)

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
