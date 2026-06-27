package com.escapelab.gravityshift.gameplay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.escapelab.gravityshift.audio.AudioManager
import com.escapelab.gravityshift.core.GameManager
import com.escapelab.gravityshift.core.GameState
import com.escapelab.gravityshift.effects.ParticleSystem
import com.escapelab.gravityshift.events.CoinCollectedEvent
import com.escapelab.gravityshift.events.GameEventBus
import com.escapelab.gravityshift.events.GravityShiftedEvent
import com.escapelab.gravityshift.events.PlayerDiedEvent
import com.escapelab.gravityshift.levels.Level
import com.escapelab.gravityshift.levels.LevelManager
import com.escapelab.gravityshift.levels.Obstacle
import com.escapelab.gravityshift.levels.ObstacleType
import com.escapelab.gravityshift.save.SaveManager

/**
 * SurfaceView hosting the main game screen, handling canvas renders and tap controls.
 */
class GameSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : SurfaceView(context, attrs, defStyleAttr), SurfaceHolder.Callback {

    private val tag = "GameSurfaceView"
    private var gameLoop: GameLoop? = null
    
    val player = Player()
    private var activeLevel: Level? = null
    
    private var distanceTraveled = 0f
    private var isInitialized = false

    // Custom managers passed in via initialization
    private var audioManager: AudioManager? = null
    private var saveManager: SaveManager? = null

    // Canvas drawing paints
    private val bgPaint = Paint()
    private val playerPaint = Paint().apply { color = Color.GREEN }
    private val spikePaint = Paint().apply { color = Color.RED }
    private val corePaint = Paint().apply { color = Color.YELLOW }
    private val blockPaint = Paint().apply { color = Color.LTGRAY }
    private val hudPaint = Paint().apply {
        color = Color.WHITE
        textSize = 48f
        isFakeBoldText = true
    }

    private var screenWidth = 1080f
    private var screenHeight = 1920f
    private var floorY = 1700f
    private var ceilingY = 200f

    init {
        holder.addCallback(this)
    }

    /**
     * Injects dependencies needed for game operations.
     */
    fun setupDependencies(audio: AudioManager, save: SaveManager) {
        this.audioManager = audio
        this.saveManager = save
    }

