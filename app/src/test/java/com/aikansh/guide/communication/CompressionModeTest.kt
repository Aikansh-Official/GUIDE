package com.aikansh.guide.communication

import org.junit.Assert.assertEquals
import org.junit.Test

class CompressionModeTest {
    @Test
    fun `unknown stored mode falls back to safe short`() {
        assertEquals(CompressionMode.Short, CompressionMode.fromStoredName("old-minimal"))
        assertEquals(CompressionMode.Short, CompressionMode.fromStoredName(null))
    }
}

