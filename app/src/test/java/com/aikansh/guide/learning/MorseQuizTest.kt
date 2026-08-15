package com.aikansh.guide.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MorseQuizTest {
    @Test
    fun `each beginner question has one correct option`() {
        BeginnerMorseQuiz.questions.forEach { question ->
            assertTrue(question.correctPattern in question.options)
            assertEquals(1, question.options.count { it == question.correctPattern })
        }
    }

    @Test
    fun `every quiz question has a matching haptic lesson`() {
        val lessonCharacters = BeginnerMorseLessons.lessons.map { it.character }.toSet()

        assertTrue(BeginnerMorseQuiz.questions.all { it.character in lessonCharacters })
    }
}

