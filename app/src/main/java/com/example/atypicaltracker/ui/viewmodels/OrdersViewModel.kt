package com.example.atypicaltracker.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
        /*        val current: OrderModel = OrderModel(
                    id = 0,
                    clientId = "",
                    clientName = "",
                    comments = listOf(),
                    deliveryTime = "",
                    date = "",
                    orderDetail = listOf(),
                    isEmpty = true,
                    inProgress = false,
                    userId = "",
                    isFinished = false,
                    isPending = true
                ),*/
        val orderList: MutableList<OrderModel> = mutableListOf(),
        val selectedTabIndex: Int = 0,
        val errorMessage: String? = null
    )

    fun saveOrder(order: OrderModel) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
//            val success = ordersUseCase.loadOrMergeOrder(order)
            val success = setNewOrder(order)
            _state.update {
                it.copy(
                    isLoading = false,
//                    current = order,
                    errorMessage = if (!success) "Error al guardar el pedido" else null
                )
            }
        }
    }

    private fun setNewOrder(order: OrderModel): Boolean {
        return try {
            _state.value.orderList.add(order)
        } catch (e: Exception) {
            false
        }
    }
}