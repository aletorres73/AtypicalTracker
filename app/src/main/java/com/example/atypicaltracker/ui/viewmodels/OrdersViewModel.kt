package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.UserRepository
import com.example.atypicaltracker.domain.entities.OrderStatus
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
        val errorMessage: String? = null,
        val userId: String = ""
    )

    init {
        getOrders(orderStatus = OrderStatus.Pending)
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
}

