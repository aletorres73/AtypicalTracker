package com.example.atypicaltracker.domain.model.remote

import com.example.atypicaltracker.domain.model.local.CommentModel
import com.google.firebase.firestore.PropertyName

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
    var userId: String = "",
    @get:PropertyName("NOMBRE USUARIO")
    @set:PropertyName("NOMBRE USUARIO")
    var userName: String = ""
)
