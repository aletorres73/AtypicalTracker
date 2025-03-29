package com.example.atypicaltracker.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object NavSplash

@Serializable
object NavStock

@Serializable
data class NavStockDetail(val stockName: String)

@Serializable
object NavLogin

@Serializable
object PdfPreview