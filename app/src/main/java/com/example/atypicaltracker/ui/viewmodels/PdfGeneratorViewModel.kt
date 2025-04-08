package com.example.atypicaltracker.ui.viewmodels

import android.content.Context
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.StockRepository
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
        val itemPdf: List<ItemPdf> = emptyList(),
        val isLoading: Boolean = false
    )

    data class ItemPdf(
        val name: String,
        val color: String,
        val image: String,
        val stock: Int
    )

    init {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val stockItems = getStockItems()
            val stockDetail = getStockDetails(stockItems)
            val stockItemPdf = mutableListOf<ItemPdf>()

            stockItems.forEach { stock ->
                stockDetail.forEach { detail ->
                    if (stock.id == detail.id)
                        stockItemPdf.add(
                            ItemPdf(
                                stock.name,
                                detail.color,
                                detail.image,
                                detail.stock
                            )
                        )
                }
            }

            _state.value = _state.value.copy(
                stockItems = stockItems,
                stockDetails = stockDetail,
                itemPdf = stockItemPdf,
                isLoading = false
            )
        }
    }

    fun generatePdf(context: Context) {
        viewModelScope.launch {
            _pdfStatus.value = PdfGenerationStatus.Generating
            try {
                val pdfStream = PdfGenerator(context).generatePdf(
                    _state.value.stockItems,
                    _state.value.stockDetails
                )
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
                _pdfStatus.value = PdfGenerationStatus.Error("Error al generar PDF")
            }
        }
    }

    fun resetPdfStatus() {
        _pdfStatus.value = PdfGenerationStatus.Idle
    }

    private suspend fun getStockItems() = repository.fetchStockBySeason(true)

    private suspend fun getStockDetails(stockItems: List<StockModel>): List<StockDetail> =
        coroutineScope {
            stockItems
                .map { stock ->
                    async {
                        runCatching {
                            repository.fetchStockDetail(stock.id)
                        }.getOrElse { emptyList() }
                    }
                }
                .map { it.await() }
                .flatten()
        }
}
