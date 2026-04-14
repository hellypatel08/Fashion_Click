package com.example.fashionclick

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import okhttp3.OkHttpClient

class FashionClickApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Configure Coil globally with a proper HTTP client and caching
        // This ensures all AsyncImage calls in the app work correctly with Pexels
        val imageLoader = ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(100L * 1024 * 1024) // 100 MB disk cache
                    .build()
            }
            .okHttpClient {
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        // Add User-Agent so Pexels/CDN servers don't block the request
                        val request = chain.request().newBuilder()
                            .header("User-Agent", "FashionClick-Android/1.0")
                            .build()
                        chain.proceed(request)
                    }
                    .build()
            }
            .crossfade(true)      // Smooth fade-in animation when images load
            .crossfade(300)       // 300ms crossfade duration
            .build()

        Coil.setImageLoader(imageLoader)
    }
}
