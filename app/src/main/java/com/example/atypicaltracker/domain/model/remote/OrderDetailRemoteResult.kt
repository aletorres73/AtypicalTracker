package com.example.atypicaltracker.domain.model.remote

import androidx.annotation.Keep
import com.google.firebase.firestore.PropertyName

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
    @get:PropertyName("MODULOS")
    @set:PropertyName("MODULOS")
    var modules: Int = 0,
    @get:PropertyName("COLOR")
    @set:PropertyName("COLOR")
    var color: String = "",
)
