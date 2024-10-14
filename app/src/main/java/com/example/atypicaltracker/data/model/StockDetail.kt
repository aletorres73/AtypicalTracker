package com.example.atypicaltracker.data.model

data class StockDetail(
    val id: String,
    val name: String,
    val color: String,
    val production: Int,
    val stock: Int,
    val image: String,
    val notDispatched: Int,
    val price: Int,
    val module: Map<String, Int>
)