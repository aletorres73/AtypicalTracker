package com.example.atypicaltracker.domain.model.mappers.usersmappers

import com.example.atypicaltracker.domain.model.local.Users

fun Users.isIncomplete(): Boolean {
    return userId.isEmpty() || name.isEmpty() || lastName.isEmpty() || email.isEmpty() || rol.isEmpty()
}

fun String.nextUserId(): String {
    val currentId = this.split("U").last().toIntOrNull() ?: 0
    return "U${(currentId + 1)}"
}