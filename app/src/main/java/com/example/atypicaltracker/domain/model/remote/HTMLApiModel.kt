package com.example.atypicaltracker.domain.model.remote

import kotlinx.serialization.Serializable

@Serializable
data class HTMLApiModel(
    val id: String,
    val name: String,
    val brand: String,
    val prices: Prices,
    val category: String,
    val gender: String,
    val stockByColors: List<StockColorGroup>,
)

@Serializable
data class StockColorGroup(
    val color: String,
    val size: List<StockSize>,
    val first: Boolean,
    val imageUrl: String,
    val imageName: String,
)

@Serializable
data class StockSize(
    val size: Int,
    val quantity: Int,
)

@Serializable
data class Prices(
    val retail: Double,
    val wholesale: Double,
)