package com.escapelab.gravityshift.levels

import com.escapelab.gravityshift.core.Vector2D

/**
 * Manages level assets and layout mapping.
 * Predefines levels with custom obstacle placements.
 */
object LevelManager {

    private val levels = mutableListOf<Level>()

    init {
        generateLevels()
    }

    private fun generateLevels() {
        // Level 1: Sector 1 - Entry Corridor
        levels.add(
            Level(
                index = 0,
                name = "Sector 1: Entry Corridor",
                targetDistance = 2000f,
                baseScrollSpeed = 8f,
                obstacleDensity = 1.0f,
                obstacles = listOf(
                    Obstacle(ObstacleType.ENERGY_CORE, Vector2D(400f, 0.2f), 40f, 40f),
                    Obstacle(ObstacleType.ENERGY_CORE, Vector2D(450f, 0.2f), 40f, 40f),
                    Obstacle(ObstacleType.CRATE, Vector2D(600f, 0.0f), 80f, 80f),
                    Obstacle(ObstacleType.ENERGY_CORE, Vector2D(700f, 0.8f), 40f, 40f),
                    Obstacle(ObstacleType.STEEL_SPIKE, Vector2D(900f, 0.0f), 60f, 100f),
                    Obstacle(ObstacleType.SHIELD_UP, Vector2D(1100f, 0.5f), 50f, 50f),
                    Obstacle(ObstacleType.ENERGY_CORE, Vector2D(1300f, 0.8f), 40f, 40f),
                    Obstacle(ObstacleType.STEEL_SPIKE, Vector2D(1500f, 0.9f), 60f, 100f), // Ceiling spike
                    Obstacle(ObstacleType.CRATE, Vector2D(1700f, 0.0f), 80f, 80f)
                )
            )
        )

        // Level 2: Sector 2 - Laser Labs
        levels.add(
            Level(
                index = 1,
                name = "Sector 2: Laser Labs",
                targetDistance = 3000f,
                baseScrollSpeed = 10f,
                obstacleDensity = 1.2f,
                obstacles = listOf(
                    Obstacle(ObstacleType.ENERGY_CORE, Vector2D(300f, 0.8f), 40f, 40f),
                    Obstacle(ObstacleType.LASER_BEAM, Vector2D(500f, 0.3f), 40f, 250f),
                    Obstacle(ObstacleType.ENERGY_CORE, Vector2D(700f, 0.2f), 40f, 40f),
                    Obstacle(ObstacleType.STEEL_SPIKE, Vector2D(900f, 0.0f), 60f, 100f),
                    Obstacle(ObstacleType.CRATE, Vector2D(1100f, 0.0f), 80f, 80f),
                    Obstacle(ObstacleType.CRATE, Vector2D(1180f, 0.0f), 80f, 80f), // Stacked crates
                    Obstacle(ObstacleType.LASER_BEAM, Vector2D(1400f, 0.5f), 40f, 250f),
                    Obstacle(ObstacleType.SHIELD_UP, Vector2D(1600f, 0.2f), 50f, 50f),
                    Obstacle(ObstacleType.ENERGY_CORE, Vector2D(1800f, 0.8f), 40f, 40f),
                    Obstacle(ObstacleType.STEEL_SPIKE, Vector2D(2100f, 0.9f), 60f, 100f),
                    Obstacle(ObstacleType.LASER_BEAM, Vector2D(2400f, 0.4f), 40f, 250f)
                )
            )
        )

        // Level 3: Sector 3 - Reactor Chamber (dynamic procedural helper)
        levels.add(
            Level(
                index = 2,
                name = "Sector 3: Reactor Chamber",
                targetDistance = 4500f,
                baseScrollSpeed = 12f,
                obstacleDensity = 1.5f,
                obstacles = generateProceduralObstacles(4500f, 12f)
            )
        )
    }

    private fun generateProceduralObstacles(distance: Float, speed: Float): List<Obstacle> {
        val list = mutableListOf<Obstacle>()
        var currentX = 400f
        var step = 250f
        
        while (currentX < distance - 300f) {
            val rand = Math.random()
            when {
                rand < 0.3 -> {
                    // Spawn coins
                    list.add(Obstacle(ObstacleType.ENERGY_CORE, Vector2D(currentX, 0.2f), 40f, 40f))
                    list.add(Obstacle(ObstacleType.ENERGY_CORE, Vector2D(currentX + 50f, 0.3f), 40f, 40f))
                    list.add(Obstacle(ObstacleType.ENERGY_CORE, Vector2D(currentX + 100f, 0.2f), 40f, 40f))
                    currentX += 150f
                }
                rand < 0.6 -> {
                    // Spawn Spike or Laser
                    if (Math.random() < 0.5) {
                        // Ground spike
                        list.add(Obstacle(ObstacleType.STEEL_SPIKE, Vector2D(currentX, 0.0f), 60f, 100f))
                    } else {
                        // Ceiling spike
                        list.add(Obstacle(ObstacleType.STEEL_SPIKE, Vector2D(currentX, 0.9f), 60f, 100f))
                    }
                    currentX += 300f
                }
                rand < 0.85 -> {
                    // Laser Beam
                    list.add(Obstacle(ObstacleType.LASER_BEAM, Vector2D(currentX, 0.3f), 45f, 220f))
                    currentX += 400f
                }
                else -> {
                    // Power up or Crate
                    list.add(Obstacle(ObstacleType.SHIELD_UP, Vector2D(currentX, 0.5f), 50f, 50f))
                    currentX += 200f
                }
            }
            currentX += step
        }
        return list
    }

    fun getLevel(index: Int): Level? {
        if (index in 0 until levels.size) {
            return levels[index]
        }
        // Endless Mode Generation if index exceeds bounds
        return Level(
            index = index,
            name = "Sector ${index + 1}: Infinite Depths",
            targetDistance = 999999f,
            baseScrollSpeed = 12f + (index * 0.5f).coerceAtMost(6f),
            obstacleDensity = 1.5f + (index * 0.1f).coerceAtMost(1.0f),
            obstacles = generateProceduralObstacles(50000f, 12f)
        )
    }

    fun getAllLevels(): List<Level> = levels
}
