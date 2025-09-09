package com.example.atypicaltracker.domain.model.remote

import com.google.firebase.firestore.PropertyName

data class RemoteResultClientModel(
    @get:PropertyName("CLIENTE_ID")
    @set:PropertyName("CLIENTE_ID")
    var id: String = "",
    @get:PropertyName("RAZON SOCIAL")
    @set:PropertyName("RAZON SOCIAL")
    var name: String = ""
)