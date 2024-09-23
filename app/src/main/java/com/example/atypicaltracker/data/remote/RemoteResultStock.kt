package com.example.atypicaltracker.data.remote

import com.google.firebase.firestore.PropertyName

data class RemoteResultStock(
    @get:PropertyName("Nombre")
    @set:PropertyName("Nombre")
    var name: String = "",

    @get: PropertyName("Imagen")
    @set: PropertyName("Imagen")
    var image: String? = "",
)