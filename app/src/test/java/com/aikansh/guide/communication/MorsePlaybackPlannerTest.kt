package com.aikansh.guide.communication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MorsePlaybackPlannerTest {
    @Test
    fun `planner uses the same unit as the haptic pattern`() {
        val plan = MorsePlaybackPlanner.create("E", unitMillis = 100L)

        assertEquals(100L, plan.unitMillis)
        assertEquals(MorseCodeConverter.vibrationPattern("E", 100L).sum() + 100L, plan.durationMillis)
        assertTrue(plan.isWithinSafetyLimit)
    }

    @Test
    fun `planner clamps an unsafe speed and rejects an overlong message`() {
        val plan = MorsePlaybackPlanner.create("A".repeat(1_000), unitMillis = 1L)

        assertEquals(MorsePlaybackPlanner.MIN_UNIT_MILLIS, plan.unitMillis)
        assertFalse(plan.isWithinSafetyLimit)
    }

    @Test
    fun `planner clamps an unusually slow unit to the shared maximum`() {
        val plan = MorsePlaybackPlanner.create("E", unitMillis = Long.MAX_VALUE)

        assertEquals(MorsePlaybackPlanner.MAX_UNIT_MILLIS, plan.unitMillis)
        assertTrue(plan.isWithinSafetyLimit)
    }

    @Test
    fun `planner creates bounded chunks that preserve normalized text`() {
        val message = "A".repeat(50) + " B"
        val plan = MorsePlaybackPlanner.create(message, unitMillis = 100L)

        assertTrue(plan.chunks.isNotEmpty())
        assertTrue(plan.chunks.all { it.text.length <= MorsePlaybackPlanner.MAX_CHUNK_CHARACTERS + 1 })
        assertEquals(message, plan.chunks.joinToString(separator = "") { it.text })
    }

    @Test
    fun `planner keeps a word gap with the preceding chunk`() {
        val message = "A".repeat(MorsePlaybackPlanner.MAX_CHUNK_CHARACTERS - 1) + " B"
        val plan = MorsePlaybackPlanner.create(message, unitMillis = 100L)

        assertEquals("A".repeat(MorsePlaybackPlanner.MAX_CHUNK_CHARACTERS - 1) + " ", plan.chunks.first().text)
    }

    @Test
    fun `planner may attach one separator to a full content chunk`() {
        val message = "A".repeat(MorsePlaybackPlanner.MAX_CHUNK_CHARACTERS) + " B"
        val plan = MorsePlaybackPlanner.create(message, unitMillis = 100L)

        assertEquals("A".repeat(MorsePlaybackPlanner.MAX_CHUNK_CHARACTERS) + " ", plan.chunks.first().text)
        assertTrue(plan.chunks.first().text.length <= MorsePlaybackPlanner.MAX_CHUNK_CHARACTERS + 1)
    }

    @Test
    fun `planner rejects a message with no supported Morse characters`() {
        val plan = MorsePlaybackPlanner.create("😀")

        assertTrue(plan.chunks.isEmpty())
        assertFalse(plan.isWithinSafetyLimit)
        assertEquals(0L, plan.durationMillis)
    }
}

