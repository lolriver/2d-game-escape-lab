package com.escapelab.gravityshift.save

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

/**
 * Production-ready save manager encrypting settings and save game files
 * using AES256-GCM hardware-backed keystore integration.
 */
class EncryptedSaveManager(context: Context) : SaveManager {

    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private val sharedPrefs = EncryptedSharedPreferences.create(
        "gravity_shift_secured_save",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override fun save(data: SaveData) {
        sharedPrefs.edit().apply {
            putInt(KEY_HIGH_SCORE, data.highScore)
            putInt(KEY_TOTAL_COINS, data.totalCoins)
            putStringSet(KEY_UNLOCKED_SKINS, data.unlockedSkins)
            putString(KEY_ACTIVE_SKIN, data.activeSkinId)
            
            // Serialize Map to Individual Keys
            data.upgrades.forEach { (upgradeName, level) ->
                putInt(KEY_UPGRADE_PREFIX + upgradeName, level)
            }
            
            // Map levels and missions set to string set for SharedPrefs compatibility
            putStringSet(KEY_COMPLETED_LEVELS, data.completedLevels.map { it.toString() }.toSet())
            putStringSet(KEY_COMPLETED_MISSIONS, data.missionsCompleted)
            apply()
        }
    }

    override fun load(): SaveData {
        val highScore = sharedPrefs.getInt(KEY_HIGH_SCORE, 0)
        val totalCoins = sharedPrefs.getInt(KEY_TOTAL_COINS, 0)
        val unlockedSkins = sharedPrefs.getStringSet(KEY_UNLOCKED_SKINS, setOf("skin_default")) ?: setOf("skin_default")
        val activeSkinId = sharedPrefs.getString(KEY_ACTIVE_SKIN, "skin_default") ?: "skin_default"

        // Load upgrades map
        val upgrades = mutableMapOf<String, Int>()
        listOf("gravity_cooldown", "shield_duration", "magnet_range").forEach { upgradeName ->
            val level = sharedPrefs.getInt(KEY_UPGRADE_PREFIX + upgradeName, 1)
            upgrades[upgradeName] = level
        }

        val completedLevelsSetStr = sharedPrefs.getStringSet(KEY_COMPLETED_LEVELS, emptySet()) ?: emptySet()
        val completedLevels = completedLevelsSetStr.mapNotNull { it.toIntOrNull() }.toSet()
        
        val missionsCompleted = sharedPrefs.getStringSet(KEY_COMPLETED_MISSIONS, emptySet()) ?: emptySet()

        return SaveData(
            highScore = highScore,
            totalCoins = totalCoins,
            unlockedSkins = unlockedSkins,
            activeSkinId = activeSkinId,
            upgrades = upgrades,
            completedLevels = completedLevels,
            missionsCompleted = missionsCompleted
        )
    }

    override fun clear() {
        sharedPrefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_TOTAL_COINS = "total_coins"
        private const val KEY_UNLOCKED_SKINS = "unlocked_skins"
        private const val KEY_ACTIVE_SKIN = "active_skin"
        private const val KEY_UPGRADE_PREFIX = "upgrade_lvl_"
        private const val KEY_COMPLETED_LEVELS = "completed_levels"
        private const val KEY_COMPLETED_MISSIONS = "completed_missions"
    }
}
