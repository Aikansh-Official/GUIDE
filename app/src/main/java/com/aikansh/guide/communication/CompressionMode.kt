package com.aikansh.guide.communication

enum class CompressionMode {
    Exact,
    Short;

    val displayName: String
        get() = when (this) {
            Exact -> "EXACT"
            Short -> "SAFE SHORT"
        }

    companion object {
        fun fromStoredName(value: String?): CompressionMode = runCatching {
            value?.let(::valueOf) ?: Short
        }.getOrDefault(Short)
    }
}

