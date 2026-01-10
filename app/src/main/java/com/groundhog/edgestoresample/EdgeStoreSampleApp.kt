package com.groundhog.edgestoresample

import android.app.Application
import edgestore.Edge


class EdgeStoreSampleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize EdgeStore - no ObjectBox setup needed in the client app
        Edge.init(applicationContext)

        // Start ObjectBox Admin browser for debugging (debug builds only)
        // Access at http://localhost:8090 after running: adb forward tcp:8090 tcp:8090

    }
}
