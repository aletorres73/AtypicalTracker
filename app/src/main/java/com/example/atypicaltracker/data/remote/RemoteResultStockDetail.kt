package com.example.atypicaltracker.data.remote

import com.google.firebase.firestore.PropertyName

data class RemoteResultStockDetail(
    @get:PropertyName("ID")
    @set:PropertyName("ID")
    var stockId: String = "",
    @get: PropertyName("ARTICULO")
    @set: PropertyName("ARTICULO")
    var product: String = "",
    @get: PropertyName("COLOR")
    @set: PropertyName("COLOR")
    var color: String = "",
    @get: PropertyName("PROCESO")
    @set: PropertyName("PROCESO")
    var production: Int = 0,
    @get: PropertyName("STOCK ACTUALIZADO")
    @set: PropertyName("STOCK ACTUALIZADO")
    var stock: Int = 0,
    @get: PropertyName("IMAGEN")
    @set: PropertyName("IMAGEN")
    var image: String = "",
    @get: PropertyName("POR DESPACHAR")
    @set: PropertyName("POR DESPACHAR")
    var notDispatched: Int = 0,
    @get: PropertyName("PRECIO")
    @set: PropertyName("PRECIO")
    var price: Int = 0,
    @get: PropertyName("CURVA")
    @set: PropertyName("CURVA")
    var module: Map<String, Int> = mapOf()


)