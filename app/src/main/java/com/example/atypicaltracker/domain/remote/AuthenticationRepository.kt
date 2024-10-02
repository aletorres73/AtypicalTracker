package com.example.atypicaltracker.domain.remote

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.atypicaltracker.domain.service.AuthenticationService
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
        user = DataUser(isLogged = auth.getCurrentUser())
        return user.isLogged
    }

    suspend fun logUser(email: String, password: String): Boolean {
        user = DataUser(
            isLogged = auth.logUser(email, password)
        )
        return user.isLogged
    }

    fun signOutUser() {
        if (auth.signOutUser()) user = DataUser(isLogged = false)
    }

}