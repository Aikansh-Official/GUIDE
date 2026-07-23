package com.aikansh.guide.communication

import android.speech.SpeechRecognizer
import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechRecognitionErrorMapperTest {
    @Test
    fun `server disconnect has a clear recovery message`() {
        assertEquals(
            "Speech service restarted. Double tap to try again.",
            SpeechRecognitionErrorMapper.messageFor(SpeechRecognizer.ERROR_SERVER_DISCONNECTED)
        )
    }
}
