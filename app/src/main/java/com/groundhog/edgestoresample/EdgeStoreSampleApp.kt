package com.groundhog.edgestoresample

import android.app.Application
import com.groundhog.edgestore.EdgeStoreInitializer

class EdgeStoreSampleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        EdgeStoreInitializer.initialize(applicationContext)
    }
}
