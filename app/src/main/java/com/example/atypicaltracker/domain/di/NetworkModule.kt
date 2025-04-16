package com.example.atypicaltracker.domain.di

import com.example.atypicaltracker.data.service.PdfApiService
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

    //    private const val BASE_URL = "http://192.168.0.12:8000/"
    private const val BASE_URL = "https://pdf-generator-api-quk3.onrender.com/"


    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)  // ⏳ Espera para recibir la respuesta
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
}
