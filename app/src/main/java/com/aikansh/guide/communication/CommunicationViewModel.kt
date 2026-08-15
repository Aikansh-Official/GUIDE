package com.aikansh.guide.communication

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CommunicationViewModel : ViewModel() {
    private val _state = MutableStateFlow(CommunicationState())
    private val shortener = MessageShortener()
    val state: StateFlow<CommunicationState> = _state.asStateFlow()

    fun beginListening() {
        _state.value = CommunicationStateReducer.beginListening(_state.value)
    }

    fun stopListening() {
        _state.value = _state.value.copy(
            phase = CommunicationPhase.Idle,
            partialMessage = ""
        )
    }

    fun receivePartial(message: String) {
        _state.value = CommunicationStateReducer.receivePartial(_state.value, message)
    }

    fun receiveTranscript(
        original: String,
        mode: CompressionMode,
        speechConfidence: Float? = null
    ) {
        val suggestion = shortener.compress(original, mode)
        _state.value = CommunicationStateReducer.receiveTranscript(
            state = _state.value,
            originalMessage = original,
            shortMessage = suggestion,
            morseMessage = MorseCodeConverter.encode(suggestion),
            morseWarning = MorseCodeConverter.unsupportedCharacters(suggestion)
                .takeIf { it.isNotEmpty() }
                ?.joinToString { "'$it'" }
                ?.let { "Unsupported characters omitted from Morse: $it" }
                .orEmpty(),
            speechConfidence = speechConfidence
        )
    }

    fun confirmShortMessage() {
        _state.value = CommunicationStateReducer.confirmShortMessage(_state.value)
    }

    fun updateShortMessage(message: String) {
        _state.value = CommunicationStateReducer.updateShortMessage(_state.value, message)
    }

    fun beginPlayback(chunkCount: Int = 1): Boolean {
        val next = CommunicationStateReducer.beginPlayback(_state.value, chunkCount)
        val started = next !== _state.value
        _state.value = next
        return started
    }

    fun pausePlayback() {
        _state.value = CommunicationStateReducer.pausePlayback(_state.value)
    }

    fun resumePlayback() {
        _state.value = CommunicationStateReducer.resumePlayback(_state.value)
    }

    fun advancePlaybackChunk() {
        _state.value = CommunicationStateReducer.advancePlaybackChunk(_state.value)
    }

    fun stopPlayback() {
        _state.value = CommunicationStateReducer.stopPlayback(_state.value)
    }

    fun leaveActiveInteraction() {
        _state.value = CommunicationStateReducer.leaveActiveInteraction(_state.value)
    }

    fun clearTranscript() {
        _state.value = CommunicationState()
    }

    fun fail(message: String) {
        _state.value = CommunicationStateReducer.fail(_state.value, message)
    }
}

