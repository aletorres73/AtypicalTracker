package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.UserRepository
import com.example.atypicaltracker.domain.model.local.OrderDetailModel
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.domain.usescase.OrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SetOrderViewModel @Inject constructor(
    private val orderUsesCases: OrdersUseCase,
    private val userRepository: UserRepository
) :
    ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> get() = _state

    data class UiState(
        val onSeason: Boolean = true,
        val isLoading: Boolean = false,
        val currentNameArticle: String = "",
        val articlesList: List<StockModel> = listOf(), // obtengo los nombres de articulos
        val filteredList: List<StockModel> = listOf(),
        val detailList: List<StockDetail> = listOf(), // con el nombre obtengo el detalle del stock
        val newOrder: OrderModel = OrderModel(
            id = 0,
            clientId = "",
            clientName = "",
            userId = "",
            comments = listOf(""),
            deliveryTime = "", //fecha de mercadería entregada
            date = "", //fecha de carga del pedido
            orderDetail = mutableListOf(),
            isComplete = false, // si no está completa tiene que ir a una subcolección no al central
            inProgress = false,// flags de seguimiento
            isFinished = false,// flags de seguimiento
            isPending = true,
        ),
//        val orderList: MutableList<OrderModel> = mutableListOf(),
        val errorMessage: String? = null
    )

    init {
        getUser()
        getArticles()
        getLocalDate()
        getLastId()
        Log.i("SetOrderViewModel", "init: ${_state.value.newOrder}")
    }

    private fun getUser() {
        viewModelScope.launch {
            userRepository.user.collect { user ->
                _state.value =
                    _state.value.copy(newOrder = _state.value.newOrder.copy(userId = user.userId))
                Log.i("SetOrderViewModel", "getUser: $user")
            }
        }
    }

    private fun getLastId() {
        viewModelScope.launch {
            val lastId = orderUsesCases.getLastOrderId()
            lastId.let {
                if (it != null) {
                    _state.value =
                        _state.value.copy(newOrder = _state.value.newOrder.copy(id = it + 1))
                } else {
                    _state.value = _state.value.copy(newOrder = _state.value.newOrder.copy(id = 1))
                }
            }
            Log.i("SetOrderViewModel", "lastId: ${_state.value.newOrder.id}")
        }
    }

    private fun getLocalDate() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val formatDate = date.format(Date())
            _state.value =
                _state.value.copy(newOrder = _state.value.newOrder.copy(date = formatDate))
            _state.value = _state.value.copy(isLoading = false)
            Log.i("SetOrderViewModel", "formatDate: $formatDate")
        }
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

    fun filterArticleList(query: String) {
        if (query.isEmpty()) getArticles()
        else {
            val filteredList = _state.value.articlesList.filter {
                it.name.contains(query, ignoreCase = true)
            }
            _state.value = _state.value.copy(articlesList = filteredList)
        }
    }

    private fun saveComments(comment: String) {
        val trimmed = listOf(comment.trim())
        if (trimmed.isNotEmpty()) {
            _state.value = _state.value.copy(
                newOrder = _state.value.newOrder.copy(
                    comments = trimmed
                )
            )
            Log.i("SetOrderScreen", state.value.newOrder.comments.toString())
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

    fun upsertOrder(order: OrderDetailModel, delete: Boolean) {
        viewModelScope.launch {
            val updatedList = updateOrderList(_state.value.newOrder.orderDetail, order, delete)
            _state.value = _state.value.copy(
                newOrder = _state.value.newOrder.copy(orderDetail = updatedList.toMutableList())
            )
            Log.i("SetOrderViewModel", "upsertOrder: ${_state.value.newOrder}")
        }
    }

    private fun updateOrderList(
        currentList: List<OrderDetailModel>,
        order: OrderDetailModel,
        delete: Boolean
    ): List<OrderDetailModel> {
        val mutable = currentList.toMutableList()
        val index = mutable.indexOfFirst { it.id == order.id }

        return when {
            order.modules == 0 || delete -> {
                // Eliminar si modules == 0
                mutable.removeAll { it.id == order.id }
                mutable
            }

            index != -1 -> {
                // Reemplazar si existe
                mutable[index] = order
                mutable
            }

            else -> {
                // Agregar si no existe
                mutable.add(order)
                mutable
            }
        }
    }

    fun checkOrder(comment: String): Boolean {
        if (comment.isNotEmpty()) saveComments(comment)
        val result = _state.value.newOrder.orderDetail.isNotEmpty()
//                _state.value.newOrder.clientId.isNotEmpty()
//                _state.value.newOrder.clientName.isNotEmpty() &&
//                _state.value.newOrder.userId.isNotEmpty() &&
        _state.value = _state.value.copy(
            newOrder = _state.value.newOrder.copy(
                isComplete = result
            )
        )
        Log.i("SetOrderViewModel", "checkOrder: ${_state.value.newOrder}")
        return result
    }

    fun resetOrder() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                newOrder = OrderModel(
                    id = 0,
                    clientId = "",
                    clientName = "",
                    userId = "",
                    comments = listOf(""),
                    deliveryTime = "", //fecha de mercadería entregada
                    date = "", //fecha de carga del pedido
                    orderDetail = mutableListOf(),
                    isComplete = false, // si no está completa tiene que ir a una subcolección no al central
                    inProgress = false,// flags de seguimiento
                    isFinished = false,// flags de seguimiento
                    isPending = true,
                )
            )
        }
    }
}