package com.aikansh.guide.communication

import org.junit.Assert.assertEquals
import org.junit.Test

class MessageShortenerTest {
    private val shortener = MessageShortener()

    @Test
    fun `safe shortening removes padding but preserves semantic words`() {
        assertEquals(
            "I want to go eat food",
            shortener.safelyShorten("hello um I want to go eat food")
        )
    }

    @Test
    fun `safe shortening keeps names numbers and negation`() {
        val message = "Hey, Aikansh cannot meet at 7:30, do not wait."

        assertEquals("Aikansh cannot meet at 7:30, do not wait.", shortener.safelyShorten(message))
    }

    @Test
    fun `exact mode normalizes spacing without rewriting content`() {
        assertEquals(
            "Hello, I want to go eat food.",
            shortener.compress("  Hello,   I want to go eat food. ", CompressionMode.Exact)
        )
    }

    @Test
    fun `safe shortening preserves a casual invitation`() {
        val result = shortener.compress("I am going home to eat. Do you want to come?", CompressionMode.Short)

        assertEquals("I am going home to eat. Do you want to come?", result)
    }

    @Test
    fun `does not shorten a message with negation`() {
        val message = "I do not need help"

        assertEquals(message, shortener.compress(message, CompressionMode.Short))
    }

    @Test
    fun `safe shortening removes a greeting without changing intention`() {
        assertEquals(
            "I want to go eat food",
            shortener.compress("hello I want to go eat food", CompressionMode.Short)
        )
    }

    @Test
    fun `safe shortening preserves filler words when they are part of the sentence`() {
        assertEquals(
            "I actually need help",
            shortener.compress("I actually need help", CompressionMode.Short)
        )
    }
}

