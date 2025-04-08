package com.example.atypicaltracker.ui.viewmodels

import android.content.Context
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.StockRepository
import com.example.atypicaltracker.domain.entities.ItemPdf
import com.example.atypicaltracker.domain.entities.PdfGenerationStatus
import com.example.atypicaltracker.domain.entities.PdfGenerator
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
    private val repository: StockRepository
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
                            name = stock.name,
                            color = detail.color,
                            image = detail.image,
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
                val itemsPerPage = 10 // Ajustá según tu diseño y espacio
                val pagedItems = _state.value.itemsPdf.chunked(itemsPerPage)

                val pdfStream = PdfGenerator(/*context*/).generatePdf(pagedItems)

                val file = File(
                    context.cacheDir,
                    "stock_preview_${System.currentTimeMillis()}.pdf"
                ).apply {
                    writeBytes(pdfStream.toByteArray())
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )
                _pdfStatus.value = PdfGenerationStatus.Success(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                _pdfStatus.value = PdfGenerationStatus.Error("Error al generar PDF")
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
