package com.example.atypicaltracker.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.ClientRepository
import com.example.atypicaltracker.data.repository.UserRepository
import com.example.atypicaltracker.domain.model.local.ClientModel
import com.example.atypicaltracker.domain.model.local.CommentModel
import com.example.atypicaltracker.domain.model.local.OrderDetailModel
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.domain.usescase.OrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SetOrderViewModel @Inject constructor(
    private val orderUsesCases: OrdersUseCase,
    private val userRepository: UserRepository,
    private val clientRepository: ClientRepository
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    private val _event = MutableSharedFlow<UiEvent>()
    val event = _event.asSharedFlow()

    data class UiState(
        val onSeason: Boolean = true,
        val isLoading: Boolean = false,
        val currentNameArticle: String = "",
        val articlesList: List<StockModel> = emptyList(),
        val filteredList: List<StockModel> = emptyList(),
        val detailList: List<StockDetail> = emptyList(),
        val newOrder: OrderModel = OrderModel(
            id = 0,
            clientId = "CP01",
            clientName = "Seleccionar",
            userId = "",
            userName = "",
            comments = emptyList(),
            deliveryTime = "",
            date = "",
            orderDetail = mutableListOf(),
            isComplete = false,
            inProgress = false,
            isFinished = false,
            isPending = true,
        ),
        val errorMessage: String? = null,
        val clientList: List<ClientModel> = emptyList()
    )

    sealed class UiEvent {
        data class OrderSent(val message: String) : UiEvent()
        data class OrderInProgress(val message: String) : UiEvent()
        data class ShowError(val message: String) : UiEvent()
    }

    init {
        getUser()
        getArticles()
        getLocalDate()
        getLastId()
    }

    private fun getUser() {
        viewModelScope.launch {
            userRepository.user.collect { user ->
                if (user != null) {
                    _state.update {
                        it.copy(
                            newOrder = it.newOrder.copy(
                                userId = user.userId,
                                userName = "${user.name} ${user.lastName}"
                            )
                        )
                    }
                }
            }
        }
    }

    private fun getLastId() {
        viewModelScope.launch {
            val lastId = orderUsesCases.getLastOrderId()
            _state.update {
                it.copy(newOrder = it.newOrder.copy(id = (lastId ?: 0) + 1))
            }
        }
    }

    private fun getLocalDate() {
        val formatDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        _state.update {
            it.copy(newOrder = it.newOrder.copy(date = formatDate))
        }
    }

    private fun getArticles() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val articles = orderUsesCases.getStock(_state.value.onSeason)
                _state.update {
                    it.copy(
                        articlesList = articles,
                        filteredList = articles,
                        currentNameArticle = articles.firstOrNull()?.name.orEmpty(),
                        isLoading = false
                    )
                }
                articles.firstOrNull()?.let { getStockById(it.id) }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = e.message, isLoading = false) }
            }
        }
    }

    fun filterArticleList(query: String) {
        val filtered = if (query.isEmpty()) _state.value.articlesList
        else _state.value.articlesList.filter { it.name.contains(query, true) }
        _state.update { it.copy(filteredList = filtered) }
    }

    private fun saveComments(comment: String) {
        val trimmed = comment.trim()
        if (trimmed.isNotEmpty()) {
            val updated = _state.value.newOrder.comments.toMutableList().apply {
                add(CommentModel(trimmed, _state.value.newOrder.date))
            }
            _state.update {
                it.copy(newOrder = it.newOrder.copy(comments = updated))
            }
        }
    }

    fun setOnSeason(value: Boolean) {
        _state.update { it.copy(onSeason = value, detailList = emptyList()) }
        getArticles()
    }

    fun getStockById(idStock: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val detail = orderUsesCases.getStockById(idStock)
                _state.update { it.copy(detailList = detail, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = e.message, isLoading = false) }
            }
        }
    }

    fun setCurrentName(name: String) {
        _state.update { it.copy(currentNameArticle = name) }
    }

    fun upsertOrder(order: OrderDetailModel, delete: Boolean) {
        viewModelScope.launch {
            val updatedList = updateOrderList(_state.value.newOrder.orderDetail, order, delete)
            _state.update {
                it.copy(newOrder = it.newOrder.copy(orderDetail = updatedList.toMutableList()))
            }
        }
    }

    private fun updateOrderList(
        current: List<OrderDetailModel>,
        order: OrderDetailModel,
        delete: Boolean
    ): List<OrderDetailModel> {
        val list = current.toMutableList()
        val index = list.indexOfFirst { it.id == order.id }

        return when {
            delete -> list.apply { removeAll { it.id == order.id } }
            index != -1 -> list.apply { this[index] = order }
            order.modules > 0 -> list.apply { add(order) }
            else -> list
        }
    }

    fun checkOrderEmpty() = _state.value.newOrder.orderDetail.isEmpty()

    private fun String.isNotSelected() = this != "Seleccionar"

    fun checkOrder(comment: String) {
        if (comment.isNotEmpty()) saveComments(comment)

        val isValid = _state.value.newOrder.orderDetail.isNotEmpty() &&
                _state.value.newOrder.clientId.isNotEmpty() &&
                _state.value.newOrder.clientName.isNotEmpty() &&
                _state.value.newOrder.clientName.isNotSelected() &&
                _state.value.newOrder.userId.isNotEmpty()

        _state.update { it.copy(newOrder = it.newOrder.copy(isComplete = isValid)) }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val updatedOrder = _state.value.newOrder
            if (isValid) {
                _event.emit(UiEvent.OrderInProgress("Enviando pedido..."))
                val result = orderUsesCases.sendOrder(updatedOrder)
                if (result) {
                    _event.emit(UiEvent.OrderSent("Pedido N° ${_state.value.newOrder.id} enviado"))
                } else
                    _event.emit(UiEvent.ShowError("Error al enviar la orden"))
            } else {
                _event.emit(UiEvent.ShowError("Pedido incompleto"))
            }
            _state.update { it.copy(isLoading = true) }
        }
    }

    fun resetOrder() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    newOrder = OrderModel(
                        id = 0,
                        clientId = "",
                        clientName = "Seleccionar",
                        userId = "",
                        comments = emptyList(),
                        deliveryTime = "",
                        date = "",
                        orderDetail = mutableListOf(),
                        isComplete = false,
                        inProgress = false,
                        isFinished = false,
                        isPending = true,
                        userName = ""
                    )
                )
            }
            getLocalDate()
            getLastId()
            getUser()
        }
    }

    fun getClientList() {
        viewModelScope.launch {
            if (_state.value.newOrder.userId != "") {
                val list = clientRepository.getClients(_state.value.newOrder.userId)
                if (list.isNotEmpty())
                    _state.update { it.copy(clientList = list) }
            }
        }
    }

    fun setClient(client: ClientModel) {
        _state.update {
            it.copy(
                newOrder = it.newOrder.copy(
                    clientId = client.id,
                    clientName = client.name
                )
            )
        }
    }
}
