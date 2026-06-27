package com.escapelab.gravityshift.effects

/**
 * Data container representing a 2D particle.
 */
data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var color: Int,
    var size: Float,
    var alpha: Float = 1.0f,
    var life: Float = 1.0f, // 1.0 down to 0.0
    val decay: Float = 0.05f
) {
    /**
     * Updates physics position and fades the particle. Returns false when dead.
     */
    fun update(): Boolean {
        x += vx
        y += vy
        life -= decay
        alpha = life.coerceIn(0f, 1f)
        return life > 0f
    }
}
