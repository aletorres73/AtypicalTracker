package com.example.atypicaltracker.data.repository

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.atypicaltracker.data.service.AuthenticationService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthenticationRepository @Inject constructor(private val auth: AuthenticationService) {

    private var user by mutableStateOf(DataUser())

    data class DataUser(
        var email: String = "",
        var password: String = "",
        var isLogged: Boolean = false
    )

    fun getCurrentUser(): Boolean {
        user = DataUser(
            isLogged = auth.getCurrentUser(),
        )
        return user.isLogged
    }

    fun getUserEmail() = auth.getUserEmail()

    suspend fun logUser(email: String, password: String) = auth.logUser(email, password)

    fun signOutUser(): Boolean {
        return if (auth.signOutUser()) {
            user = DataUser(isLogged = false)
            Log.i("AuthenticationRepository", "signOutUser: ${user.isLogged}")
            true
        } else {
            Log.i("AuthenticationRepository", "Error on signOutUser: ${user.isLogged}")
            false
        }

    }

}