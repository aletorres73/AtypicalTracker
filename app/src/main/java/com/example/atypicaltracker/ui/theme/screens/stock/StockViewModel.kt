package com.example.atypicaltracker.ui.theme.screens.stock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.domain.remote.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(private val repository: StockRepository): ViewModel() {

    var state by mutableStateOf(UiState())
        private set

    init {
        viewModelScope.launch{
            state = UiState(loading = false)
            state = UiState(
                loading = true,
                stock = repository.fetchStock()
            )
        }
    }

    data class UiState(
        val loading: Boolean = false,
        val stock: List<Stock> = emptyList()
    )
}