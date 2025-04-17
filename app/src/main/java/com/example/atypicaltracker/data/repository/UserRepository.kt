package com.example.atypicaltracker.data.repository

import com.example.atypicaltracker.data.service.UsersService
import com.example.atypicaltracker.domain.entities.toDomain
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(private val service: UsersService) {

    fun getUserByEmail(userEmail: String) = service.getUserByEmail(userEmail).toDomain()

}