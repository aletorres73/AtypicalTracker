package com.example.atypicaltracker.domain.remote

import android.util.Log
import androidx.compose.animation.core.snap
import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.data.remote.RemoteResult
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.toObject
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockService @Inject constructor() {

    companion object {
        const val COLLECTION_STOCK = "SincronizarStock"
    }

    private val db = Firebase.firestore

    suspend fun getCollections(): List<RemoteResult> {
        return try {
             db
                .collection(COLLECTION_STOCK)
                .get()
                .await()
                .documents
                .mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(RemoteResult::class.java)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "firestore getCollections: ", e)
            emptyList()
        }
    }
}