package com.example.atypicaltracker.data.service

import com.example.atypicaltracker.domain.model.local.OrderDetailRemoteResult
import com.example.atypicaltracker.domain.model.local.OrderRemoteResult
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderService @Inject constructor(private val db: FirebaseFirestore) {
    companion object {
        const val COLLECTION_ORDERS = "orders"

        val OBJECT_ORDER = OrderRemoteResult::class.java
        val OBJET_ORDER_DETAIL = OrderDetailRemoteResult::class.java
    }

}