package com.aikansh.guide.communication

import android.speech.SpeechRecognizer

/** Converts Android framework errors into messages suitable for an app user. */
object SpeechRecognitionErrorMapper {
    fun messageFor(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Microphone is unavailable. Double tap to try again."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
        SpeechRecognizer.ERROR_NO_MATCH,
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "I did not hear speech. Double tap to try again."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service is busy. Please try again."
        SpeechRecognizer.ERROR_SERVER_DISCONNECTED -> "Speech service restarted. Double tap to try again."
        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "The selected speech language is unavailable on this device."
        else -> "Speech recognition could not start. Double tap to try again."
    }
}
