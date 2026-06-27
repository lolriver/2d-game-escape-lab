package com.escapelab.gravityshift.save

/**
 * Serializable or structured data container for a player's save game state.
 */
data class SaveData(
    val highScore: Int = 0,
    val totalCoins: Int = 0,
    val unlockedSkins: Set<String> = setOf("skin_default"),
    val activeSkinId: String = "skin_default",
    val upgrades: Map<String, Int> = mapOf(
        "gravity_cooldown" to 1,
        "shield_duration" to 1,
        "magnet_range" to 1
    ),
    val completedLevels: Set<Int> = emptySet(),
    val missionsCompleted: Set<String> = emptySet()
)
