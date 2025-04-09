package com.example.atypicaltracker.domain.entities

sealed class Images(val url: String) {
    data object Empty :
        Images("https://firebasestorage.googleapis.com/v0/b/atypicaltracker.appspot.com/o/Common%2FempyImage_general.png?alt=media&token=43bdbfd5-4ff0-43f5-9873-da084f5c17be")
}