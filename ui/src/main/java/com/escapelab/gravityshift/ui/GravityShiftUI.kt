package com.escapelab.gravityshift.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.escapelab.gravityshift.audio.AudioManager
import com.escapelab.gravityshift.characters.CharacterManager
import com.escapelab.gravityshift.core.GameManager
import com.escapelab.gravityshift.core.GameState
import com.escapelab.gravityshift.core.Scene
import com.escapelab.gravityshift.core.SceneManager
import com.escapelab.gravityshift.missions.MissionManager

// Harmonious Premium Neon Color Palette
val SpaceBlack = Color(0xFF0B0E14)
val DarkGreyGlass = Color(0xCC1A1F2C)
val NeonCyan = Color(0xFF00E6FF)
val NeonPurple = Color(0xFFBD00FF)
val NeonGreen = Color(0xFF00FF66)
val NeonRed = Color(0xFFFF3366)
val SoftGold = Color(0xFFFFD700)

/**
 * Root Composable orchestrating screens based on Active Scene and GameState.
 */
@Composable
fun GravityShiftAppContent(
    audioManager: AudioManager,
    characterManager: CharacterManager,
    missionManager: MissionManager,
    onStartGame: () -> Unit
) {
    val currentScene by SceneManager.currentScene.collectAsState()
    val gameState by GameManager.gameState.collectAsState()

    val score by GameManager.currentScore.collectAsState()
    val highScore by GameManager.highScore.collectAsState()
    val coinsCollected by GameManager.coinsCollected.collectAsState()
    val totalCoins by GameManager.totalCoins.collectAsState()
    val activeLevel by GameManager.activeLevelIndex.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = SpaceBlack
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentScene) {
                Scene.SPLASH -> SplashScreen()
                
                Scene.MAIN_MENU -> MainMenuScreen(
                    highScore = highScore,
                    totalCoins = totalCoins,
                    onStartGame = {
                        onStartGame()
                        SceneManager.navigateTo(Scene.GAMEPLAY)
                    }
                )
                
                Scene.LEVEL_SELECT -> LevelSelectScreen(
                    totalCoins = totalCoins
                )

                Scene.CHARACTERS -> CharacterShopScreen(
                    characterManager = characterManager,
                    totalCoins = totalCoins
                )

                Scene.MISSIONS -> MissionsScreen(
                    missionManager = missionManager
                )

                Scene.SETTINGS -> SettingsScreen(
                    audioManager = audioManager
                )

                Scene.GAMEPLAY -> {
                    // HUD Overlays laid on top of the native Canvas GameSurfaceView
                    GameHUDOverlay(
                        score = score,
                        coinsCollected = coinsCollected,
                        gameState = gameState,
                        onPause = { GameManager.setGameState(GameState.PAUSED) },
                        onResume = { GameManager.setGameState(GameState.PLAYING) },
                        onQuit = {
                            GameManager.setGameState(GameState.MENU)
                            SceneManager.navigateTo(Scene.MAIN_MENU)
                        },
                        onRestart = {
                            onStartGame()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SpaceBlack, Color(0xFF131A26)))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "GRAVITY SHIFT",
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NeonCyan,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ESCAPE LAB",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NeonPurple,
                letterSpacing = 8.sp
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(color = NeonCyan)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Initializing Systems...",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
        
        // Auto jump to Menu after 2 seconds
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(2000)
            SceneManager.setRoot(Scene.MAIN_MENU)
            GameManager.setGameState(GameState.MENU)
        }
    }
}

@Composable
fun MainMenuScreen(
    highScore: Int,
    totalCoins: Int,
    onStartGame: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Title Block
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 64.dp)
        ) {
            Text(
                text = "GRAVITY SHIFT",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = NeonCyan
            )
            Text(
                text = "ESCAPE LAB",
                fontSize = 20.sp,
                color = NeonPurple,
                letterSpacing = 4.sp
            )
        }

        // Stats Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkGreyGlass)
                .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Sector High Score", color = Color.Gray, fontSize = 14.sp)
            Text(text = highScore.toString(), color = NeonGreen, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Energy Cores: ", color = Color.Gray, fontSize = 14.sp)
                Text(text = totalCoins.toString(), color = SoftGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Button Group
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NeonButton(text = "PLAY", color = NeonCyan, onClick = onStartGame)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    NeonButton(text = "SHOP", color = NeonPurple, onClick = { SceneManager.navigateTo(Scene.CHARACTERS) })
                }
                Box(modifier = Modifier.weight(1f)) {
                    NeonButton(text = "MISSIONS", color = NeonPurple, onClick = { SceneManager.navigateTo(Scene.MISSIONS) })
                }
            }
            NeonButton(text = "SETTINGS", color = Color.Gray, onClick = { SceneManager.navigateTo(Scene.SETTINGS) })
        }
    }
}

