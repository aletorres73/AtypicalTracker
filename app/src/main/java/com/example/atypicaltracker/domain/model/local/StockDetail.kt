package com.example.atypicaltracker.domain.model.local

data class StockDetail(
    val id: String,
    val idStock: String,
    val color: String,
    val production: Int,
    val stock: Int,
    val image: String,
    val notDispatched: Int,
)

val testStockDetails = listOf(
    StockDetail(
        id = "1",
        idStock = "1",
        color = "Negro",
        stock = 50,
        production = 100,
        image = "",
        notDispatched = 0
    ),
    StockDetail(
        id = "1",
        idStock = "2",
        color = "Blanco",
        stock = 30,
        production = 80,
        image = "",
        notDispatched = 0
    ),
    StockDetail(
        id = "2",
        idStock = "3",
        color = "Azul",
        stock = 20,
        production = 40,
        image = "",
        notDispatched = 0
    ),
    StockDetail(
        id = "2",
        idStock = "3",
        color = "Blanco",
        stock = 20,
        production = 40,
        image = "",
        notDispatched = 0
    )
)