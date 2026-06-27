package com.escapelab.gravityshift.effects

import android.graphics.Canvas
import android.graphics.Paint
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Handles visual feedback effects, managing active particle systems
 * and rendering them directly onto the gameplay Canvas.
 */
object ParticleSystem {

    private val particles = CopyOnWriteArrayList<Particle>()
    private val paint = Paint()

    /**
     * Spawns an explosion burst (e.g. on obstacle crash/death).
     */
    fun spawnExplosion(x: Float, y: Float, color: Int, count: Int = 20) {
        for (i in 0 until count) {
            val angle = Math.random() * 2 * Math.PI
            val speed = 2f + Math.random().toFloat() * 8f
            val vx = (Math.cos(angle) * speed).toFloat()
            val vy = (Math.sin(angle) * speed).toFloat()
            val size = 5f + Math.random().toFloat() * 15f
            val decay = 0.02f + Math.random().toFloat() * 0.04f
            
            particles.add(Particle(x, y, vx, vy, color, size, decay = decay))
        }
    }

    /**
     * Spawns trail particles following the player avatar when shifting gravity.
     */
    fun spawnShiftTrail(x: Float, y: Float, color: Int, count: Int = 5) {
        for (i in 0 until count) {
            val vx = -2f - Math.random().toFloat() * 2f
            val vy = -1f + Math.random().toFloat() * 2f
            val size = 4f + Math.random().toFloat() * 8f
            particles.add(Particle(x, y, vx, vy, color, size, decay = 0.08f))
        }
    }

    /**
     * Spawns floating sparkles when collecting energy cores.
     */
    fun spawnCollectSparkle(x: Float, y: Float, color: Int, count: Int = 6) {
        for (i in 0 until count) {
            val angle = Math.random() * 2 * Math.PI
            val speed = 1f + Math.random().toFloat() * 3f
            val vx = (Math.cos(angle) * speed).toFloat()
            val vy = (Math.sin(angle) * speed).toFloat()
            particles.add(Particle(x, y, vx, vy, color, 8f, decay = 0.05f))
        }
    }

    /**
     * Updates and draws particles onto the canvas.
     */
    fun updateAndRender(canvas: Canvas) {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            val alive = p.update()
            if (!alive) {
                particles.remove(p)
                continue
            }
            
            paint.color = p.color
            paint.alpha = (p.alpha * 255).toInt()
            canvas.drawCircle(p.x, p.y, p.size, paint)
        }
    }

    /**
     * Clears all particles.
     */
    fun clear() {
        particles.clear()
    }
}
