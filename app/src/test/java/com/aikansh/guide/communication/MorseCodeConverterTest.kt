package com.aikansh.guide.communication

import org.junit.Assert.assertEquals
import org.junit.Test

class MorseCodeConverterTest {
    @Test
    fun `encodes SOS using standard Morse`() {
        assertEquals("... --- ...", MorseCodeConverter.encode("SOS"))
    }

    @Test
    fun `separates words with a slash`() {
        assertEquals(".... .. / - .... . .-. .", MorseCodeConverter.encode("HI THERE"))
    }

    @Test
    fun `reports symbols that are not in the supported alphabet`() {
        assertEquals(setOf('@', '#'), MorseCodeConverter.unsupportedCharacters("A@ #"))
    }

    @Test
    fun `does not render empty words for unsupported symbols`() {
        assertEquals(".- / -...", MorseCodeConverter.encode("A @ B"))
    }

    @Test
    fun `vibration pattern clamps an unsafe unit`() {
        assertEquals(
            MorseCodeConverter.vibrationPattern("E", MorsePlaybackPlanner.MAX_UNIT_MILLIS).toList(),
            MorseCodeConverter.vibrationPattern("E", Long.MAX_VALUE).toList()
        )
    }
}

