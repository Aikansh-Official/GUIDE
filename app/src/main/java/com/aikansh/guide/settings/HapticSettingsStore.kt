package com.aikansh.guide.settings

import android.content.Context
import com.aikansh.guide.communication.MorsePlaybackPlanner

class HapticSettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var unitMillis: Long
        get() = preferences
            .getLong(KEY_UNIT_MILLIS, DEFAULT_UNIT_MILLIS)
            .coerceIn(MorsePlaybackPlanner.MIN_UNIT_MILLIS, MorsePlaybackPlanner.MAX_UNIT_MILLIS)
        set(value) {
            preferences.edit()
                .putLong(
                    KEY_UNIT_MILLIS,
                    value.coerceIn(
                        MorsePlaybackPlanner.MIN_UNIT_MILLIS,
                        MorsePlaybackPlanner.MAX_UNIT_MILLIS
                    )
                )
                .apply()
        }

    private companion object {
        const val FILE_NAME = "guide_haptic_settings"
        const val KEY_UNIT_MILLIS = "morse_unit_millis"
        const val DEFAULT_UNIT_MILLIS = 120L
    }
}

