package com.example.atypicaltracker.domain.model.local

import com.google.firebase.firestore.PropertyName

data class OrderModel(
    val id: String,
    val clientId: String,
    val clientName: String,
    val userId: String,
    val comments: List<String>,
    val deliveryTime: String,
    val date: String,
    val orderDetail: List<OrderDetailModel>,
    val isEmpty: Boolean,
    val inProgress: Boolean,
    val isFinished: Boolean,
    val isPending: Boolean //agregar una variable el estado de la orden
)

data class OrderRemoteResult(
    @get:PropertyName("ID")
    @set:PropertyName("ID")
    var id: String = "",
    @get:PropertyName("ID CLIENTE")
    @set:PropertyName("ID CLIENTE")
    var clientId: String = "",
    @get:PropertyName("NOMBRE CLIENTE")
    @set:PropertyName("NOMBRE CLIENTE")
    var clientName: String = "",
    @get:PropertyName("COMENTARIOS")
    @set:PropertyName("COMENTARIOS")
    var comments: List<String> = listOf(),
    @get:PropertyName("PLAZO DE ENTREGA")
    @set:PropertyName("PLAZO DE ENTREGA")
    var deliveryTime: String = "",
    @get:PropertyName("FECHA")
    @set:PropertyName("FECHA")
    var date: String = "",
    @get:PropertyName("ARTICULOS")
    @set:PropertyName("ARTICULOS")
    var orderDetail: List<OrderDetailRemoteResult> = listOf(),
    @get:PropertyName("VACIO")
    @set:PropertyName("VACIO")
    var isEmpty: Boolean = true,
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