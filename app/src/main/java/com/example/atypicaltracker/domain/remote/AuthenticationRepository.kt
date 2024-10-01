package com.example.atypicaltracker.domain.remote

import com.example.atypicaltracker.domain.service.AuthenticationService
import javax.inject.Inject

class AuthenticationRepository @Inject constructor(private val auth: AuthenticationService) {
    suspend fun getCurrentUser(): Boolean {
        return auth.getCurrentUser()
    }

    suspend fun logUser(email: String, password: String): Boolean {
        return auth.logUser(email, password)
    }

}