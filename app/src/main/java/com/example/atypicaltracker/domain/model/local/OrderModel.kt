package com.example.atypicaltracker.domain.model.local

import com.google.firebase.firestore.PropertyName

data class OrderModel(
    val id: Int,
    val clientId: String,
    val clientName: String,
    val userId: String,
    val comments: List<CommentModel>, // comentario y fecha
    val deliveryTime: String,
    val date: String,
    val orderDetail: MutableList<OrderDetailModel>,
    val isComplete: Boolean,
    val inProgress: Boolean,
    val isFinished: Boolean,
    val isPending: Boolean //agregar una variable el estado de la orden
)

data class OrderRemoteResult(
    @get:PropertyName("ID")
    @set:PropertyName("ID")
    var id: Int = 0,
    @get:PropertyName("ID CLIENTE")
    @set:PropertyName("ID CLIENTE")
    var clientId: String = "",
    @get:PropertyName("NOMBRE CLIENTE")
    @set:PropertyName("NOMBRE CLIENTE")
    var clientName: String = "",
    @get:PropertyName("COMENTARIOS")
    @set:PropertyName("COMENTARIOS")
    var comments: List<CommentModel> = listOf(),
    @get:PropertyName("PLAZO DE ENTREGA")
    @set:PropertyName("PLAZO DE ENTREGA")
    var deliveryTime: String = "",
    @get:PropertyName("FECHA")
    @set:PropertyName("FECHA")
    var date: String = "",
    @get:PropertyName("ARTICULOS")
    @set:PropertyName("ARTICULOS")
    var orderDetail: MutableList<OrderDetailRemoteResult> = mutableListOf(),
    @get:PropertyName("COMPLETADO")
    @set:PropertyName("COMPLETADO")
    var isComplete: Boolean = false,
    @get:PropertyName("EN PROCESO")
    @set:PropertyName("EN PROCESO")
    var inProgress: Boolean = false,
    @get:PropertyName("FINALIZADO")
    @set:PropertyName("FINALIZADO")
    var isFinished: Boolean = false,
    @get:PropertyName("PENDIENTE")
    @set:PropertyName("PENDIENTE")
    var isPending: Boolean = true,
    @get:PropertyName("ID USUARIO")
    @set:PropertyName("ID USUARIO")
    var userId: String = ""
)

data class CommentModel(
    var text: String = "",
    var date: String = ""
)


fun OrderModel.toOrderRemoteResult() = OrderRemoteResult(
    id = id,
    clientId = clientId,
    clientName = clientName,
    comments = comments,
    deliveryTime = deliveryTime,
    date = date,
    orderDetail = orderDetail.map { it.toOrderDetailRemoteResult() }.toMutableList(),
    isComplete = isComplete,
    inProgress = inProgress,
    isFinished = isFinished,
    isPending = isPending,
    userId = userId
)

fun OrderRemoteResult.toOrderModel() = OrderModel(
    id = id,
    clientId = clientId,
    clientName = clientName,
    comments = comments,
    deliveryTime = deliveryTime,
    date = date,
    orderDetail = orderDetail.map { it.toOrderDetailModel() }.toMutableList(),
    isComplete = isComplete,
    inProgress = inProgress,
    isFinished = isFinished,
    isPending = isPending,
    userId = userId


)