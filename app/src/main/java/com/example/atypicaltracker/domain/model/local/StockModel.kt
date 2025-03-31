package com.example.atypicaltracker.domain.model.local

data class StockModel(
    var id: String = "",
    var stockId: String = "",
    var name: String = "",
    var image: String = "",
    var module: Map<String, Int> = mapOf(),
    var price: Int = 0,
    var onSeason: Boolean = false,
    var comments: String = "",
)

// Datos de prueba
val testStockItems = listOf(
    StockModel(
        id = "1",
        stockId = "1",
        name = "Zapatilla Runner",
        price = 120,
        module = mapOf("Adult" to 42)
    ),
    StockModel(
        id = "2",
        stockId = "1",
        name = "Sandalia Verano",
        price = 80,
        module = mapOf("Kid" to 28)
    )
)
