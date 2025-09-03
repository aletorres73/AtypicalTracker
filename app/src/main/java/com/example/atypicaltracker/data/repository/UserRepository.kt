package com.example.atypicaltracker.data.repository

import com.example.atypicaltracker.data.service.UsersService
import com.example.atypicaltracker.domain.entities.toDomain
import com.example.atypicaltracker.domain.entities.toRemoteDomain
import com.example.atypicaltracker.domain.model.local.Users
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(private val service: UsersService) {

    var user: Flow<Users> = flowOf(Users())

    private var lastUserID: Flow<String> = flowOf(String())

    fun getUserByEmail(userEmail: String): Flow<Users> {
        user = service.getUserByEmail(userEmail).toDomain()
        return user
    }

    fun getLastUserID(): Flow<String> {
        lastUserID = service.getLastUserID()
        return lastUserID
    }

    suspend fun saveUser(data: Users): Boolean {
        user = flowOf(data)
        return service.saveUser(data.toRemoteDomain())
    }
}