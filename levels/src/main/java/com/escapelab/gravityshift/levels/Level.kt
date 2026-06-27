package com.escapelab.gravityshift.levels

/**
 * Data container representing a complete level layout and parameters.
 */
data class Level(
    val index: Int,
    val name: String,
    val targetDistance: Float, // Distance required to finish the level (escaped sector)
    val baseScrollSpeed: Float, // Speed at which obstacles move leftwards
    val obstacleDensity: Float, // Multiplier for random generator spacing
    val obstacles: List<Obstacle> = emptyList()
)
