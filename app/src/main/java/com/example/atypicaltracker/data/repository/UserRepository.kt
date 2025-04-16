package com.example.atypicaltracker.data.repository

import com.example.atypicaltracker.data.service.UsersService
import com.example.atypicaltracker.domain.entities.toDomain
import com.example.atypicaltracker.domain.model.local.Users
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(private val service: UsersService) {
    //probar cargar el usuario en el repositorio

    fun getUserById(userEmail: String): Flow<Users> = service.getUserById(userEmail).toDomain()
}