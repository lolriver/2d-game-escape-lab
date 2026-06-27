package com.escapelab.gravityshift.gameplay

import com.escapelab.gravityshift.levels.Obstacle

/**
 * Handles physics calculations, gravitational forces, AABB collision detection,
 * and boundary restrictions.
 */
object PhysicsEngine {

    private const val GRAVITY_ACCEL = 1.2f
    private const val TERMINAL_VELOCITY = 24f

    /**
     * Simulates gravity forces and updates player's vertical state.
     */
    fun updatePlayerPhysics(player: Player, screenHeight: Float, floorY: Float, ceilingY: Float) {
        val direction = if (player.isUpsideDown) -1f else 1f
        
        // Apply gravity acceleration
        player.velocity.y += direction * GRAVITY_ACCEL
        
        // Clamp velocity to terminal speed limits
        if (player.velocity.y > TERMINAL_VELOCITY) player.velocity.y = TERMINAL_VELOCITY
        if (player.velocity.y < -TERMINAL_VELOCITY) player.velocity.y = -TERMINAL_VELOCITY

        // Apply velocity to position
        player.position.y += player.velocity.y

        // Floor constraint (Normal Gravity)
        val maxPlayerY = floorY - player.height
        if (player.position.y > maxPlayerY) {
            player.position.y = maxPlayerY
            player.velocity.y = 0f
        }

        // Ceiling constraint (Inverted Gravity)
        val minPlayerY = ceilingY
        if (player.position.y < minPlayerY) {
            player.position.y = minPlayerY
            player.velocity.y = 0f
        }
    }

    /**
     * Simple AABB (Axis-Aligned Bounding Box) collision check.
     */
    fun checkCollision(
        playerX: Float, playerY: Float, playerW: Float, playerH: Float,
        obsX: Float, obsY: Float, obsW: Float, obsH: Float
    ): Boolean {
        return playerX < obsX + obsW &&
               playerX + playerW > obsX &&
               playerY < obsY + obsH &&
               playerY + playerH > obsY
    }

    /**
     * Checks if player overlaps with an obstacle coordinates bounding box.
     */
    fun isColliding(player: Player, obstacleX: Float, obstacle: Obstacle): Boolean {
        // Obstacle Y coordinate is normalized from 0.0 to 1.0 (relative to gameplay area height)
        // Let's assume we map it inside renderer
        return checkCollision(
            player.position.x, player.position.y, player.width, player.height,
            obstacleX, obstacle.position.y, obstacle.width, obstacle.height
        )
    }
}
