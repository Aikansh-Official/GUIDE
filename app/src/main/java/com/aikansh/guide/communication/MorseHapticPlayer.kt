package com.aikansh.guide.communication

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class MorseHapticPlayer(context: Context) {
    private val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    fun canVibrate(): Boolean = vibrator.hasVibrator()

    fun play(message: String, unitMillis: Long = MorsePlaybackPlanner.DEFAULT_UNIT_MILLIS): Boolean {
        if (!canVibrate()) return false

        val safeUnit = unitMillis.coerceIn(
            MorsePlaybackPlanner.MIN_UNIT_MILLIS,
            MorsePlaybackPlanner.MAX_UNIT_MILLIS
        )
        if (!MorsePlaybackPlanner.create(message, safeUnit).isWithinSafetyLimit) return false
        val pattern = MorseCodeConverter.vibrationPattern(message, safeUnit)
        vibrate(pattern)
        return true
    }

    fun cue(cue: HapticCue, unitMillis: Long = MorsePlaybackPlanner.DEFAULT_UNIT_MILLIS): Boolean {
        if (!canVibrate()) return false
        val unit = unitMillis.coerceIn(
            MorsePlaybackPlanner.MIN_UNIT_MILLIS,
            MorsePlaybackPlanner.MAX_UNIT_MILLIS
        )
        val pattern = when (cue) {
            HapticCue.Start -> longArrayOf(0L, unit, unit)
            HapticCue.Complete -> longArrayOf(0L, unit * 3)
            HapticCue.Error -> longArrayOf(0L, unit * 3, unit, unit * 3)
            HapticCue.Emergency -> longArrayOf(0L, unit * 3, unit, unit * 3, unit, unit * 3)
            HapticCue.Pause -> longArrayOf(0L, unit, unit * 3)
            HapticCue.Resume -> longArrayOf(0L, unit, unit)
        }
        vibrate(pattern)
        return true
    }

    fun stop() = vibrator.cancel()

    private fun vibrate(pattern: LongArray) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, -1)
        }
    }
}

enum class HapticCue {
    Start,
    Complete,
    Error,
    Emergency,
    Pause,
    Resume
}

