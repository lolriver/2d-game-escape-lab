package com.escapelab.gravityshift.missions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MissionTest {

    @Test
    fun testMissionInitialization() {
        val mission = Mission("m1", "Collect 10 coins", 10, coinReward = 100)
        assertEquals("m1", mission.id)
        assertEquals("Collect 10 coins", mission.description)
        assertEquals(10, mission.targetValue)
        assertEquals(0, mission.currentValue)
        assertEquals(100, mission.coinReward)
        assertFalse(mission.isCompleted)
    }

    @Test
    fun testMissionProgressIncremental() {
        val mission = Mission("m1", "Collect 10 coins", 10, coinReward = 100)
        val completedFirstTick = mission.progress(4)
        
        assertFalse("Mission should not complete on partial progress", completedFirstTick)
        assertEquals(4, mission.currentValue)
        assertFalse(mission.isCompleted)

        val completedSecondTick = mission.progress(6)
        assertTrue("Mission should trigger completion when target reached", completedSecondTick)
        assertEquals(10, mission.currentValue)
        assertTrue(mission.isCompleted)
    }

    @Test
    fun testMissionExcessProgressClamping() {
        val mission = Mission("m1", "Collect 10 coins", 10, coinReward = 100)
        val completed = mission.progress(15) // Overflow target
        
        assertTrue("Mission should complete", completed)
        assertEquals(10, mission.currentValue) // Clamped to targetValue
        assertTrue(mission.isCompleted)
        
        // Progress again when already completed
        val completedAgain = mission.progress(5)
        assertFalse("Should return false since mission is already completed", completedAgain)
        assertEquals(10, mission.currentValue)
    }
}
