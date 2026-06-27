package com.escapelab.gravityshift.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import com.escapelab.gravityshift.save.SaveManager

/**
 * Concrete Android AudioManager handling low-latency sound effects (SoundPool)
 * and loopable music playback (MediaPlayer) with custom volume scaling.
 */
class AndroidAudioManager(
    private val context: Context,
    private val saveManager: SaveManager
) : AudioManager {

    private val tag = "AndroidAudioManager"
    private var soundPool: SoundPool? = null
    private val soundMap = mutableMapOf<String, Int>()
    
    private var mediaPlayer: MediaPlayer? = null
    private var currentMusicTrack: String? = null
    
    private var musicVolume = 1.0f
    private var sfxVolume = 1.0f

    init {
        // Load volumes from local settings save game
        val saveData = saveManager.load()
        // Default settings can be retrieved or updated
        Log.d(tag, "Initializing AudioManager with active config settings.")
    }

    override fun init() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(attrs)
            .build()

        // Safely pre-load sound resource identifiers.
        // We look up the resources dynamically to prevent compilation crash if resources don't exist yet.
        loadSound("shift", "raw/sfx_shift")
        loadSound("coin", "raw/sfx_coin")
        loadSound("death", "raw/sfx_death")
        loadSound("click", "raw/sfx_click")
        loadSound("victory", "raw/sfx_victory")
    }

    private fun loadSound(name: String, resPath: String) {
        val pool = soundPool ?: return
        val resId = context.resources.getIdentifier(resPath, null, context.packageName)
        if (resId != 0) {
            soundMap[name] = pool.load(context, resId, 1)
        } else {
            Log.w(tag, "Audio resource $resPath not found. Dynamic loading skipped.")
        }
    }

    override fun playSfx(soundName: String) {
        val pool = soundPool ?: return
        val soundId = soundMap[soundName]
        if (soundId != null) {
            pool.play(soundId, sfxVolume, sfxVolume, 1, 0, 1.0f)
        } else {
            Log.d(tag, "SFX '$soundName' triggered but resource was not loaded.")
        }
    }

    override fun playMusic(trackName: String) {
        if (currentMusicTrack == trackName && mediaPlayer?.isPlaying == true) return

        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null

        val resPath = if (trackName == "menu") "raw/bgm_menu" else "raw/bgm_lab"
        val resId = context.resources.getIdentifier(resPath, null, context.packageName)

        if (resId != 0) {
            try {
                mediaPlayer = MediaPlayer.create(context, resId).apply {
                    isLooping = true
                    setVolume(musicVolume, musicVolume)
                    start()
                }
                currentMusicTrack = trackName
            } catch (e: Exception) {
                Log.e(tag, "Failed to initialize MediaPlayer for track $trackName: ${e.message}")
            }
        } else {
            Log.d(tag, "Music track '$trackName' requested but raw resource was absent.")
        }
    }

    override fun pauseMusic() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    override fun resumeMusic() {
        if (mediaPlayer != null && mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
        }
    }

    override fun setMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        mediaPlayer?.setVolume(musicVolume, musicVolume)
    }

    override fun setSfxVolume(volume: Float) {
        sfxVolume = volume.coerceIn(0f, 1f)
    }

    override fun release() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        soundPool?.release()
        soundPool = null
        soundMap.clear()
    }
}
