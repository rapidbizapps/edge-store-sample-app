package com.groundhog.edgestore

import android.content.Context

/**
 * Initializes EdgeStore with an application context and hands out named stores.
 */
object EdgeStoreInitializer {
    private var applicationContext: Context? = null
    private val stores = mutableMapOf<String, EdgeStore>()

    @Synchronized
    fun initialize(context: Context) {
        applicationContext = context.applicationContext
    }

    @Synchronized
    fun store(storeName: String): EdgeStore {
        val ctx = applicationContext
            ?: throw IllegalStateException("EdgeStoreInitializer.initialize must be called from Application")
        return stores.getOrPut(storeName) {
            EdgeStore(ctx, storeName)
        }
    }

    @Synchronized
    internal fun resetForTests() {
        stores.clear()
        applicationContext = null
    }
}
