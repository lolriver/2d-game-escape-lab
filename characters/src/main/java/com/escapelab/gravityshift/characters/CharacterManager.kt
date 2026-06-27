package com.escapelab.gravityshift.characters

import com.escapelab.gravityshift.save.SaveManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Centrally manages character upgrades (e.g. magnet range) and shop unlocks (skins).
 * Reads and writes progress states to [SaveManager].
 */
class CharacterManager(private val saveManager: SaveManager) {

    private val _skins = MutableStateFlow<List<Skin>>(emptyList())
    val skins = _skins.asStateFlow()

    private val _upgrades = MutableStateFlow<List<Upgrade>>(emptyList())
    val upgrades = _upgrades.asStateFlow()

    private val _activeSkinId = MutableStateFlow("skin_default")
    val activeSkinId = _activeSkinId.asStateFlow()

    init {
        loadCharacterData()
    }

    private fun loadCharacterData() {
        val saveData = saveManager.load()

        // 1. Initialize Skins Shop
        val defaultSkins = listOf(
            Skin("skin_default", "Default Hazmat", 0, "hazmat_green", isUnlocked = true),
            Skin("skin_neon", "Neon Runner", 500, "neon_purple"),
            Skin("skin_cyborg", "Cybernetic Suit", 1500, "cyborg_silver"),
            Skin("skin_quantum", "Quantum Shiftier", 3000, "quantum_gold")
        )
        
        defaultSkins.forEach { skin ->
            if (saveData.unlockedSkins.contains(skin.id)) {
                skin.isUnlocked = true
            }
        }
        _skins.value = defaultSkins
        _activeSkinId.value = saveData.activeSkinId

        // 2. Initialize Upgrades List
        val defaultUpgrades = listOf(
            Upgrade("gravity_cooldown", "Gravity Dampener", "Reduces shift cooldown", 200),
            Upgrade("shield_duration", "Nano Shielding", "Extends forcefield timer", 300),
            Upgrade("magnet_range", "Tractor Beam", "Increases item attraction range", 250)
        )

        defaultUpgrades.forEach { upgrade ->
            val savedLevel = saveData.upgrades[upgrade.id] ?: 1
            upgrade.currentLevel = savedLevel
        }
        _upgrades.value = defaultUpgrades
    }

    /**
     * Attempts to purchase a skin using player coins.
     */
    fun unlockSkin(skinId: String): Boolean {
        val saveData = saveManager.load()
        val skinList = _skins.value
        val skin = skinList.find { it.id == skinId } ?: return false
        if (skin.isUnlocked) return true

        if (saveData.totalCoins >= skin.cost) {
            val updatedCoins = saveData.totalCoins - skin.cost
            val updatedSkins = saveData.unlockedSkins + skinId
            skin.isUnlocked = true

            saveManager.save(
                saveData.copy(
                    totalCoins = updatedCoins,
                    unlockedSkins = updatedSkins
                )
            )
            _skins.value = skinList.toList() // Trigger Flow update
            return true
        }
        return false
    }

    /**
     * Selects an unlocked skin as active.
     */
    fun selectSkin(skinId: String): Boolean {
        val skin = _skins.value.find { it.id == skinId } ?: return false
        if (!skin.isUnlocked) return false

        val saveData = saveManager.load()
        saveManager.save(saveData.copy(activeSkinId = skinId))
        _activeSkinId.value = skinId
        return true
    }

    /**
     * Performs upgrade on a character attribute.
     */
    fun purchaseUpgrade(upgradeId: String): Boolean {
        val saveData = saveManager.load()
        val upgradeList = _upgrades.value
        val upgrade = upgradeList.find { it.id == upgradeId } ?: return false
        if (upgrade.currentLevel >= upgrade.maxLevel) return false

        val cost = upgrade.getUpgradeCost()
        if (cost <= 0) return false

        if (saveData.totalCoins >= cost) {
            val updatedCoins = saveData.totalCoins - cost
            upgrade.currentLevel += 1

            // Prepare updated upgrades map
            val updatedUpgradesMap = saveData.upgrades.toMutableMap()
            updatedUpgradesMap[upgradeId] = upgrade.currentLevel

            saveManager.save(
                saveData.copy(
                    totalCoins = updatedCoins,
                    upgrades = updatedUpgradesMap
                )
            )
            _upgrades.value = upgradeList.toList() // Trigger Flow update
            return true
        }
        return false
    }
}
