package com.example.atypicaltracker.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.domain.usescase.OrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetOrderViewModel @Inject constructor(private val orderUsesCases: OrdersUseCase) :
    ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> get() = _state

    init {
        getArticles()
    }

    private fun getArticles() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val articles = orderUsesCases.getStock(_state.value.onSeason)
                _state.value = _state.value.copy(
                    articlesList = articles, isLoading = false,
                    currentNameArticle = articles.firstOrNull()?.name ?: ""
                )
                if (_state.value.currentNameArticle.isNotEmpty())
                    getStockById(articles.first().id)
            } catch (e: Exception) {
                _state.value = _state.value.copy(errorMessage = e.message, isLoading = false)
            }
        }
    }

    fun setOnSeason(value: Boolean) {
        _state.value = _state.value.copy(onSeason = value, detailList = emptyList())
        getArticles()
    }

    fun getStockById(idStock: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val detail = orderUsesCases.getStockById(idStock)
                _state.value = _state.value.copy(detailList = detail, isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(errorMessage = e.message, isLoading = false)
            }
        }
    }

    fun setCurrentName(name: String) {
        _state.value = _state.value.copy(currentNameArticle = name)
    }

    data class UiState(
        val onSeason: Boolean = true,
        val isLoading: Boolean = false,
        val currentNameArticle: String = "",
        val articlesList: List<StockModel> = listOf(), // obtengo los nombres de articulos
        val detailList: List<StockDetail> = listOf(), // con el nombre obtengo el detalle del stock
        val current: OrderModel = OrderModel(
            id = "",
            clientId = "",
            clientName = "",
            userId = "",
            comments = listOf(),
            deliveryTime = "",
            date = "",
            orderDetail = listOf(),
            isEmpty = true,
            inProgress = false,
            isFinished = false,
            isPending = true
        ),
        val orderList: MutableList<OrderModel> = mutableListOf(),
        val errorMessage: String? = null
    )
}