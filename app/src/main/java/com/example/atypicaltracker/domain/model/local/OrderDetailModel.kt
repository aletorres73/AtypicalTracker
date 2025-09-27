package com.example.atypicaltracker.domain.model.local

data class OrderDetailModel(
    val id: String,
    val article: String,
    val modules: Int,
    val quantity: Int,
    val color: String,
)