@Composable
fun LevelSelectScreen(totalCoins: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(24.dp)
    ) {
        Text("SELECT SECTOR", fontSize = 28.sp, color = NeonCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))
        
        val levelsList = listOf("Sector 1: Entry Corridor", "Sector 2: Laser Labs", "Sector 3: Reactor Chamber", "Sector 4: Gravity Core", "Sector 5: Escape Hatch")
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            levelsList.forEachIndexed { index, name ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            GameManager.setLevel(index)
                            SceneManager.navigateTo(Scene.GAMEPLAY)
                            GameManager.setGameState(GameState.PLAYING)
                        },
                    colors = CardDefaults.cardColors(containerColor = DarkGreyGlass)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("▶", color = NeonCyan)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        NeonButton(text = "BACK", color = Color.Gray, onClick = { SceneManager.goBack() })
    }
}

@Composable
fun CharacterShopScreen(characterManager: CharacterManager, totalCoins: Int) {
    val skins by characterManager.skins.collectAsState()
    val upgrades by characterManager.upgrades.collectAsState()
    val activeSkin by characterManager.activeSkinId.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0 = Skins, 1 = Upgrades

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("LAB SHOP", fontSize = 28.sp, color = NeonPurple, fontWeight = FontWeight.Bold)
            Text("Cores: $totalCoins", color = SoftGold, fontWeight = FontWeight.Bold)
        }

        // Tabs
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            TabButton(text = "SKINS", active = activeTab == 0, onClick = { activeTab = 0 }, modifier = Modifier.weight(1f))
            TabButton(text = "UPGRADES", active = activeTab == 1, onClick = { activeTab = 1 }, modifier = Modifier.weight(1f))
        }

        Box(modifier = Modifier.weight(1f)) {
            if (activeTab == 0) {
                // Skins List
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    skins.forEach { skin ->
                        val isActive = skin.id == activeSkin
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkGreyGlass)
                                .border(1.dp, if (isActive) NeonCyan else Color.Transparent, RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(skin.name, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(if (skin.isUnlocked) "Unlocked" else "Cost: ${skin.cost} Cores", color = Color.Gray, fontSize = 12.sp)
                            }
                            if (isActive) {
                                Text("ACTIVE", color = NeonCyan, fontWeight = FontWeight.Bold)
                            } else if (skin.isUnlocked) {
                                TextButton(onClick = { characterManager.selectSkin(skin.id) }) {
                                    Text("SELECT", color = NeonGreen)
                                }
                            } else {
                                Button(
                                    onClick = { characterManager.unlockSkin(skin.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                                ) {
                                    Text("BUY")
                                }
                            }
                        }
                    }
                }
            } else {
                // Upgrades List
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    upgrades.forEach { upgrade ->
                        val cost = upgrade.getUpgradeCost()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkGreyGlass)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(upgrade.name, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(upgrade.description, color = Color.Gray, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Lvl: ${upgrade.currentLevel}/${upgrade.maxLevel}", color = NeonCyan, fontSize = 12.sp)
                            }
                            if (upgrade.currentLevel >= upgrade.maxLevel) {
                                Text("MAX", color = NeonGreen, fontWeight = FontWeight.Bold)
                            } else {
                                Button(
                                    onClick = { characterManager.purchaseUpgrade(upgrade.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                ) {
                                    Text("UP ($cost)", color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }
        }

        NeonButton(text = "BACK", color = Color.Gray, onClick = { SceneManager.goBack() })
    }
}

@Composable
fun MissionsScreen(missionManager: MissionManager) {
    val missions by missionManager.activeMissions.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(24.dp)
    ) {
        Text("MISSIONS", fontSize = 28.sp, color = NeonCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            missions.forEach { mission ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkGreyGlass)
                        .padding(16.dp)
                ) {
                    Text(mission.description, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Progress bar
                    val progressPercent = if (mission.targetValue > 0) mission.currentValue.toFloat() / mission.targetValue else 0f
                    LinearProgressIndicator(
                        progress = progressPercent,
                        color = if (mission.isCompleted) NeonGreen else NeonCyan,
                        trackColor = Color.DarkGray,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${mission.currentValue}/${mission.targetValue}", color = Color.Gray, fontSize = 12.sp)
                        Text(if (mission.isCompleted) "Completed" else "Reward: ${mission.coinReward} Cores", color = if (mission.isCompleted) NeonGreen else SoftGold, fontSize = 12.sp)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        NeonButton(text = "BACK", color = Color.Gray, onClick = { SceneManager.goBack() })
    }
}

@Composable
fun SettingsScreen(audioManager: AudioManager) {
    var musicVol by remember { mutableStateOf(1f) }
    var sfxVol by remember { mutableStateOf(1f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("SETTINGS", fontSize = 28.sp, color = NeonCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))
        
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Column {
                Text("Music Volume", color = Color.White)
                Slider(
                    value = musicVol,
                    onValueChange = {
                        musicVol = it
                        audioManager.setMusicVolume(it)
                    },
                    colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                )
            }

            Column {
                Text("Sound Effects (SFX) Volume", color = Color.White)
                Slider(
                    value = sfxVol,
                    onValueChange = {
                        sfxVol = it
                        audioManager.setSfxVolume(it)
                    },
                    colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                )
            }
        }

        NeonButton(text = "BACK", color = Color.Gray, onClick = { SceneManager.goBack() })
    }
}

@Composable
fun GameHUDOverlay(
    score: Int,
    coinsCollected: Int,
    gameState: GameState,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onQuit: () -> Unit,
    onRestart: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Floating Pause Button
        if (gameState == GameState.PLAYING) {
            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            ) {
                Text("⏸", color = Color.White, fontSize = 24.sp)
            }
        }

        // Overlay dialogs based on state
        AnimatedVisibility(
            visible = gameState == GameState.PAUSED,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkGreyGlass)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("GAME PAUSED", fontSize = 24.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                    NeonButton(text = "RESUME", color = NeonGreen, onClick = onResume)
                    NeonButton(text = "RESTART", color = NeonCyan, onClick = onRestart)
                    NeonButton(text = "QUIT", color = NeonRed, onClick = onQuit)
                }
            }
        }

        AnimatedVisibility(
            visible = gameState == GameState.GAME_OVER,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(320.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkGreyGlass)
                        .border(1.dp, NeonRed.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("DEFEAT", fontSize = 32.sp, color = NeonRed, fontWeight = FontWeight.Black)
                    Text("Crashed in lab core", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Score:", color = Color.Gray)
                        Text(score.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cores Collected:", color = Color.Gray)
                        Text(coinsCollected.toString(), color = SoftGold, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    NeonButton(text = "RETRY", color = NeonCyan, onClick = onRestart)
                    NeonButton(text = "MAIN MENU", color = Color.Gray, onClick = onQuit)
                }
            }
        }

        AnimatedVisibility(
            visible = gameState == GameState.VICTORY,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(320.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkGreyGlass)
                        .border(1.dp, NeonGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("SECTOR ESCAPED", fontSize = 28.sp, color = NeonGreen, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Final Score:", color = Color.Gray)
                        Text(score.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cores Collected:", color = Color.Gray)
                        Text(coinsCollected.toString(), color = SoftGold, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    NeonButton(text = "CONTINUE", color = NeonGreen, onClick = onQuit)
                }
            }
        }
    }
}

// Reusable Custom UI Components with Neon Aesthetics
@Composable
fun NeonButton(text: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Transparent)
            .border(1.5.dp, color, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (color == Color.Gray) Color.LightGray else color,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun TabButton(text: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick)
            .background(if (active) NeonPurple.copy(alpha = 0.2f) else Color.Transparent)
            .border(
                width = if (active) 1.dp else 0.dp,
                color = if (active) NeonPurple else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (active) Color.White else Color.Gray,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}
