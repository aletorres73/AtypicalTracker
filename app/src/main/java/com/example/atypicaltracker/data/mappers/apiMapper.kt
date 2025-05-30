package com.example.atypicaltracker.data.mappers

import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.domain.model.remote.HTMLApiModel
import com.example.atypicaltracker.domain.model.remote.Prices
import com.example.atypicaltracker.domain.model.remote.StockColorGroup
import com.example.atypicaltracker.domain.model.remote.StockSize

fun StockModel.toApiModel(): HTMLApiModel {
    // Agrupar el módulo por color
    val groupedByColor = mutableMapOf<String, MutableList<StockSize>>()

    module.forEach { (key, quantity) ->
        val parts = key.split("_")
        if (parts.size == 2) {
            val color = parts[0]
            val size = parts[1].toIntOrNull()
            if (size != null) {
                val stockSize = StockSize(size = size, quantity = quantity)
                groupedByColor.getOrPut(color) { mutableListOf() }.add(stockSize)
            }
        }
    }

    // Convertir a lista de StockColorGroup
    val stockByColors = groupedByColor.entries.mapIndexed { index, entry ->
        StockColorGroup(
            color = entry.key,
            size = entry.value.sortedBy { it.size },
            first = index == 0,
            imageUrl = image,
            imageName = image.substringAfterLast("/")
        )
    }

    return HTMLApiModel(
        id = id,
        name = name,
        brand = "ATYPICAL", // Cambiar si tenés esta info
        prices = Prices(
            retail = price.toDouble(),
            wholesale = price * 0.8
        ),
        category = "", // Cambiar si tenés esta info
        gender = "",       // Cambiar si tenés esta info
        stockByColors = stockByColors
    )
}
