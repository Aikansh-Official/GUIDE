package com.aikansh.guide.learning

import android.content.Context

class LearningProgressStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var completedCharacters: String
        get() = LearningProgress.sanitize(preferences.getString(KEY_COMPLETED, "").orEmpty())
        set(value) {
            preferences.edit()
                .putString(KEY_COMPLETED, LearningProgress.sanitize(value))
                .apply()
        }

    fun clear() {
        preferences.edit().remove(KEY_COMPLETED).apply()
    }

    private companion object {
        const val FILE_NAME = "guide_learning_progress"
        const val KEY_COMPLETED = "completed_characters"
    }
}

