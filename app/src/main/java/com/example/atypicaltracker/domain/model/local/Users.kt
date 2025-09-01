package com.example.atypicaltracker.domain.model.local

data class Users(
    val userId: String = "",
    val name: String = "",
    val lastName: String = "",
    val email: String = "",
    val rol: String = "" // user, admin, dev
)

fun Users.isIncomplete(): Boolean {
    return userId.isEmpty() || name.isEmpty() || lastName.isEmpty() || email.isEmpty() || rol.isEmpty()
}