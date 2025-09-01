package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.domain.entities.OrderStatus
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.usescase.OrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val ordersUseCase: OrdersUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> get() = _state

    data class UiState(
        val isLoading: Boolean = false,
        val orderList: List<OrderModel> = emptyList(),
        val errorMessage: String? = null
    )

    init {
        getOrders(orderStatus = OrderStatus.Pending)
    }

    fun getOrders(orderStatus: OrderStatus) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val orderList = ordersUseCase.getOrders(orderStatus)

            _state.update { it.copy(isLoading = false, orderList = orderList) }
            Log.i("OrdersViewModel", "Orders: $orderList")

        }
    }
}
