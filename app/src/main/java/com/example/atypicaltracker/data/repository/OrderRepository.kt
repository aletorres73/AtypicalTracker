package com.example.atypicaltracker.data.repository

import android.util.Log
import com.example.atypicaltracker.data.service.OrderService
import com.example.atypicaltracker.domain.model.local.OrderRemoteResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(private val service: OrderService) {

    private var newOrder = OrderRemoteResult()

    fun loadingNewOrder(order: OrderRemoteResult) {
        newOrder = order
        Log.d("StockRepository", "Current order: $newOrder")
//        dbOrder.loadingNewOrder(order)
    }

    fun getCurrentOrder() = newOrder

}