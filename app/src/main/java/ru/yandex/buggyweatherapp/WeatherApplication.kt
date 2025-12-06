package ru.yandex.buggyweatherapp

import android.app.Application
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WeatherApplication : Application(), ImageLoaderFactory {
    override fun newImageLoader() = coil.ImageLoader.Builder(applicationContext)
        .memoryCache {
            MemoryCache.Builder(applicationContext)
                .maxSizePercent(percent = MEMORY_CACHE_SIZE_MAX_PERCENTAGE)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(directory = applicationContext.cacheDir.resolve(CACHE_DIR))
                .maxSizePercent(percent = DISK_CACHE_SIZE_MAX_PERCENTAGE)
                .build()
        }
        .build()

    companion object {
        private const val MEMORY_CACHE_SIZE_MAX_PERCENTAGE = 0.2
        private const val CACHE_DIR = "img-cache"
        private const val DISK_CACHE_SIZE_MAX_PERCENTAGE = 0.02
    }
}