package com.example.atypicaltracker.domain.di

import com.example.atypicaltracker.data.service.HTMLPreviewService
import com.example.atypicaltracker.data.service.PdfApiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

// NetworkModule.kt
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://pdf-generator-api-1.onrender.com"
//    private const val BASE_URL = "http://10.0.2.2:8000"
//    private const val BASE_URL = "http://192.168.1.3:8000" //cuando es físico hay que poner ip del router

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return Firebase.firestore
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return Firebase.auth
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(300, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)  // ⏳ Espera para recibir la respuesta
            .writeTimeout(120, TimeUnit.SECONDS) // ⏳ Espera para enviar el cuerpo (JSON largo)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun providePdfApiService(retrofit: Retrofit): PdfApiService {
        return retrofit.create(PdfApiService::class.java)
    }

    @Provides
    @Singleton
    fun providesHTMLPreviewService(retrofit: Retrofit): HTMLPreviewService {
        return retrofit.create(HTMLPreviewService::class.java)
    }
}
