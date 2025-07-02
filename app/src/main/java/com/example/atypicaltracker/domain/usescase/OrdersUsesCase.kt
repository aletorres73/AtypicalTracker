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
    suspend fun getStock(onSeason: Boolean) = repository.getStock(onSeason)

    suspend fun getStockById(id: String) = repository.getStockById(id)

    suspend fun loadOrMergeOrder(newOrder: OrderModel): Boolean {
        val currentOrder = repository.getCurrentOrder().toDomain()
        return if (!currentOrder.isEmpty) {
            val dataMap = currentOrder.toRemoteResult().toNonEmptyMap(currentOrder)
            repository.updateOrder(dataMap, currentOrder.id)
        } else
            repository.setNewOrder(currentOrder.toRemoteResult())
    }

    fun getCurrentOrder() = repository.getCurrentOrder().toDomain()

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
            clientName = clientName,
            comments = comments,
            deliveryTime = deliveryTime,
            date = date,
            orderDetail = orderDetailList,
            isEmpty = id.isEmpty(),
            inProgress = id.isNotEmpty() || comments.isNotEmpty() || orderDetailList.isNotEmpty(),
            userId = userId,
            isFinished = isFinished,
            isPending = isPending
        )
    }

    private fun OrderRemoteResult.toNonEmptyMap(currentOrder: OrderModel): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        if (id.isNotEmpty()) map["ID"] = id
        if (clientId.isNotEmpty()) map["ID CLIENTE"] = clientId
        if (comments.isNotEmpty()) map["COMENTARIOS"] = comments
        if (deliveryTime.isNotEmpty()) map["PLAZO DE ENTREGA"] = deliveryTime
        if (date.isNotEmpty()) map["FECHA"] = date
        if (orderDetail.isNotEmpty()) map["ARTICULOS"] = orderDetail.map { it.toNonEmptyMap() }

        map["VACIO"] = isEmpty
        map["EN PROCESO"] = inProgress

        return map
    }

    private fun OrderDetailRemoteResult.toNonEmptyMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>()

        if (article.isNotEmpty()) map["ARTICULO"] = article
        if (quantity > 0) map["CANTIDAD"] = quantity
        if (color.isNotEmpty()) map["COLOR"] = color

        return map
    }


    private fun OrderDetailRemoteResult.toDomain() = OrderDetailModel(
        article = article,
        quantity = quantity,
        color = color
    )
}

