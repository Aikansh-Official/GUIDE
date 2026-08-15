package com.aikansh.guide.learning

/**
 * Keeps persisted progress limited to the lesson set and in a stable order.
 * Preferences can outlive a lesson-list update, so the UI must not trust raw
 * stored text as a count.
 */
object LearningProgress {
    fun sanitize(
        storedCharacters: String,
        lessons: List<MorseLesson> = BeginnerMorseLessons.lessons
    ): String {
        val allowed = lessons.map { it.character }.toSet()
        return storedCharacters
            .filter { it in allowed }
            .toList()
            .distinct()
            .joinToString(separator = "")
    }
}

