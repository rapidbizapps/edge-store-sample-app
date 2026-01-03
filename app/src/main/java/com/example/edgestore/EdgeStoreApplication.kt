package com.example.edgestore

import android.app.Application
import edgestore.EdgeStoreInitializer

/**
 * Application class that initializes EdgeStore once for the entire app.
 * Provides centralized access to the EdgeStore instance.
 */
class EdgeStoreApplication : Application() {

    lateinit var edgeStoreInitializer: EdgeStoreInitializer
        private set

    override fun onCreate() {
        super.onCreate()

        // Initialize EdgeStore once for entire app
        edgeStoreInitializer = EdgeStoreInitializer(applicationContext)

        // Optional: Initialize any stores that should be pre-loaded
        // This ensures ObjectBox schema is created on first app launch
        edgeStoreInitializer.getOrCreate("tasks")
    }
}
