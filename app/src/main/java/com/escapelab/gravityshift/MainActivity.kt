package com.escapelab.gravityshift

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import com.escapelab.gravityshift.ads.AdmobAdManager
import com.escapelab.gravityshift.audio.AndroidAudioManager
import com.escapelab.gravityshift.characters.CharacterManager
import com.escapelab.gravityshift.core.GameManager
import com.escapelab.gravityshift.core.Scene
import com.escapelab.gravityshift.core.SceneManager
import com.escapelab.gravityshift.gameplay.GameSurfaceView
import com.escapelab.gravityshift.missions.MissionManager
import com.escapelab.gravityshift.save.SaveManager
import com.escapelab.gravityshift.ui.GravityShiftAppContent

/**
 * MainActivity driving the fullscreen gameplay Canvas and Jetpack Compose UI menus.
 */
class MainActivity : ComponentActivity() {

    private lateinit var saveManager: SaveManager
    private lateinit var audioManager: AndroidAudioManager
    private lateinit var adManager: AdmobAdManager
    private lateinit var characterManager: CharacterManager
    private lateinit var missionManager: MissionManager
    
    private lateinit var gameSurfaceView: GameSurfaceView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Make the game fullscreen and hide system bars
        hideSystemBars()

        // 1. Retrieve secure save manager from Application
        val app = application as EscapeLabApplication
        saveManager = app.saveManager

        // 2. Initialize Managers
        audioManager = AndroidAudioManager(this, saveManager).apply { init() }
        adManager = AdmobAdManager(this).apply { init() }
        characterManager = CharacterManager(saveManager)
        missionManager = MissionManager(saveManager, lifecycleScope)

        // 3. Prewarm game state from local progress
        val loadedSave = saveManager.load()
        GameManager.commitSessionProgress(loadedSave.highScore, loadedSave.totalCoins)
        GameManager.selectSkin(loadedSave.activeSkinId)

        // 4. Create the native rendering SurfaceView
        gameSurfaceView = GameSurfaceView(this).apply {
            setupDependencies(audioManager, saveManager)
        }

        // 5. Host Compose Views
        setContent {
            val currentScene by SceneManager.currentScene.collectAsState()

            Box(modifier = Modifier.fillMaxSize()) {
                // If gameplay is active, render the custom SurfaceView Canvas
                if (currentScene == Scene.GAMEPLAY) {
                    AndroidView(
                        factory = { gameSurfaceView },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Render Compose Menu/Overlay layers
                GravityShiftAppContent(
                    audioManager = audioManager,
                    characterManager = characterManager,
                    missionManager = missionManager,
                    onStartGame = {
                        gameSurfaceView.startNewGame()
                    }
                )
            }
        }

        // Start playing menu music
        audioManager.playMusic("menu")
    }

    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            val controller = window.insetsController
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            )
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
            )
        }
    }

    override fun onResume() {
        super.onResume()
        audioManager.resumeMusic()
        hideSystemBars()
    }

    override fun onPause() {
        super.onPause()
        audioManager.pauseMusic()
    }

    override fun onDestroy() {
        super.onDestroy()
        audioManager.release()
    }
}
