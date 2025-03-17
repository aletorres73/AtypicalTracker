package com.example.atypicaltracker

import android.app.Application
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.util.DebugLogger
import com.example.atypicaltracker.domain.service.FirestoreWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class AtypicalTrackerApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .crossfade(true)
            .logger(DebugLogger())
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        scheduleFirestoreWorker()
    }

    private fun scheduleFirestoreWorker() {
        val workRequest = PeriodicWorkRequestBuilder<FirestoreWorker>(
            15, TimeUnit.MINUTES,
            5, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "FirestoreWorker", // Nombre único del trabajo
            ExistingPeriodicWorkPolicy.UPDATE, // Reemplazar si ya existe
            workRequest
        )

        Log.i("AtypicalTrackerApplication", "FirestoreWorker programado")
    }
}