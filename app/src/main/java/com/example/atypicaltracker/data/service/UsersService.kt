package com.example.atypicaltracker.data.service

import android.util.Log
import com.example.atypicaltracker.domain.model.remote.RemoteResultUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsersService @Inject constructor(private val db: FirebaseFirestore) {
    companion object {
        const val COLLECTION_USERS = "Usuarios"
        const val FIELD_USER_EMAIL = "EMAIL"
        val OBJECT_USER = RemoteResultUser::class.java
    }

    fun getUserByEmail(userEmail: String): Flow<RemoteResultUser> = flow {
        val snapshot = db
            .collection(COLLECTION_USERS)
            .whereEqualTo(FIELD_USER_EMAIL, userEmail)
            .get()
            .await()

        if (snapshot != null && snapshot.isEmpty) {
            Log.w("UsersService", "Snapshot vacío: no se encontró usuario con email $userEmail")
            emit(RemoteResultUser())
        }

        val user = snapshot.documents.firstNotNullOfOrNull { it.toObject(OBJECT_USER) }

        if (user != null) {
            Log.i("UsersService", "Usuario encontrado: $user")
            emit(user)
        }
    }

    fun getLastUserID(): Flow<String> = flow {
        val snapshot = db
            .collection(COLLECTION_USERS)
            .orderBy("ID")
            .limitToLast(1)
            .get()
            .await()
        val lastUserId = snapshot.documents.firstNotNullOfOrNull { it.getString("ID") }
        Log.i("UsersService", "Last UserId: $lastUserId")
        emit(lastUserId ?: "")
    }

    suspend fun saveUser(user: RemoteResultUser): Boolean {
        try {
            db.collection(COLLECTION_USERS)
                .document(user.userId)
                .set(user)
                .await()
            return true
        } catch (e: Exception) {
            Log.e("UsersService", "Error saving user: $user", e)
            return false
        }
    }
}
