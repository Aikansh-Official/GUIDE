package com.aikansh.guide.emergency

import android.content.Context

class EmergencyContactStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    val phoneNumber: String
        get() = preferences.getString(KEY_PHONE_NUMBER, "").orEmpty()

    val message: String
        get() = preferences.getString(KEY_MESSAGE, DEFAULT_MESSAGE).orEmpty()

    fun save(phoneNumber: String, message: String) {
        preferences.edit()
            .putString(KEY_PHONE_NUMBER, phoneNumber)
            .putString(KEY_MESSAGE, message)
            .apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val FILE_NAME = "guide_emergency_contact"
        const val KEY_PHONE_NUMBER = "phone_number"
        const val KEY_MESSAGE = "message"
        const val DEFAULT_MESSAGE = "I need help. Please contact me as soon as possible."
    }
}

