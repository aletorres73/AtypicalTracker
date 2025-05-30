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
import com.example.atypicaltracker.domain.model.remote.HTMLApiModel
import com.example.atypicaltracker.domain.model.remote.Prices
import com.example.atypicaltracker.domain.model.remote.StockColorGroup
import com.example.atypicaltracker.domain.model.remote.StockSize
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
        val htmlItems: List<HTMLApiModel> = emptyList(),
        val isLoading: Boolean = false
    )

    fun init(isOnSeason: Boolean) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val stockItems = getStockItems(isOnSeason)
            val stockDetails = getStockDetails(stockItems)

            val htmlItems = stockItems.map { stock ->
                val detailsForStock = stockDetails.filter { it.id == stock.id }

                val stockByColors = detailsForStock.map { detail ->
                    StockColorGroup(
                        color = detail.color,
                        size = listOf(  // Si necesitás múltiples talles, deberías mapear una lista acá
                            StockSize(
                                size = 0, // No tenés información de talle, así que se pone un default
                                quantity = detail.stock
                            )
                        ),
                        first = false,
                        imageUrl = if (detail.image.isEmpty() || detail.image == "Sin imagen") Images.Empty.url else detail.image,
                        imageName = detail.color
                    )
                }

                HTMLApiModel(
                    id = stock.id,
                    name = stock.name,
                    brand = "", // Ajustá según tu lógica
                    prices = Prices(
                        retail = stock.price.toDouble(),
                        wholesale = (stock.price * 0.6).toInt().toDouble() // Ejemplo de cálculo
                    ),
                    category = "",
                    gender = "",
                    stockByColors = stockByColors
                )
            }

            _state.value = _state.value.copy(
                stockItems = stockItems,
                stockDetails = stockDetails,
                htmlItems = htmlItems, // Asegurate de tener este campo en tu UiState
                isLoading = false
            )
            _state.value.htmlItems.forEach {
                Log.d("HTML", "$it")
            }
        }
    }

    //    fun generatePdf(context: Context) {
    fun generateHtml(context: Context) {
        viewModelScope.launch {
            _pdfStatus.value = PdfGenerationStatus.Generating
            try {
                val itemsToSend = _state.value.htmlItems
                /*                Log.d("PDF", "Enviando items: ${itemsToSend.joinToString { it.name }}")
                                Log.d("PDF", "Tamaño en bytes: ${itemsToSend.sumOf { it.image.length }}")*/
                val response = repository.sendItemsToGenerateHtml(itemsToSend)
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

    /*    fun generateHtml(context: Context) {
            viewModelScope.launch {
                viewModelScope.launch {
                    val htmlContent = repository.sendItemsToGenerateHtml(_state.value.htmlItems)
                    if (htmlContent != null) {
                        Log.d("HTML", "HTML : $htmlContent")
                    } else {
                        Log.w("HTML", "No se pudo generar el HTML")
                    }
                }

            }
        }*/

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
                            repository.fetchStockDetail(stock.id)/*.filter { it.stock != 0 }*/
                        }.getOrElse { emptyList() }
                    }
                }
                .map { it.await() }
                .flatten()
        }
}
