package com.escapelab.gravityshift.core

/**
 * Enumerates the high-level states of the game lifecycle.
 */
enum class GameState {
    /** The game is initializing or showing loading/splash screen. */
    INITIALIZING,
    
    /** The player is in the main menu. */
    MENU,
    
    /** The game is currently loading level data. */
    LOADING,
    
    /** The player is actively playing. */
    PLAYING,
    
    /** The game is paused. */
    PAUSED,
    
    /** The player died, showing game over and stats. */
    GAME_OVER,
    
    /** The player completed a level successfully. */
    VICTORY
}
