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
        currentUser?.let {
            val name = it.displayName
            val email = it.email
            val data = it.providerData
            Log.i("AuthenticationService", "getCurrentuser() -> Current user: $name, $email, $data")
        }
        return currentUser != null
    }

    suspend fun logUser(email: String, password: String): Boolean {
        return try {
            val task = auth.signInWithEmailAndPassword(email, password).await()
            Log.i("AuthenticationService", "logUser() ->: ${task.user} ")
            task.user != null
        } catch (e: Exception) {
            Log.e("AuthenticationService", "logUser: $e")
            false
        }
    }

    fun signOutUser(): Boolean {
        return try {
            auth.signOut()
            true
        } catch (e: Exception) {
            Log.e("AuthenticationService", "userSessionOut(): $e")
            false
        }
    }


}