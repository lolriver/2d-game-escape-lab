package com.escapelab.gravityshift

import android.app.Application
import android.util.Log
import com.escapelab.gravityshift.save.EncryptedSaveManager
import com.escapelab.gravityshift.save.SaveManager

/**
 * Custom Application class for initializing systems and analytics.
 */
class EscapeLabApplication : Application() {

    private val tag = "EscapeLabApplication"
    
    // Global SaveManager reference
    lateinit var saveManager: SaveManager
        private set

    override fun onCreate() {
        super.onCreate()
        Log.i(tag, "Application initialized. Prewarming secure database caches...")
        
        // Setup secure preferences save-file
        saveManager = EncryptedSaveManager(this)
    }
}
