package com.escapelab.gravityshift.characters

/**
 * Data container representing a player attribute upgrade (e.g. speed, shielding).
 */
data class Upgrade(
    val id: String,
    val name: String,
    val description: String,
    val baseCost: Int,
    val maxLevel: Int = 5,
    var currentLevel: Int = 1
) {
    /**
     * Calculates the price for upgrading to the next tier.
     */
    fun getUpgradeCost(): Int {
        if (currentLevel >= maxLevel) return -1
        return baseCost * currentLevel
    }
}
