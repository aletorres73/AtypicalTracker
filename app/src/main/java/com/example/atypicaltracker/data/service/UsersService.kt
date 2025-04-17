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
class UsersService @Inject constructor(firebaseService: FirebaseService) {
    companion object {
        const val COLLECTION_USERS = "Usuarios"
        const val FIELD_USER_EMAIL = "EMAIL"
        val OBJECT_USER = RemoteResultUser::class.java
    }

    private val db: FirebaseFirestore = firebaseService.getFirebaseService()

    fun getUserByEmail(userEmail: String): Flow<RemoteResultUser> = flow {
        val snapshot = db
            .collection(COLLECTION_USERS)
            .whereEqualTo(FIELD_USER_EMAIL, userEmail)
            .get()
            .await()

        if (snapshot != null && snapshot.isEmpty)
            Log.w("UsersService", "Snapshot vacío: no se encontró usuario con email $userEmail")

        val user = snapshot.documents.firstNotNullOfOrNull { it.toObject(OBJECT_USER) }

        if (user != null) {
            Log.i("UsersService", "Usuario encontrado: $user")
            emit(user)
        } else {
            throw Exception("Usuario no encontrado")
        }
    }
}
