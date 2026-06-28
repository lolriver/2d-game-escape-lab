package com.escapelab.gravityshift.missions

import android.util.Log
import com.escapelab.gravityshift.events.*
import com.escapelab.gravityshift.save.SaveManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Centrally manages, tracks, and persists achievements and missions progress.
 * Subscribes to [GameEventBus] and updates values based on published gameplay events.
 */
class MissionManager(
    private val saveManager: SaveManager,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {

    private val tag = "MissionManager"

    private val _activeMissions = MutableStateFlow<List<Mission>>(emptyList())
    val activeMissions = _activeMissions.asStateFlow()

    init {
        loadMissions()
        observeEvents()
    }

    private fun loadMissions() {
        val saveData = saveManager.load()
        
        // Define standard starter missions
        val list = listOf(
            Mission("m_coins", "Collect 100 energy cores in total", 100, coinReward = 500),
            Mission("m_shifts", "Shift gravity 50 times in total", 50, coinReward = 300),
            Mission("m_victory", "Escape 5 lab sectors (levels)", 5, coinReward = 1000)
        )

        // Load progress from save data
        list.forEach { mission ->
            if (saveData.missionsCompleted.contains(mission.id)) {
                mission.currentValue = mission.targetValue
                mission.isCompleted = true
            } else {
                // Populate current progress values
                if (mission.id == "m_coins") {
                    mission.currentValue = saveData.totalCoins.coerceAtMost(mission.targetValue) // placeholder or load actual progress
                }
            }
        }
        _activeMissions.value = list
    }

    private fun observeEvents() {
        scope.launch {
            GameEventBus.events.collect { event ->
                when (event) {
                    is CoinCollectedEvent -> handleMissionProgress("m_coins", event.value)
                    is GravityShiftedEvent -> handleMissionProgress("m_shifts", 1)
                    is LevelCompletedEvent -> handleMissionProgress("m_victory", 1)
                    else -> {}
                }
            }
        }
    }

    @Synchronized
    private fun handleMissionProgress(missionId: String, amount: Int) {
        val currentList = _activeMissions.value
        val mission = currentList.find { it.id == missionId } ?: return
        if (mission.isCompleted) return

        val completedNow = mission.progress(amount)
        if (completedNow) {
            Log.d(tag, "Mission Completed: ${mission.description}! Rewarding ${mission.coinReward} coins.")
            
            // Persist completion state
            val saveData = saveManager.load()
            val newCompleted = saveData.missionsCompleted + missionId
            val newCoins = saveData.totalCoins + mission.coinReward
            saveManager.save(
                saveData.copy(
                    missionsCompleted = newCompleted,
                    totalCoins = newCoins
                )
            )
            
            // Publish global settings update event or update GameManager
            // (In app wrapper we'll bridge save states and managers)
        }
        
        // Re-assign list to trigger StateFlow updates
        _activeMissions.value = currentList.toList()
    }
}
