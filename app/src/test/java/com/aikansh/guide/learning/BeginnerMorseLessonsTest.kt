package com.aikansh.guide.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class BeginnerMorseLessonsTest {
    @Test
    fun `first lesson teaches E as one dot`() {
        assertEquals(MorseLesson('E', ".", "One short vibration"), BeginnerMorseLessons.lessons.first())
    }

    @Test
    fun `learning progress removes duplicates and unknown characters`() {
        assertEquals("ETA", LearningProgress.sanitize("EE#TAA"))
    }

    @Test
    fun `curriculum covers every English letter exactly once`() {
        assertEquals(26, BeginnerMorseLessons.lessons.size)
        assertEquals(26, BeginnerMorseLessons.lessons.map { it.character }.distinct().size)
        assertEquals(('A'..'Z').toSet(), BeginnerMorseLessons.lessons.map { it.character }.toSet())
    }
}

