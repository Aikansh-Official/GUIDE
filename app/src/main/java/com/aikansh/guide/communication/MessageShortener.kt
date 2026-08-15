package com.aikansh.guide.communication

class MessageShortener {
    fun compress(message: String, mode: CompressionMode): String = when (mode) {
        CompressionMode.Exact -> normalize(message)
        CompressionMode.Short -> safelyShorten(message)
    }

    /**
     * Produces the only kind of automatic shortening that is safe to do without
     * asking the user: removing conversational padding. Content words are kept
     * in their original order, so names, numbers, negation, and intent survive.
     */
    fun safelyShorten(message: String): String {
        val normalized = normalize(message)
        if (normalized.isBlank()) return ""

        return normalized
            .replace(Regex("(?i)^(hello|hi|hey)[,!]?\\s*"), "")
            .replace(Regex("(?i)^(um|uh|actually|basically|you know)[,;:]?\\s+"), "")
            .replace(Regex("\\s+"), " ")
            .replace(Regex("\\s+([?.!,])"), "$1")
            .trim()
    }

    /** Kept as a compatibility name for callers while the safe policy evolves. */
    @Deprecated("Use compress(message, mode) so the policy is explicit.")
    fun shorten(message: String): String = safelyShorten(message)

    private fun normalize(message: String): String = message
        .trim()
        .replace(Regex("\\s+"), " ")

}

