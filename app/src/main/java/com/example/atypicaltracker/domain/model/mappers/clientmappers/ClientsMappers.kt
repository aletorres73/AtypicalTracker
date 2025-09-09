package com.example.atypicaltracker.domain.model.mappers.clientmappers

import com.example.atypicaltracker.domain.model.local.ClientModel
import com.example.atypicaltracker.domain.model.remote.RemoteResultClientModel

fun RemoteResultClientModel.toLocalDomain() = ClientModel(
    id = id,
    name = name
)

fun ClientModel.toRemoteDomain() = RemoteResultClientModel(
    id = id,
    name = name
)

fun String.nextClientId(): String {
    val currentId = this.split("C").last().toIntOrNull() ?: 0
    return "C${(currentId + 1)}"
}
