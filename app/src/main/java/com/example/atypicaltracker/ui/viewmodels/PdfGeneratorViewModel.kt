package com.example.atypicaltracker.ui.viewmodels

import android.content.Context
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.StockRepository
import com.example.atypicaltracker.domain.entities.Images
import com.example.atypicaltracker.domain.entities.ItemPdf
import com.example.atypicaltracker.domain.entities.PdfGenerationStatus
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class PdfGeneratorViewModel @Inject constructor(
    private val repository: StockRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> get() = _state

    private val _pdfStatus = MutableStateFlow<PdfGenerationStatus>(PdfGenerationStatus.Idle)
    val pdfStatus: StateFlow<PdfGenerationStatus> get() = _pdfStatus

    data class UiState(
        val stockItems: List<StockModel> = emptyList(),
        val stockDetails: List<StockDetail> = emptyList(),
        val itemsPdf: List<ItemPdf> = emptyList(),
        val isLoading: Boolean = false
    )

    fun init(isOnSeason: Boolean) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val stockItems = getStockItems(isOnSeason)
            val stockDetails = getStockDetails(stockItems)
            val itemsPdf = stockItems.flatMap { stock ->
                stockDetails
                    .filter { it.id == stock.id }
                    .map { detail ->
                        ItemPdf(
                            id = detail.idStock,
                            name = stock.name,
                            color = detail.color,
                            image = if (detail.image.isEmpty() || detail.image == "Sin imagen") Images.Empty.url else detail.image,
                            stock = detail.stock
                        )
                    }
            }
            _state.value = _state.value.copy(
                stockItems = stockItems,
                stockDetails = stockDetails,
                itemsPdf = itemsPdf,
                isLoading = false
            )
        }
    }

    fun generatePdf(context: Context) {
        viewModelScope.launch {
            _pdfStatus.value = PdfGenerationStatus.Generating
            try {
                val itemsToSend = _state.value.itemsPdf
                Log.d("PDF", "Enviando items: ${itemsToSend.joinToString { it.name }}")
                Log.d("PDF", "Tamaño en bytes: ${itemsToSend.sumOf { it.image.length }}")
                val response = repository.sendItemsToGeneratePdf(itemsToSend)
                if (response.isSuccessful) {
                    Log.d("PDF", "PDF generado exitosamente")
                    val inputStream = response.body()?.byteStream()
                    if (inputStream != null) {
                        val file = File(
                            context.cacheDir,
                            "stock_report_${System.currentTimeMillis()}.pdf"
                        )
                        file.outputStream().use { output ->
                            inputStream.copyTo(output)
                        }
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.provider",
                            file
                        )
                        _pdfStatus.value = PdfGenerationStatus.Success(uri)
                    } else {
                        _pdfStatus.value =
                            PdfGenerationStatus.Error("El cuerpo del PDF está vacío.")
                    }
                } else {
                    _pdfStatus.value = PdfGenerationStatus.Error("${response.code()}")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _pdfStatus.value = PdfGenerationStatus.Error("Error generando PDF")
                Log.e("PdfGeneratorViewModel", "Error generando PDF", e)
            }
        }
    }

    fun resetPdfStatus() {
        _pdfStatus.value = PdfGenerationStatus.Idle
    }

    private suspend fun getStockItems(isOnSeason: Boolean) =
        repository.fetchStockBySeason(isOnSeason)

    private suspend fun getStockDetails(stockItems: List<StockModel>): List<StockDetail> =
        coroutineScope {
            stockItems
                .map { stock ->
                    async {
                        runCatching {
                            repository.fetchStockDetail(stock.id).filter { it.stock != 0 }
                        }.getOrElse { emptyList() }
                    }
                }
                .map { it.await() }
                .flatten()
        }
}
