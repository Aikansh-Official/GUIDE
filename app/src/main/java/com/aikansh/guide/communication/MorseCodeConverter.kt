package com.aikansh.guide.communication

object MorseCodeConverter {
    private val alphabet = mapOf(
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
        'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
        'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
        'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
        'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
        'Z' to "--..",
        '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
        '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.",
        '?' to "..--..", '.' to ".-.-.-", ',' to "--..--", '!' to "-.-.--"
    )

    fun encode(message: String): String = message
        .uppercase()
        .trim()
        .split(Regex("\\s+"))
        .mapNotNull { word ->
            word.mapNotNull(alphabet::get)
                .joinToString(" ")
                .takeIf { it.isNotBlank() }
        }
        .joinToString(" / ")

    fun unsupportedCharacters(message: String): Set<Char> = message
        .uppercase()
        .filter { !it.isWhitespace() && it !in alphabet }
        .toSet()

    fun vibrationPattern(
        message: String,
        unitMillis: Long = MorsePlaybackPlanner.DEFAULT_UNIT_MILLIS
    ): LongArray {
        val safeUnit = unitMillis.coerceIn(
            MorsePlaybackPlanner.MIN_UNIT_MILLIS,
            MorsePlaybackPlanner.MAX_UNIT_MILLIS
        )
        val pattern = mutableListOf(0L)
        val words = message.uppercase().trim().split(Regex("\\s+"))

        words.forEachIndexed { wordIndex, word ->
            word.mapNotNull(alphabet::get).forEachIndexed { letterIndex, letter ->
                letter.forEachIndexed { markIndex, mark ->
                    pattern += if (mark == '.') safeUnit else safeUnit * 3
                    pattern += if (markIndex == letter.lastIndex) safeUnit * 3 else safeUnit
                }
                if (letterIndex == word.lastIndex && wordIndex != words.lastIndex) {
                    pattern[pattern.lastIndex] += safeUnit * 4
                }
            }
        }
        return pattern.toLongArray()
    }
}

