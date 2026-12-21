package com.tetris80.offline.ui.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.tetris80.offline.engine.EngineEvent

class HapticController(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun onEvent(event: EngineEvent, enabled: Boolean) {
        if (!enabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        val effect = when (event) {
            EngineEvent.MOVED, EngineEvent.ROTATED ->
                VibrationEffect.createOneShot(10L, 65)
            EngineEvent.HELD ->
                VibrationEffect.createOneShot(14L, 95)
            EngineEvent.LOCKED ->
                VibrationEffect.createOneShot(18L, 120)
            EngineEvent.LINES_CLEARED ->
                VibrationEffect.createOneShot(32L, 180)
            EngineEvent.TETRIS_CLEARED ->
                VibrationEffect.createWaveform(longArrayOf(0, 35, 45, 55), intArrayOf(0, 220, 0, 255), -1)
            EngineEvent.LEVEL_UP ->
                VibrationEffect.createWaveform(longArrayOf(0, 20, 35, 25), intArrayOf(0, 150, 0, 200), -1)
            EngineEvent.GAME_OVER ->
                VibrationEffect.createOneShot(90L, 210)
        }
        runCatching { vib.vibrate(effect) }
    }
}
