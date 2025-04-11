package com.example.atypicaltracker.domain.model.remote

import androidx.annotation.Keep
import com.example.atypicaltracker.domain.model.local.StockModel
import com.google.firebase.firestore.PropertyName

@Keep
data class RemoteResultStock(
    @get:PropertyName("ID")
    @set:PropertyName("ID")
    var id: String = "",
    @get:PropertyName("ID STOCK")
    @set:PropertyName("ID STOCK")
    var stockId: String = "",
    @get: PropertyName("ARTICULO")
    @set: PropertyName("ARTICULO")
    var name: String = "",
    @get: PropertyName("IMAGEN")
    @set: PropertyName("IMAGEN")
    var image: String = "",
    @get: PropertyName("CURVA")
    @set: PropertyName("CURVA")
    var module: Map<String, Int> = mapOf(),
    @get: PropertyName("PRECIO")
    @set: PropertyName("PRECIO")
    var price: Int = 0,
    @get:PropertyName("TEMPORADA ACTUAL")
    @set:PropertyName("TEMPORADA ACTUAL")
    var onSeason: Boolean = false,
    @get:PropertyName("COMENTARIOS")
    @set:PropertyName("COMENTARIOS")
    var comments: String = "",
    @get:PropertyName("PRINCIPAL")
    @set:PropertyName("PRINCIPAL")
    var first: Boolean = false

)

fun RemoteResultStock.toStockModel() = StockModel(
    id = id,
    stockId = stockId,
    name = name,
    image = image,
    module = module,
    price = price,
    onSeason = onSeason,
    comments = comments
)