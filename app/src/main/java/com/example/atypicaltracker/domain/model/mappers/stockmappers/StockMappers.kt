package com.example.atypicaltracker.domain.model.mappers.stockmappers

import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.domain.model.remote.RemoteResultStock
import com.example.atypicaltracker.domain.model.remote.RemoteResultStockDetail

fun RemoteResultStock.toStockModel() = StockModel(
    id = id,
    stockId = stockId,
    name = name,
    image = image,
    module = module,
    price = price,
    onSeason = onSeason,
    comments = comments
)

fun RemoteResultStockDetail.toStockDetailModel() = StockDetail(
    id = id,
    idStock = idStock,
    color = color,
    production = production,
    stock = stock,
    image = image,
    notDispatched = notDispatched,
)
