package com.escapelab.gravityshift.levels

import com.escapelab.gravityshift.core.Vector2D

/**
 * Types of obstacles/items populated in the levels.
 */
enum class ObstacleType {
    LASER_BEAM,    // Deadly, dynamic laser spanning segments.
    STEEL_SPIKE,   // Deadly, fixed ground/ceiling obstacle.
    CRATE,         // Non-deadly blocker; player collides but doesn't die.
    ENERGY_CORE,   // Collectible coin.
    SHIELD_UP      // Power-up granting temporary protection.
}

/**
 * Data container representing obstacle configuration coordinates in a level.
 */
data class Obstacle(
    val type: ObstacleType,
    val position: Vector2D, // Relative coordinates inside level segment (x = offset from start, y = height 0.0 to 1.0)
    val width: Float,
    val height: Float
)
