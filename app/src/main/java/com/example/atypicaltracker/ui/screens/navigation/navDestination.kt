package com.example.atypicaltracker.ui.screens.navigation

import kotlinx.serialization.Serializable

@Serializable
object NavSplash

@Serializable
data class NavStock(val emailUser: String = "")

@Serializable
data class NavUser(val emailUser: String = "")

@Serializable
object NavOrders

@Serializable
object NavSetOrder

@Serializable
data class NavStockDetail(val stockName: String = "")

@Serializable
object NavLogin

@Serializable
object NavClients

@Serializable
object PdfPreview

