package com.example.atypicaltracker.data.service

import android.util.Log
import com.example.atypicaltracker.domain.model.remote.RemoteResultClientModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ClientService @Inject constructor(private val db: FirebaseFirestore) {
    companion object {
        const val COLLECTION_CLIENTS = "clients"
        const val COLLECTION_USERS = "Usuarios"
        const val FIELD_ID = "CLIENTE_ID"

        val OBJECT_CLIENT = RemoteResultClientModel::class.java
    }

    private fun clientsCollection(userId: String) =
        db.collection(COLLECTION_USERS).document(userId).collection(COLLECTION_CLIENTS)

    suspend fun getLastClientID(userId: String): String {
        val snapshot = clientsCollection(userId)
            .orderBy(FIELD_ID)
            .limitToLast(1)
            .get()
            .await()
        val lastUserId = snapshot.documents.firstNotNullOfOrNull { it.getString(FIELD_ID) }
        Log.i("ClientService", "Last Client Id: $lastUserId")
        return lastUserId ?: ""
    }



    // ✅ Crear cliente
    suspend fun addClient(userId: String, client: RemoteResultClientModel): Boolean {
        return try {
            val docRef = clientsCollection(userId).document(client.id)
            docRef.set(client).await()
            Log.i("ClientService", "Client added successfully")
            true
        } catch (e: Exception) {
            Log.e("ClientService", "Error adding client", e)
            false
        }
    }

    // ✅ Obtener lista de clientes
    suspend fun getClients(userId: String): List<RemoteResultClientModel> {
        return try {
            val documents = clientsCollection(userId)
                .get()
                .await()
                .mapNotNull { it.toObject(OBJECT_CLIENT) }
            Log.i("ClientService", "Clients fetched successfully: $documents")
            documents
        } catch (e: Exception) {
            Log.e("ClientService", "Error getting clients", e)
            emptyList()
        }
    }

    // ✅ Editar cliente
    suspend fun updateClient(userId: String, client: RemoteResultClientModel): Boolean {
        return try {
            val docRef = clientsCollection(userId).document(client.id)
            docRef.update("RAZON SOCIAL", client.name).await()
            Log.i("ClientService", "Client updated successfully")
            true
        } catch (e: Exception) {
            Log.e("ClientService", "Error updating client", e)
            false
        }
    }

    suspend fun deleteClient(userId: String, clientId: String): Boolean {
        return try {
            val docRef = clientsCollection(userId).document(clientId)
            docRef.delete().await()
            Log.i("ClientService", "Client deleted successfully")
            true
        } catch (e: Exception) {
            Log.e("ClientService", "Error deleting client", e)
            false
        }
    }
}