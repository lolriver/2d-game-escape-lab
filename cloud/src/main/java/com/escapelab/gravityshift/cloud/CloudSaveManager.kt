package com.escapelab.gravityshift.cloud

import com.escapelab.gravityshift.save.SaveData

/**
 * Interface detailing cloud synchronization operations (Google Play Games Services).
 */
interface CloudSaveManager {
    /**
     * Attempts to authenticate the user using Google Play Games Services (v2).
     */
    fun signInSilently(onResult: (success: Boolean) -> Unit)

    /**
     * Uploads the local [SaveData] to Google Drive AppData folder/Play Cloud.
     */
    fun saveToCloud(data: SaveData, onResult: (success: Boolean) -> Unit)

    /**
     * Downloads the cloud [SaveData], merging it if needed.
     */
    fun loadFromCloud(onResult: (data: SaveData?) -> Unit)
}
