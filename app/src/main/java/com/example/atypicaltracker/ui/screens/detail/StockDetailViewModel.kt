package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.data.repository.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockDetailViewModel @Inject constructor(
    private val repository: StockRepository,
) : ViewModel() {

    var state by mutableStateOf(UiState())
        private set

    data class UiState(
        val loading: Boolean = false,
        val stock: List<StockDetail> = emptyList(),
        val dataList: List<StockDetail> = emptyList(),
        val articleInfo: StockModel = StockModel()
    )

    init {
        viewModelScope.launch {
            state = state.copy(
                loading = true,
                dataList = repository.fetchStockDetail(repository.stockId),
                articleInfo = repository.fetchArticleInfo(repository.stockId)
            )
            state = state.copy(
                loading = false,
                stock = state.dataList
            )
        }
    }
}

