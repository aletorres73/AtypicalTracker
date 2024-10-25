package com.example.atypicaltracker.domain.service

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseService @Inject constructor() {
    fun getFirebaseService(): FirebaseFirestore {
        return Firebase.firestore
    }

    fun getAuthenticationService(): FirebaseAuth {
        return Firebase.auth
    }

}