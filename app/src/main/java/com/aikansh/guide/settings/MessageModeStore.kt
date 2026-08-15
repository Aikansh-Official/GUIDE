package com.aikansh.guide.settings

import android.content.Context
import com.aikansh.guide.communication.CompressionMode

class MessageModeStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var mode: CompressionMode
        get() = CompressionMode.fromStoredName(preferences.getString(KEY_MODE, CompressionMode.Short.name))
        set(value) {
            preferences.edit().putString(KEY_MODE, value.name).apply()
        }

    private companion object {
        const val FILE_NAME = "guide_message_settings"
        const val KEY_MODE = "compression_mode"
    }
}

