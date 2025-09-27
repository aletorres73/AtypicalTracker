package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.UserRepository
import com.example.atypicaltracker.domain.entities.OrderStatus
import com.example.atypicaltracker.domain.model.local.CommentModel
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.usescase.OrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val ordersUseCase: OrdersUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> get() = _state

    data class UiState(
        val isLoading: Boolean = false,
        val orderList: List<OrderModel> = emptyList(),
        val orderDetailSelected: OrderModel = OrderModel(
            id = 0,
            clientId = "",
            clientName = "",
            userId = "",
            comments = emptyList(),
            deliveryTime = "",
            date = "",
            orderDetail = mutableListOf(),
            isComplete = false,
            inProgress = false,
            isFinished = false,
            isPending = false,
            userName = ""
        ),
        val errorMessage: String? = null,
        val userId: String = ""
    )

    init {
        getOrders(orderStatus = OrderStatus.Pending)
    }

    fun showOrderSelected(order: OrderModel) {
        _state.update { it.copy(orderDetailSelected = order) }
    }

    fun getOrders(orderStatus: OrderStatus) {
        viewModelScope.launch {
            val user = userRepository.user.first() // obtiene el valor actual
            if (user != null) {
                _state.update { it.copy(isLoading = true, userId = user.userId) }
            }

            val orderList = user?.let { ordersUseCase.getOrders(orderStatus, it.userId) }
            if (orderList != null) {
                _state.update { it.copy(isLoading = false, orderList = orderList) }
                Log.i("OrdersViewModel", "Orders: $orderList")
            } else {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error al obtener los pedidos"
                    )
                }
                Log.e("OrdersViewModel", "Error al obtener los pedidos")
            }
        }

    }

    fun addComments(comments: List<CommentModel>) {
        viewModelScope.launch {
            val order = _state.value.orderDetailSelected
            order.comments = comments
            val result = ordersUseCase.updateOrder(order, order.id.toString())
            if (result)
                _state.update { it.copy(orderDetailSelected = it.orderDetailSelected.copy(comments = comments)) }
        }
    }
}

