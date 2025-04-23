package com.example.atypicaltracker.domain.model.local

import androidx.annotation.Keep
import com.google.firebase.firestore.PropertyName

data class OrderDetailModel(
    val article: String,
    val quantity: Int,
    val color: String,
)

@Keep
data class OrderDetailRemoteResult(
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