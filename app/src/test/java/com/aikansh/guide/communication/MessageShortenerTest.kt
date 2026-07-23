package com.aikansh.guide.communication

import org.junit.Assert.assertEquals
import org.junit.Test

class MessageShortenerTest {
    private val shortener = MessageShortener()

    @Test
    fun `shortens casual invitation without losing the invitation`() {
        val result = shortener.shorten("I am going home to eat. Do you want to come?")

        assertEquals("Going home to eat. Want to come?", result)
    }

    @Test
    fun `does not shorten a message with negation`() {
        val message = "I do not need help"

        assertEquals(message, shortener.shorten(message))
    }

    @Test
    fun `shortens a simple first person intention`() {
        assertEquals("I go eat food", shortener.shorten("hello I want to go eat food"))
    }
}
