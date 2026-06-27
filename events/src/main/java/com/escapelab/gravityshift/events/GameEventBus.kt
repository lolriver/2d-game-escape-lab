package com.escapelab.gravityshift.events

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Marker interface for all game events.
 */
interface GameEvent

/**
 * Event fired when gravity direction changes.
 */
data class GravityShiftedEvent(val isUpsideDown: Boolean) : GameEvent

/**
 * Event fired when a collectible coin is grabbed.
 */
data class CoinCollectedEvent(val value: Int) : GameEvent

/**
 * Event fired when player hits an obstacle or falls out of bounds.
 */
data class PlayerDiedEvent(val reason: String) : GameEvent

/**
 * Event fired when the game ends.
 */
data class GameOverEvent(val finalScore: Int, val coinsCollected: Int) : GameEvent

/**
 * Event fired when a level is completed.
 */
data class LevelCompletedEvent(val levelIndex: Int, val timeTakenSeconds: Float) : GameEvent

/**
 * Event fired when settings (like volume or SFX) are updated.
 */
data class SettingsChangedEvent(val musicVolume: Float, val sfxVolume: Float) : GameEvent

/**
 * Lightweight, thread-safe Event Bus using Kotlin Coroutines SharedFlow.
 * Enables loose coupling between Gameplay, UI, Audio, Missions, and Save modules.
 */
object GameEventBus {
    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 64)
    val events = _events.asSharedFlow()

    /**
     * Publishes an event to all subscribers.
     */
    fun publish(event: GameEvent) {
        _events.tryEmit(event)
    }
}
