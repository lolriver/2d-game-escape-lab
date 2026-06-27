package com.escapelab.gravityshift.audio

/**
 * Interface detailing background music and sound effects controls.
 */
interface AudioManager {
    /**
     * Pre-loads sound effect assets into memory.
     */
    fun init()

    /**
     * Triggers a short-duration sound effect (e.g. death, coin grab).
     */
    fun playSfx(soundName: String)

    /**
     * Starts playing a loopable music file.
     */
    fun playMusic(trackName: String)

    /**
     * Pauses the currently playing background track.
     */
    fun pauseMusic()

    /**
     * Resumes the paused background track.
     */
    fun resumeMusic()

    /**
     * Modifies the music playback volume (0.0 to 1.0).
     */
    fun setMusicVolume(volume: Float)

    /**
     * Modifies the sound effects playback volume (0.0 to 1.0).
     */
    fun setSfxVolume(volume: Float)

    /**
     * Releases active audio hardware resources when game goes out of focus.
     */
    fun release()
}
