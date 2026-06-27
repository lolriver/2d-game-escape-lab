package com.escapelab.gravityshift.characters

/**
 * Data container representing a player avatar skin.
 */
data class Skin(
    val id: String,
    val name: String,
    val cost: Int,
    val assetPath: String, // String representation of raw file or drawable asset
    var isUnlocked: Boolean = false
)
