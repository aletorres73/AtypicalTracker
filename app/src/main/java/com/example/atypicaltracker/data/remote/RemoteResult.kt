package com.example.atypicaltracker.data.remote

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class RemoteResult(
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
    var image: String? = ""
)