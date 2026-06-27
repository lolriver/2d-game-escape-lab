package com.escapelab.gravityshift.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Enumerates the visual screens (scenes) in the application.
 */
enum class Scene {
    SPLASH,
    MAIN_MENU,
    LEVEL_SELECT,
    CHARACTERS,
    MISSIONS,
    GAMEPLAY,
    SETTINGS
}

/**
 * Handles navigation and active scene switching in the game application.
 * Jetpack Compose UI binds directly to [currentScene] to transition between screens.
 */
object SceneManager {
    private val _currentScene = MutableStateFlow(Scene.SPLASH)
    val currentScene = _currentScene.asStateFlow()

    private val sceneHistory = java.util.Stack<Scene>()

    /**
     * Navigates to a new scene, archiving the current one in history.
     */
    fun navigateTo(scene: Scene) {
        if (_currentScene.value != scene) {
            sceneHistory.push(_currentScene.value)
            _currentScene.value = scene
        }
    }

    /**
     * Pops back to the previous scene if history exists.
     */
    fun goBack(): Boolean {
        if (!sceneHistory.isEmpty()) {
            _currentScene.value = sceneHistory.pop()
            return true
        }
        return false
    }

    /**
     * Forces navigation to a scene, wiping navigation history.
     */
    fun setRoot(scene: Scene) {
        sceneHistory.clear()
        _currentScene.value = scene
    }
}
