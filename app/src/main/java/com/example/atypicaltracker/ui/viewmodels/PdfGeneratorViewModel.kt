package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.StockRepository
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PdfGeneratorViewModel @Inject constructor(private val repository: StockRepository) :
    ViewModel() {

    private val _state = MutableStateFlow(UiState())

    val state: StateFlow<UiState> get() = _state

    data class UiState(
        val stockItems: List<StockModel> = emptyList(),
        val stockDetails: List<StockDetail> = emptyList(),
        val itemPdf: List<ItemPdf> = emptyList()
    )

    data class ItemPdf(
        val name: String,
        val color: String,
        val image: String,
        val stock: Int
    )

    init {
        viewModelScope.launch {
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
                itemPdf = stockItemPdf
            )
            Log.i("PdfGeneratorViewModel", "stockItems: $stockItems\n stockDetail: $stockDetail")
        }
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