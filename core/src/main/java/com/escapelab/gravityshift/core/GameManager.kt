package com.escapelab.gravityshift.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Centrally manages high-level game state, active gameplay progress, scores, 
 * collected coins/energy, and settings transitions.
 */
object GameManager {
    private val _gameState = MutableStateFlow(GameState.INITIALIZING)
    val gameState = _gameState.asStateFlow()

    private val _currentScore = MutableStateFlow(0)
    val currentScore = _currentScore.asStateFlow()

    private val _highScore = MutableStateFlow(0)
    val highScore = _highScore.asStateFlow()

    private val _coinsCollected = MutableStateFlow(0)
    val coinsCollected = _coinsCollected.asStateFlow()

    private val _totalCoins = MutableStateFlow(0)
    val totalCoins = _totalCoins.asStateFlow()

    private val _activeLevelIndex = MutableStateFlow(0)
    val activeLevelIndex = _activeLevelIndex.asStateFlow()

    private val _selectedSkinId = MutableStateFlow("skin_default")
    val selectedSkinId = _selectedSkinId.asStateFlow()

    /**
     * Shifts the high-level game state.
     */
    fun setGameState(state: GameState) {
        _gameState.value = state
        if (state == GameState.PLAYING) {
            // Reset temporary gameplay tallies
            _currentScore.value = 0
            _coinsCollected.value = 0
        }
    }

    /**
     * Submits a new score during gameplay.
     */
    fun incrementScore(amount: Int) {
        _currentScore.value += amount
        if (_currentScore.value > _highScore.value) {
            _highScore.value = _currentScore.value
        }
    }

    /**
     * Adds coins collected during the current level.
     */
    fun collectCoin(value: Int) {
        _coinsCollected.value += value
    }

    /**
     * Commits the temporary session coins to the total balance.
     */
    fun commitSessionProgress(persistedHighScore: Int, totalCoinsBalance: Int) {
        _highScore.value = persistedHighScore
        _totalCoins.value = totalCoinsBalance + _coinsCollected.value
    }

    /**
     * Overwrites total coins (useful when loading from save game or purchase).
     */
    fun setTotalCoins(amount: Int) {
        _totalCoins.value = amount
    }

    /**
     * Selects active level index.
     */
    fun setLevel(index: Int) {
        _activeLevelIndex.value = index
    }

    /**
     * Selects active player skin.
     */
    fun selectSkin(skinId: String) {
        _selectedSkinId.value = skinId
    }

    /**
     * Deducts coins (for character purchases or upgrades).
     */
    fun purchaseItem(cost: Int): Boolean {
        if (_totalCoins.value >= cost) {
            _totalCoins.value -= cost
            return true
        }
        return false
    }
}
