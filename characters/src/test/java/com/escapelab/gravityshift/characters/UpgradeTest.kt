package com.escapelab.gravityshift.characters

import org.junit.Assert.assertEquals
import org.junit.Test

class UpgradeTest {

    @Test
    fun testUpgradeInitialization() {
        val upgrade = Upgrade("magnet", "Magnet Range", "Pulls in cores", baseCost = 200)
        assertEquals("magnet", upgrade.id)
        assertEquals("Magnet Range", upgrade.name)
        assertEquals(1, upgrade.currentLevel)
        assertEquals(5, upgrade.maxLevel)
        assertEquals(200, upgrade.getUpgradeCost())
    }

    @Test
    fun testCostScalingByLevel() {
        val upgrade = Upgrade("magnet", "Magnet Range", "Pulls in cores", baseCost = 250, maxLevel = 5, currentLevel = 1)
        
        // Level 1 -> Cost is 250 * 1 = 250
        assertEquals(250, upgrade.getUpgradeCost())
        
        // Level 3 -> Cost is 250 * 3 = 750
        upgrade.currentLevel = 3
        assertEquals(750, upgrade.getUpgradeCost())

        // Level 5 (Max reached) -> Cost is -1 (invalid)
        upgrade.currentLevel = 5
        assertEquals(-1, upgrade.getUpgradeCost())
    }
}
