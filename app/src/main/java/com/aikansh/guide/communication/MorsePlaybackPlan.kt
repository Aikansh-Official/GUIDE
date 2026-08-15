package com.aikansh.guide.communication

/**
 * Keeps Morse timing policy independent from Android's vibrator API.
 * A plan can be tested on a JVM and then executed by the haptic player.
 */
data class MorsePlaybackPlan(
    val message: String,
    val unitMillis: Long,
    val durationMillis: Long,
    val isWithinSafetyLimit: Boolean,
    val chunks: List<MorsePlaybackChunk> = emptyList()
)

data class MorsePlaybackChunk(
    val text: String,
    val durationMillis: Long
)

object MorsePlaybackPlanner {
    const val DEFAULT_UNIT_MILLIS = 120L
    const val MIN_UNIT_MILLIS = 40L
    const val MAX_UNIT_MILLIS = 500L
    const val MAX_DURATION_MILLIS = 60_000L
    const val MAX_MESSAGE_CHARACTERS = 240
    const val MAX_CHUNK_CHARACTERS = 24

    fun create(
        message: String,
        unitMillis: Long = DEFAULT_UNIT_MILLIS
    ): MorsePlaybackPlan {
        val safeUnit = unitMillis.coerceIn(MIN_UNIT_MILLIS, MAX_UNIT_MILLIS)
        if (message.length > MAX_MESSAGE_CHARACTERS) {
            return MorsePlaybackPlan(
                message = message,
                unitMillis = safeUnit,
                durationMillis = MAX_DURATION_MILLIS + 1,
                isWithinSafetyLimit = false,
                chunks = emptyList()
            )
        }
        val normalizedMessage = message.trim().replace(Regex("\\s+"), " ")
        if (normalizedMessage.isBlank() || MorseCodeConverter.encode(normalizedMessage).isBlank()) {
            return MorsePlaybackPlan(
                message = message,
                unitMillis = safeUnit,
                durationMillis = 0L,
                isWithinSafetyLimit = false,
                chunks = emptyList()
            )
        }
        val chunks = chunkMessage(normalizedMessage).map { chunkText ->
            MorsePlaybackChunk(
                text = chunkText,
                durationMillis = durationFor(chunkText, safeUnit)
            )
        }
        val duration = chunks.fold(0L) { total, chunk ->
            if (total > Long.MAX_VALUE - chunk.durationMillis) Long.MAX_VALUE
            else total + chunk.durationMillis
        }

        return MorsePlaybackPlan(
            message = message,
            unitMillis = safeUnit,
            durationMillis = duration,
            isWithinSafetyLimit = duration <= MAX_DURATION_MILLIS,
            chunks = chunks
        )
    }

    private fun durationFor(message: String, unitMillis: Long): Long {
        val patternDuration = MorseCodeConverter.vibrationPattern(message, unitMillis)
            .fold(0L) { total, segment ->
                if (total > Long.MAX_VALUE - segment) Long.MAX_VALUE
                else total + segment
            }
        return if (patternDuration > Long.MAX_VALUE - unitMillis) {
            Long.MAX_VALUE
        } else {
            patternDuration + unitMillis
        }
    }

    private fun chunkMessage(message: String): List<String> {
        val normalized = message.trim().replace(Regex("\\s+"), " ")
        if (normalized.isBlank()) return emptyList()

        val chunks = mutableListOf<String>()
        var start = 0
        while (start < normalized.length) {
            var end = minOf(start + MAX_CHUNK_CHARACTERS, normalized.length)
            // Keep a following word gap with the preceding chunk. Otherwise a
            // split at "word| word" would incorrectly vibrate a 3-unit letter
            // gap instead of the required 7-unit word gap.
            if (end < normalized.length && normalized[end] == ' ') end++
            chunks += normalized.substring(start, end)
            start = end
        }
        return chunks
    }
}

