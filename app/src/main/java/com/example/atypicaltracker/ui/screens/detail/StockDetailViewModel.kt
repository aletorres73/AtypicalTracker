package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.model.StockDetail
import com.example.atypicaltracker.domain.remote.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockDetailViewModel @Inject constructor(
    private val repository: StockRepository,
//    @Assisted private val stockName: String
) : ViewModel() {

    var state by mutableStateOf(UiState())
        private set

    private var data by mutableStateOf(Data())

    data class UiState(
        val loading: Boolean = false,
        val stock: List<StockDetail> = emptyList()
    )

    data class Data(
        val dataList: List<StockDetail> = emptyList()
    )

    init {
        viewModelScope.launch {
            state = UiState(loading = true)
            data = Data(
                dataList = repository.fetchStockDetail(
                    repository.stockName
                )
            )
            state = if (data.dataList.isNotEmpty()) {
                UiState(
                    loading = false,
                    stock = data.dataList
                )
            } else {
                UiState(loading = true)
            }
        }
    }
}

