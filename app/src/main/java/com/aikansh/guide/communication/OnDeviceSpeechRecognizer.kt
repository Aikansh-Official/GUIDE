package com.aikansh.guide.communication

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

data class SpeechRecognitionResult(
    val text: String,
    val confidence: Float?
)

class OnDeviceSpeechRecognizer(private val context: Context) {
    private var recognizer: SpeechRecognizer? = null
    // SpeechRecognizer callbacks are asynchronous. This token makes a callback
    // from an older capture harmless after the user stops or starts again.
    private var sessionToken = 0

    fun start(
        onPartialResult: (String) -> Unit,
        onFinalResult: (SpeechRecognitionResult) -> Unit,
        onError: (String) -> Unit
    ) {
        destroy()
        val currentSession = ++sessionToken
        var receivedFinalResult = false

        fun isCurrentSession(): Boolean = currentSession == sessionToken

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            onError("Offline speech recognition requires Android 12 or newer.")
            return
        }
        if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
            onError("No on-device speech recognizer is installed on this device.")
            return
        }

        recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit

                override fun onPartialResults(partialResults: Bundle?) {
                    if (isCurrentSession()) onPartialResult(bestResult(partialResults))
                }

                override fun onResults(results: Bundle?) {
                    if (!isCurrentSession()) return
                    val result = bestResult(results)
                    if (result.isNotBlank()) {
                        receivedFinalResult = true
                        onFinalResult(
                            SpeechRecognitionResult(
                                text = result,
                                confidence = results
                                    ?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                                    ?.firstOrNull()
                                    ?.takeIf { it >= 0f }
                            )
                        )
                    } else {
                        onError(SpeechRecognitionErrorMapper.messageFor(SpeechRecognizer.ERROR_NO_MATCH))
                    }
                }

                override fun onError(error: Int) {
                    if (!isCurrentSession()) return
                    // Some devices disconnect their recognition service immediately after
                    // returning a valid result. The result is still usable, so do not replace it
                    // with a failure message.
                    if (!receivedFinalResult) {
                        onError(SpeechRecognitionErrorMapper.messageFor(error))
                    }
                }
            })
            startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            })
        }
    }

    fun stop() {
        sessionToken++
        recognizer?.stopListening()
    }

    fun destroy() {
        sessionToken++
        recognizer?.destroy()
        recognizer = null
    }

    private fun bestResult(results: Bundle?): String = results
        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        ?.firstOrNull()
        .orEmpty()
}

