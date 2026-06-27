package com.escapelab.gravityshift.gameplay

import com.escapelab.gravityshift.core.Vector2D

/**
 * Represents the player's avatar in the game.
 * Manages vertical position, velocity, gravity constraints, and shield power-ups.
 */
class Player {
    val position = Vector2D(150f, 0f) // X is fixed in runner style, Y is simulated
    val velocity = Vector2D(0f, 0f)
    
    val width = 80f
    val height = 80f
    
    var isJumpingOrShifting = false
    var isUpsideDown = false
    
    // Shield power-up state
    var shieldActive = false
    var shieldTimerTicks = 0
    
    // Magnet power-up state
    var magnetActive = false
    var magnetTimerTicks = 0

    /**
     * Resets player state at level start.
     */
    fun reset(screenHeight: Float) {
        position.set(150f, screenHeight / 2f)
        velocity.set(0f, 0f)
        isUpsideDown = false
        shieldActive = false
        shieldTimerTicks = 0
        magnetActive = false
        magnetTimerTicks = 0
    }

    /**
     * Shifts player gravity direction.
     */
    fun shiftGravity() {
        isUpsideDown = !isUpsideDown
    }

    /**
     * Updates active timers.
     */
    fun updateTimers() {
        if (shieldActive) {
            shieldTimerTicks--
            if (shieldTimerTicks <= 0) shieldActive = false
        }
        if (magnetActive) {
            magnetTimerTicks--
            if (magnetTimerTicks <= 0) magnetActive = false
        }
    }
}
