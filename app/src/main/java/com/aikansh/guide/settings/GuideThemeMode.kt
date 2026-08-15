package com.aikansh.guide.settings

enum class GuideThemeMode {
    White,
    Black;

    companion object {
        fun fromStoredName(value: String?): GuideThemeMode =
            entries.firstOrNull { it.name == value } ?: White
    }
}

