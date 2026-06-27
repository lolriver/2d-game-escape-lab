package com.escapelab.gravityshift.gameplay

import android.graphics.Canvas
import android.util.Log
import android.view.SurfaceHolder

/**
 * Manages the main game loop thread, aiming for a stable 60 FPS update and render rate.
 */
class GameLoop(
    private val holder: SurfaceHolder,
    private val updateRunnable: () -> Unit,
    private val renderRunnable: (Canvas) -> Unit
) : Thread() {

    private val tag = "GameLoop"
    private val targetFps = 60
    private val targetTime = 1000L / targetFps // ~16.6ms per frame

    @Volatile
    var isRunning = false

    override fun run() {
        Log.i(tag, "GameLoop thread started running.")
        var startTime: Long
        var timeMillis: Long
        var waitTime: Long

        while (isRunning) {
            startTime = System.currentTimeMillis()
            var canvas: Canvas? = null

            try {
                // Update game state logic
                updateRunnable()

                // Render current frame
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    synchronized(holder) {
                        renderRunnable(canvas)
                    }
                }
            } catch (e: Exception) {
                Log.e(tag, "Error encountered in GameLoop run cycle: ${e.message}")
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (e: Exception) {
                        Log.e(tag, "Failed to unlock canvas: ${e.message}")
                    }
                }
            }

            // Limit execution cycle to maintain 60 FPS
            timeMillis = System.currentTimeMillis() - startTime
            waitTime = targetTime - timeMillis

            if (waitTime > 0) {
                try {
                    sleep(waitTime)
                } catch (e: InterruptedException) {
                    // Thread interrupted, loop terminates
                }
            }
        }
        Log.i(tag, "GameLoop thread terminated.")
    }
}
