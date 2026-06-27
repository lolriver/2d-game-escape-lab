package com.escapelab.gravityshift.core

import kotlin.math.sqrt

/**
 * A lightweight 2D vector class for physics calculations, entity positions, and movement vectors.
 */
data class Vector2D(var x: Float = 0f, var y: Float = 0f) {

    fun set(x: Float, y: Float): Vector2D {
        this.x = x
        this.y = y
        return this
    }

    fun set(other: Vector2D): Vector2D {
        this.x = other.x
        this.y = other.y
        return this
    }

    fun add(dx: Float, dy: Float): Vector2D {
        this.x += dx
        this.y += dy
        return this
    }

    fun add(other: Vector2D): Vector2D {
        this.x += other.x
        this.y += other.y
        return this
    }

    fun subtract(other: Vector2D): Vector2D {
        this.x -= other.x
        this.y -= other.y
        return this
    }

    fun scale(multiplier: Float): Vector2D {
        this.x *= multiplier
        this.y *= multiplier
        return this
    }

    fun length(): Float {
        return sqrt((x * x + y * y).toDouble()).toFloat()
    }

    fun normalize(): Vector2D {
        val len = length()
        if (len > 0) {
            x /= len
            y /= len
        }
        return this
    }

    fun clone(): Vector2D = Vector2D(x, y)
}
