package com.example.atypicaltracker.domain.model.local

import androidx.annotation.Keep
import com.google.firebase.firestore.PropertyName

data class OrderDetailModel(
    val id: String,
    val article: String,
    val modules: Int,
    val color: String,
)

@Keep
data class OrderDetailRemoteResult(
    @get:PropertyName("ID_ARTICULO")
    @set:PropertyName("ID_ARTICULO")
    var id: String = "",
    @get:PropertyName("ARTICULO")
    @set:PropertyName("ARTICULO")
    var article: String = "",
    @get:PropertyName("CANTIDAD")
    @set:PropertyName("CANTIDAD")
    var quantity: Int = 0,
    @get:PropertyName("COLOR")
    @set:PropertyName("COLOR")
    var color: String = "",
)

fun OrderDetailModel.toOrderDetailRemoteResult() = OrderDetailRemoteResult(
    id = id,
    article = article,
    quantity = modules,
    color = color,
)

fun OrderDetailRemoteResult.toOrderDetailModel() = OrderDetailModel(
    id = id,
    article = article,
    modules = quantity,
    color = color,
)
