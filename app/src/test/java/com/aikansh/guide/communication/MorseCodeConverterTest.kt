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
}
