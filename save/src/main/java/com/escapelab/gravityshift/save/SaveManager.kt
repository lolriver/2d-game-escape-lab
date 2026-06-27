package com.escapelab.gravityshift.save

/**
 * Interface defining save-game operations.
 */
interface SaveManager {
    /**
     * Persists [SaveData] to secure local storage.
     */
    fun save(data: SaveData)

    /**
     * Loads [SaveData] from secure local storage. Returns default data if none exists.
     */
    fun load(): SaveData

    /**
     * Wipes local save data (useful for testing or profile resets).
     */
    fun clear()
}
