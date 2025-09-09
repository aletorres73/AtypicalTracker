package com.example.atypicaltracker.domain.model.local

data class Users(
    val userId: String = "",
    val name: String = "",
    val lastName: String = "",
    val email: String = "",
    val rol: String = "" // user, admin, dev
)

