package com.aikansh.guide.settings

import android.content.Context

class ThemeSettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var mode: GuideThemeMode
        get() = GuideThemeMode.fromStoredName(preferences.getString(KEY_MODE, GuideThemeMode.White.name))
        set(value) {
            preferences.edit().putString(KEY_MODE, value.name).apply()
        }

    private companion object {
        const val FILE_NAME = "guide_theme_settings"
        const val KEY_MODE = "theme_mode"
    }
}