    /**
     * Starts a new game session at the currently selected level.
     */
    fun startNewGame() {
        val levelIndex = GameManager.activeLevelIndex.value
        activeLevel = LevelManager.getLevel(levelIndex)
        
        distanceTraveled = 0f
        player.reset(screenHeight)
        ParticleSystem.clear()
        
        GameManager.setGameState(GameState.PLAYING)
        audioManager?.playMusic("lab")
        isInitialized = true
        Log.i(tag, "Started level: ${activeLevel?.name}")
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        screenWidth = width.toFloat()
        screenHeight = height.toFloat()
        
        // Define floor and ceiling boundaries (margins from screen edge)
        floorY = screenHeight * 0.85f
        ceilingY = screenHeight * 0.15f
        
        player.reset(screenHeight)

        // Instantiate game loop
        gameLoop = GameLoop(holder, { update() }, { canvas -> render(canvas) }).apply {
            isRunning = true
            start()
        }
        
        // Auto start session if in PLAYING state
        if (GameManager.gameState.value == GameState.PLAYING) {
            startNewGame()
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        screenWidth = width.toFloat()
        screenHeight = height.toFloat()
        floorY = screenHeight * 0.85f
        ceilingY = screenHeight * 0.15f
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        var retry = true
        gameLoop?.isRunning = false
        while (retry) {
            try {
                gameLoop?.join()
                retry = false
            } catch (e: InterruptedException) {
                // Keep trying to join loop thread
            }
        }
        gameLoop = null
        audioManager?.pauseMusic()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (GameManager.gameState.value == GameState.PLAYING) {
                // Tap to shift gravity!
                player.shiftGravity()
                audioManager?.playSfx("shift")
                GameEventBus.publish(GravityShiftedEvent(player.isUpsideDown))
                
                // Spawn dust particles
                val particleY = if (player.isUpsideDown) player.position.y + player.height else player.position.y
                ParticleSystem.spawnShiftTrail(player.position.x, particleY, Color.CYAN)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    /**
     * Game logic tick. Called by GameLoop thread.
     */
    private fun update() {
        if (GameManager.gameState.value != GameState.PLAYING || !isInitialized) return

        val level = activeLevel ?: return
        
        // 1. Advance scroll distance
        distanceTraveled += level.baseScrollSpeed
        GameManager.incrementScore(1)

        // 2. Check Victory condition
        if (distanceTraveled >= level.targetDistance) {
            GameManager.setGameState(GameState.VICTORY)
            audioManager?.playSfx("victory")
            
            // Persist progress
            val currentCoins = GameManager.coinsCollected.value
            val currentHigh = GameManager.highScore.value
            val saved = saveManager?.load()
            if (saved != null) {
                val updatedCoins = saved.totalCoins + currentCoins
                val updatedHigh = if (currentHigh > saved.highScore) currentHigh else saved.highScore
                val updatedLevels = saved.completedLevels + level.index
                saveManager?.save(saved.copy(totalCoins = updatedCoins, highScore = updatedHigh, completedLevels = updatedLevels))
                GameManager.commitSessionProgress(updatedHigh, updatedCoins)
            }
            return
        }

        // 3. Update player physics
        PhysicsEngine.updatePlayerPhysics(player, screenHeight, floorY, ceilingY)
        player.updateTimers()

        // 4. Update obstacle positions and evaluate collisions
        for (obstacle in level.obstacles) {
            // Calculate absolute screen X coordinate for the obstacle
            // Offset from starting distance offset
            val obsX = obstacle.position.x - distanceTraveled
            
            // Render checks: Only evaluate if visible/near screen
            if (obsX < -obstacle.width || obsX > screenWidth + 100f) continue

            // Map relative Y coordinates (0.0 to 1.0) into gameplay zone: floorY to ceilingY
            val absoluteObsY = ceilingY + obstacle.position.y * (floorY - ceilingY - obstacle.height)

            // Evaluate intersection
            val collided = PhysicsEngine.checkCollision(
                player.position.x, player.position.y, player.width, player.height,
                obsX, absoluteObsY, obstacle.width, obstacle.height
            )

            if (collided) {
                when (obstacle.type) {
                    ObstacleType.ENERGY_CORE -> {
                        // Collect coin
                        GameManager.collectCoin(1)
                        audioManager?.playSfx("coin")
                        ParticleSystem.spawnCollectSparkle(obsX + obstacle.width / 2f, absoluteObsY + obstacle.height / 2f, Color.YELLOW)
                        
                        // Emit event (allows missions manager to pick up achievements progress)
                        GameEventBus.publish(CoinCollectedEvent(1))
                        
                        // Temporarily move out of bounds to simulate consumption
                        obstacle.position.x = -9999f
                    }
                    ObstacleType.SHIELD_UP -> {
                        player.shieldActive = true
                        player.shieldTimerTicks = 300 // 5 seconds at 60fps
                        audioManager?.playSfx("coin")
                        obstacle.position.x = -9999f
                    }
                    ObstacleType.LASER_BEAM, ObstacleType.STEEL_SPIKE -> {
                        // Deadly
                        if (player.shieldActive) {
                            // Pop shield instead of death
                            player.shieldActive = false
                            player.shieldTimerTicks = 0
                            audioManager?.playSfx("shift") // shield pop sound
                            obstacle.position.x = -9999f
                        } else {
                            handlePlayerDeath("Crashed into ${obstacle.type}")
                        }
                    }
                    ObstacleType.CRATE -> {
                        // Stop movement or bounce back (crashing into blocker)
                        player.velocity.y = 0f
                        if (player.isUpsideDown) {
                            player.position.y = absoluteObsY + obstacle.height
                        } else {
                            player.position.y = absoluteObsY - player.height
                        }
                    }
                }
            }
        }
    }

    private fun handlePlayerDeath(reason: String) {
        GameManager.setGameState(GameState.GAME_OVER)
        audioManager?.playSfx("death")
        ParticleSystem.spawnExplosion(player.position.x + player.width / 2f, player.position.y + player.height / 2f, Color.RED)
        
        GameEventBus.publish(PlayerDiedEvent(reason))

        // Commit coins collected during the run
        val currentCoins = GameManager.coinsCollected.value
        val saved = saveManager?.load()
        if (saved != null) {
            val updatedCoins = saved.totalCoins + currentCoins
            saveManager?.save(saved.copy(totalCoins = updatedCoins))
            GameManager.commitSessionProgress(saved.highScore, updatedCoins)
        }
    }

    /**
     * Main Canvas Drawing pipeline. Called by GameLoop.
     */
    private fun render(canvas: Canvas) {
        // 1. Draw Lab Background Gradient
        val gradient = LinearGradient(0f, 0f, 0f, screenHeight, Color.parseColor("#0F2027"), Color.parseColor("#2C5364"), Shader.TileMode.CLAMP)
        bgPaint.shader = gradient
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, bgPaint)
        bgPaint.shader = null // Clear shader

        // 2. Draw Floor and Ceiling bars
        bgPaint.color = Color.parseColor("#1c2d37")
        canvas.drawRect(0f, 0f, screenWidth, ceilingY, bgPaint)
        canvas.drawRect(0f, floorY, screenWidth, screenHeight, bgPaint)

        // Draw boundaries separation lines
        bgPaint.color = Color.parseColor("#00E6FF") // Neon blue borders
        bgPaint.strokeWidth = 5f
        canvas.drawLine(0f, ceilingY, screenWidth, ceilingY, bgPaint)
        canvas.drawLine(0f, floorY, screenWidth, floorY, bgPaint)

        if (GameManager.gameState.value != GameState.PLAYING || !isInitialized) return

        val level = activeLevel ?: return

        // 3. Draw Level Obstacles
        for (obstacle in level.obstacles) {
            val obsX = obstacle.position.x - distanceTraveled
            if (obsX < -obstacle.width || obsX > screenWidth + 100f) continue

            val absoluteObsY = ceilingY + obstacle.position.y * (floorY - ceilingY - obstacle.height)

            when (obstacle.type) {
                ObstacleType.STEEL_SPIKE -> {
                    spikePaint.color = Color.parseColor("#FF3366")
                    canvas.drawRect(obsX, absoluteObsY, obsX + obstacle.width, absoluteObsY + obstacle.height, spikePaint)
                }
                ObstacleType.LASER_BEAM -> {
                    spikePaint.color = Color.argb(180, 255, 0, 50)
                    canvas.drawRect(obsX, absoluteObsY, obsX + obstacle.width, absoluteObsY + obstacle.height, spikePaint)
                }
                ObstacleType.CRATE -> {
                    blockPaint.color = Color.parseColor("#CD853F")
                    canvas.drawRect(obsX, absoluteObsY, obsX + obstacle.width, absoluteObsY + obstacle.height, blockPaint)
                }
                ObstacleType.ENERGY_CORE -> {
                    corePaint.color = Color.YELLOW
                    canvas.drawCircle(obsX + obstacle.width / 2f, absoluteObsY + obstacle.height / 2f, obstacle.width / 2f, corePaint)
                }
                ObstacleType.SHIELD_UP -> {
                    corePaint.color = Color.CYAN
                    canvas.drawCircle(obsX + obstacle.width / 2f, absoluteObsY + obstacle.height / 2f, obstacle.width / 2f, corePaint)
                }
            }
        }

        // 4. Draw Player Avatar (Hazmat skin customization colors)
        val skinColor = when (GameManager.selectedSkinId.value) {
            "skin_neon" -> Color.parseColor("#BD00FF")
            "skin_cyborg" -> Color.parseColor("#E0E0E0")
            "skin_quantum" -> Color.parseColor("#FFD700")
            else -> Color.parseColor("#00FF66") // Default hazmat green
        }
        playerPaint.color = skinColor
        canvas.drawRect(
            player.position.x, player.position.y,
            player.position.x + player.width, player.position.y + player.height,
            playerPaint
        )

        // Draw Player Shield indicator
        if (player.shieldActive) {
            playerPaint.color = Color.argb(100, 0, 229, 255)
            canvas.drawCircle(
                player.position.x + player.width / 2f,
                player.position.y + player.height / 2f,
                player.width * 0.9f,
                playerPaint
            )
        }

        // 5. Draw Particle systems
        ParticleSystem.updateAndRender(canvas)

        // 6. Draw HUD overlays onto the Canvas
        hudPaint.color = Color.WHITE
        canvas.drawText("Score: ${GameManager.currentScore.value}", 50f, ceilingY - 50f, hudPaint)
        canvas.drawText("Cores: ${GameManager.coinsCollected.value}", screenWidth - 350f, ceilingY - 50f, hudPaint)
        
        // Progress bar
        val progressPercent = (distanceTraveled / level.targetDistance).coerceIn(0f, 1f)
        hudPaint.color = Color.DKGRAY
        canvas.drawRect(screenWidth * 0.2f, floorY + 40f, screenWidth * 0.8f, floorY + 60f, hudPaint)
        hudPaint.color = Color.parseColor("#00E6FF")
        canvas.drawRect(screenWidth * 0.2f, floorY + 40f, screenWidth * 0.2f + (screenWidth * 0.6f * progressPercent), floorY + 60f, hudPaint)
    }
}
