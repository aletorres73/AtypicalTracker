package com.example.atypicaltracker.domain.service

import android.util.Log
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthenticationService @Inject constructor() {

    private val auth = Firebase.auth

    fun getCurrentUser(): Boolean {
        val currentUser = auth.currentUser
        Log.i("AuthenticationService", "Current user: ${currentUser != null}")
        return currentUser != null
    }

    suspend fun logUser(email: String, password: String): Boolean {
        return try {
            val task = auth.signInWithEmailAndPassword(email, password).await()
            task.user != null
        } catch (e: Exception) {
            Log.e("Authentication Service", "logUser: $e")
            false
        }
    }

}