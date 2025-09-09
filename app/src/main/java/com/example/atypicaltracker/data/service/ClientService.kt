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
        val OBJECT_CLIENT = RemoteResultClientModel::class.java
    }

    private fun clientsCollection(userId: String) =
        db.collection(COLLECTION_CLIENTS).document(userId).collection(COLLECTION_CLIENTS)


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
            docRef.update("name", client.name).await()
            Log.i("ClientService", "Client updated successfully")
            true
        } catch (e: Exception) {
            Log.e("ClientService", "Error updating client", e)
            false
        }
    }
}