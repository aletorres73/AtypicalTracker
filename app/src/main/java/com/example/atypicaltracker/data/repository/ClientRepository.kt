package com.example.atypicaltracker.data.repository

import com.example.atypicaltracker.data.service.ClientService
import com.example.atypicaltracker.domain.model.local.ClientModel
import com.example.atypicaltracker.domain.model.mappers.clientmappers.toLocalDomain
import com.example.atypicaltracker.domain.model.remote.RemoteResultClientModel
import javax.inject.Inject

class ClientRepository @Inject constructor(private val clientService: ClientService) {

    suspend fun addClient(userId: String, client: RemoteResultClientModel) =
        clientService.addClient(userId, client)

    suspend fun getClients(userId: String): List<ClientModel> {
        return clientService.getClients(userId).map { it.toLocalDomain() }
    }

    suspend fun updateClient(userId: String, client: RemoteResultClientModel) =
        clientService.updateClient(userId, client)

    suspend fun getLastClientID(userId: String) = clientService.getLastClientID(userId)
}