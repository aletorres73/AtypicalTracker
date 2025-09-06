package com.example.atypicaltracker.data.service

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthenticationService @Inject constructor(private val auth: FirebaseAuth) {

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
            Log.i("AuthenticationService", "logUser() ->: ${task.user?.email} ")
            task.user != null
        } catch (e: Exception) {
            Log.e("AuthenticationService", "logUser: $e")
            false
        }
    }

    fun signOutUser(): Boolean {
        return try {
            auth.signOut()
            Log.i("AuthenticationService", "userSessionOut() ->: ${auth.currentUser?.email}  ")
            true
        } catch (e: Exception) {
            Log.e("AuthenticationService", "userSessionOut(): $e")
            false
        }
    }

    fun getUserEmail() = auth.currentUser?.email
}