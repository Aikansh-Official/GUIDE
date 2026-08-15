package com.aikansh.guide.learning

data class MorseLesson(
    val character: Char,
    val pattern: String,
    val timingHint: String
)

object BeginnerMorseLessons {
    private val definitions = listOf(
        'E' to ".", 'T' to "-", 'A' to ".-", 'N' to "-.", 'I' to "..", 'M' to "--",
        'S' to "...", 'O' to "---", 'R' to ".-.", 'K' to "-.-", 'U' to "..-", 'D' to "-..",
        'G' to "--.", 'W' to ".--", 'H' to "....", 'V' to "...-", 'F' to "..-.",
        'L' to ".-..", 'P' to ".--.", 'J' to ".---",
        'B' to "-...", 'X' to "-..-", 'C' to "-.-.", 'Y' to "-.--", 'Z' to "--..",
        'Q' to "--.-"
    )

    val lessons = definitions
        .filter { it.first in 'A'..'Z' }
        .map { (character, pattern) ->
            MorseLesson(character, pattern, timingHint(pattern))
        }

    private fun timingHint(pattern: String): String = when (pattern) {
        "." -> "One short vibration"
        "-" -> "One long vibration"
        else -> pattern.map { mark -> if (mark == '.') "Short" else "Long" }
            .joinToString(", then ")
    }
}

