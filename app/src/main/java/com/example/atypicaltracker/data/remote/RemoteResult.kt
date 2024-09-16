package com.example.atypicaltracker.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
@Serializable
data class RemoteResult(
    @SerialName("ID") val stockId: String,
    @SerialName("ARTICULOS") val product: String,
    @SerialName("COLOR") val color: String,
    @SerialName("PROCESO") val production: Int,
    @SerialName("STOCK ACTUALIZADO") val stock: Int
)