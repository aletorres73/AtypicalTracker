package com.example.atypicaltracker.domain.model.remote

import androidx.annotation.Keep
import com.google.firebase.firestore.PropertyName

@Keep
data class RemoteResultUser(
    @get:PropertyName("ID")
    @set:PropertyName("ID")
    var userId: String = "",
    @get:PropertyName("NOMBRE")
    @set:PropertyName("NOMBRE")
    var name: String = "",
    @get:PropertyName("APELLIDO")
    @set:PropertyName("APELLIDO")
    var lastName: String = "",
    @get:PropertyName("EMAIL")
    @set:PropertyName("EMAIL")
    var email: String = "",
    @get:PropertyName("ROL")
    @set:PropertyName("ROL")
    var rol: String = "" // user, admin, dev
)