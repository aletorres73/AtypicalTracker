package com.example.atypicaltracker.domain.usescase

import com.example.atypicaltracker.data.repository.OrderRepository
import com.example.atypicaltracker.domain.model.local.OrderDetailModel
import com.example.atypicaltracker.domain.model.local.OrderDetailRemoteResult
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.model.local.OrderRemoteResult
import javax.inject.Inject

class OrdersUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    fun loadOrMergeOrder(order: OrderModel) {
        val currentOrder = repository.getCurrentOrder().toDomain()

        val finalOrder = if (!currentOrder.isEmpty) {
            currentOrder.copy(
                id = order.id.ifEmpty { currentOrder.id },
                clientId = order.clientId.ifEmpty { currentOrder.clientId },
                comments = order.comments.ifEmpty { currentOrder.comments },
                deliveryTime = order.deliveryTime.ifEmpty { currentOrder.deliveryTime },
                date = order.date.ifEmpty { currentOrder.date },
                orderDetail = order.orderDetail.ifEmpty { currentOrder.orderDetail }
            )
        } else {
            order
        }

        repository.loadingNewOrder(finalOrder.toRemoteResult())
    }

    private fun OrderModel.toRemoteResult() = OrderRemoteResult(
        id = id,
        clientId = clientId,
        comments = comments,
        deliveryTime = deliveryTime,
        date = date,
        orderDetail = orderDetail.map { it.toRemote() }
    )

    private fun OrderDetailModel.toRemote() = OrderDetailRemoteResult(
        article = article,
        quantity = quantity,
        color = color
    )

    private fun OrderRemoteResult.toDomain(): OrderModel {
        val orderDetailList = orderDetail.map { it.toDomain() }
        return OrderModel(
            id = id,
            clientId = clientId,
            comments = comments,
            deliveryTime = deliveryTime,
            date = date,
            orderDetail = orderDetailList,
            isEmpty = id.isEmpty(),
            inProgress = id.isNotEmpty() || comments.isNotEmpty() || orderDetailList.isNotEmpty()
        )
    }

    private fun OrderDetailRemoteResult.toDomain() = OrderDetailModel(
        article = article,
        quantity = quantity,
        color = color
    )
}

