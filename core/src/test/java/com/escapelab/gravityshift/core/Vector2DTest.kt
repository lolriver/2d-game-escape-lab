package com.escapelab.gravityshift.core

import org.junit.Assert.assertEquals
import org.junit.Test

class Vector2DTest {

    @Test
    fun testVectorInitialization() {
        val vec = Vector2D(5f, 10f)
        assertEquals(5f, vec.x)
        assertEquals(10f, vec.y)
    }

    @Test
    fun testVectorAddition() {
        val vec = Vector2D(2f, 3f)
        vec.add(3f, 4f)
        assertEquals(5f, vec.x)
        assertEquals(7f, vec.y)

        val other = Vector2D(10f, 10f)
        vec.add(other)
        assertEquals(15f, vec.x)
        assertEquals(17f, vec.y)
    }

    @Test
    fun testVectorSubtraction() {
        val vec = Vector2D(10f, 15f)
        val other = Vector2D(3f, 5f)
        vec.subtract(other)
        assertEquals(7f, vec.x)
        assertEquals(10f, vec.y)
    }

    @Test
    fun testVectorScale() {
        val vec = Vector2D(4f, 5f)
        vec.scale(3f)
        assertEquals(12f, vec.x)
        assertEquals(15f, vec.y)
    }

    @Test
    fun testVectorLengthAndNormalize() {
        val vec = Vector2D(3f, 4f)
        assertEquals(5f, vec.length())

        vec.normalize()
        assertEquals(0.6f, vec.x, 0.001f)
        assertEquals(0.8f, vec.y, 0.001f)
        assertEquals(1.0f, vec.length(), 0.001f)
    }
}
