package com.escapelab.gravityshift.missions

/**
 * Data container representing a player mission/quest.
 */
data class Mission(
    val id: String,
    val description: String,
    val targetValue: Int,
    var currentValue: Int = 0,
    val coinReward: Int = 0,
    var isCompleted: Boolean = false
) {
    /**
     * Increments the mission's progress. Returns true if it was completed in this call.
     */
    fun progress(amount: Int): Boolean {
        if (isCompleted) return false
        currentValue = (currentValue + amount).coerceAtMost(targetValue)
        if (currentValue >= targetValue) {
            isCompleted = true
            return true
        }
        return false
    }
}
