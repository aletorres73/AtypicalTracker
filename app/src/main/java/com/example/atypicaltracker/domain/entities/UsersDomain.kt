package com.example.atypicaltracker.domain.entities

import com.example.atypicaltracker.domain.model.local.Users
import com.example.atypicaltracker.domain.model.remote.RemoteResultUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun Flow<RemoteResultUser>.toDomain(): Flow<Users> = this.map { remoteUser ->
    Users(
        userId = remoteUser.userId,
        name = remoteUser.name,
        lastName = remoteUser.lastName,
        email = remoteUser.email,
        rol = remoteUser.rol
    )
}


fun Users.toRemoteDomain() = RemoteResultUser(
    userId = userId,
    name = name,
    lastName = lastName,
    email = email,
    rol = rol
)