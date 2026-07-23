package com.aikansh.guide.communication

class MessageShortener {
    fun shorten(message: String): String {
        val normalized = message
            .trim()
            .replace(Regex("\\s+"), " ")

        if (containsProtectedMeaning(normalized)) return normalized

        return normalized
            .replace(Regex("(?i)\\b(um|uh|actually|basically|you know)\\b"), "")
            .replace(Regex("(?i)^(hello|hi|hey)[,!]?\\s*"), "")
            .replace(Regex("(?i)\\bmy name is\\b"), "")
            .replace(Regex("(?i)\\bdear\\b"), "")
            .replace(Regex("(?i)^i am going to\\b"), "Going to")
            .replace(Regex("(?i)^i am going\\b"), "Going")
            .replace(Regex("(?i)^i want to go\\b"), "I go")
            .replace(Regex("(?i)\\bdo you want to\\b"), "Want to")
            .replace(Regex("(?i)\\bwould you like to\\b"), "Want to")
            .replace(Regex("\\s+"), " ")
            .replace(Regex("\\s+([?.!,])"), "$1")
            .trim()
    }

    private fun containsProtectedMeaning(message: String): Boolean {
        val protectedWords = Regex("(?i)\\b(not|don't|dont|never|emergency|help|warning)\\b")
        val containsNumber = Regex("\\d").containsMatchIn(message)
        return protectedWords.containsMatchIn(message) || containsNumber
    }
}
