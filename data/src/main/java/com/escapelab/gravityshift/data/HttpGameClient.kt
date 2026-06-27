package com.escapelab.gravityshift.data

import android.util.Log

/**
 * Handles remote network calls, online high-scores submissions,
 * and dynamic game balance configuration overrides.
 */
object HttpGameClient {

    private val tag = "HttpGameClient"

    /**
     * Submits a player's score to the global leaderboards online.
     */
    fun submitHighScore(playerId: String, score: Int, onComplete: (success: Boolean) -> Unit) {
        Log.i(tag, "Dispatching HTTP Request -> Submit score: $score for player: $playerId")
        // In a production setup, we would execute an HTTP POST request asynchronously.
        onComplete(true)
    }

    /**
     * Fetches dynamic game configurations (e.g. current scroll speed offsets).
     */
    fun fetchRemoteConfig(onResult: (config: Map<String, String>) -> Unit) {
        Log.i(tag, "Fetching remote configuration parameters...")
        onResult(
            mapOf(
                "base_speed_factor" to "1.0",
                "double_coin_event" to "false"
            )
        )
    }
}
