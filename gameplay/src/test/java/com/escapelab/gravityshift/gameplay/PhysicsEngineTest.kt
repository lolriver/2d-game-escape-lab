package com.escapelab.gravityshift.gameplay

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicsEngineTest {

    @Test
    fun testCollidingBoxes() {
        // Overlapping boxes
        val colliding = PhysicsEngine.checkCollision(
            playerX = 100f, playerY = 100f, playerW = 50f, playerH = 50f,
            obsX = 120f, obsY = 120f, obsW = 50f, obsH = 50f
        )
        assertTrue("Expected AABB overlap detection to return true", colliding)
    }

    @Test
    fun testNonCollidingBoxes() {
        // Completely separate boxes
        val colliding = PhysicsEngine.checkCollision(
            playerX = 100f, playerY = 100f, playerW = 50f, playerH = 50f,
            obsX = 200f, obsY = 200f, obsW = 50f, obsH = 50f
        )
        assertFalse("Expected AABB non-overlap detection to return false", colliding)
    }

    @Test
    fun testEdgeCollisions() {
        // Bounding boxes just touching on the edge (should not overlap in strictly < / > checks)
        val colliding = PhysicsEngine.checkCollision(
            playerX = 100f, playerY = 100f, playerW = 50f, playerH = 50f,
            obsX = 150f, obsY = 100f, obsW = 50f, obsH = 50f
        )
        assertFalse("Expected edge-touching bounding boxes to return false", colliding)
    }
}
