package com.example.atypicaltracker.data.repository

import com.example.atypicaltracker.data.service.UsersService
import com.example.atypicaltracker.domain.entities.toDomain
import com.example.atypicaltracker.domain.entities.toRemoteDomain
import com.example.atypicaltracker.domain.model.local.Users
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val service: UsersService
) {
    private val _user = MutableStateFlow<Users?>(null)
    val user: StateFlow<Users?> = _user.asStateFlow()

    private val _lastUserID = MutableStateFlow<String?>(null)
    val lastUserID: StateFlow<String?> = _lastUserID.asStateFlow()

    suspend fun getUserByEmail(userEmail: String) {
        service
            .getUserByEmail(userEmail)
            .toDomain()
            .collect { _user.value = it }
    }

    suspend fun getLastUserID() {
        service.getLastUserID().collect { _lastUserID.value = it }
    }

    suspend fun saveUser(data: Users): Boolean {
        _user.value = data
        return service.saveUser(data.toRemoteDomain())
    }

    fun clearUser() {
        _user.value = null
    }
}
