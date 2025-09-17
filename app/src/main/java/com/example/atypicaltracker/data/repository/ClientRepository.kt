package com.example.atypicaltracker.data.repository

import com.example.atypicaltracker.data.service.ClientService
import com.example.atypicaltracker.domain.model.local.ClientModel
import com.example.atypicaltracker.domain.model.mappers.clientmappers.toLocalDomain
import com.example.atypicaltracker.domain.model.mappers.clientmappers.toRemoteDomain
import javax.inject.Inject

class ClientRepository @Inject constructor(private val clientService: ClientService) {

    suspend fun addClient(userId: String, client: ClientModel) =
        clientService.addClient(userId, client.toRemoteDomain())

    suspend fun getClients(userId: String): List<ClientModel> {
        return clientService.getClients(userId).map { it.toLocalDomain() }
    }

    suspend fun updateClient(userId: String, client: ClientModel) =
        clientService.updateClient(userId, client.toRemoteDomain())

    suspend fun getLastClientID(userId: String) = clientService.getLastClientID(userId)

    suspend fun deleteClient(userId: String, clientId: String) =
        clientService.deleteClient(userId, clientId)

}