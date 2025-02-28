package com.example.atypicaltracker

import android.app.Application
import android.content.Intent
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.util.DebugLogger
import com.example.atypicaltracker.domain.service.ListenerService
import dagger.hilt.android.HiltAndroidApp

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
        val intent = Intent(applicationContext, ListenerService::class.java)
        startService(intent)
    }
}