package com.aikansh.guide.communication

enum class CommunicationPhase {
    Idle,
    Listening,
    AwaitingConfirmation,
    ReadyToPlay,
    Playing,
    Paused,
    Error
}

data class CommunicationState(
    val phase: CommunicationPhase = CommunicationPhase.Idle,
    val partialMessage: String = "",
    val originalMessage: String = "",
    val shortMessage: String = "",
    val morseMessage: String = "",
    val morseWarning: String = "",
    val speechConfidence: Float? = null,
    val confidenceWarning: String = "",
    val playbackChunkIndex: Int = 0,
    val playbackChunkCount: Int = 0,
    val errorMessage: String = ""
)

object CommunicationStateReducer {
    const val LOW_CONFIDENCE_THRESHOLD = 0.75f

    fun beginListening(state: CommunicationState): CommunicationState = state.copy(
        phase = CommunicationPhase.Listening,
        partialMessage = "",
        originalMessage = "",
        shortMessage = "",
        morseMessage = "",
        morseWarning = "",
        speechConfidence = null,
        confidenceWarning = "",
        playbackChunkIndex = 0,
        playbackChunkCount = 0,
        errorMessage = ""
    )

    fun receivePartial(
        state: CommunicationState,
        partialMessage: String
    ): CommunicationState = state.copy(
        phase = CommunicationPhase.Listening,
        partialMessage = partialMessage
    )

    fun receiveTranscript(
        state: CommunicationState,
        originalMessage: String,
        shortMessage: String,
        morseMessage: String,
        morseWarning: String = "",
        speechConfidence: Float? = null
    ): CommunicationState {
        if (originalMessage.isBlank() || shortMessage.isBlank()) {
            return state.copy(
                phase = CommunicationPhase.Error,
                partialMessage = "",
                originalMessage = "",
                shortMessage = "",
                morseMessage = "",
                morseWarning = "",
                speechConfidence = speechConfidence,
                confidenceWarning = "",
                errorMessage = "No message was captured. Try again or type a message."
            )
        }
        val confirmed = normalizeForComparison(originalMessage) == normalizeForComparison(shortMessage)
        val lowConfidence = speechConfidence != null && speechConfidence < LOW_CONFIDENCE_THRESHOLD
        return state.copy(
            phase = if (confirmed && !lowConfidence) {
                CommunicationPhase.ReadyToPlay
            } else {
                CommunicationPhase.AwaitingConfirmation
            },
            partialMessage = "",
            originalMessage = originalMessage,
            shortMessage = shortMessage,
            morseMessage = morseMessage,
            morseWarning = morseWarning,
            speechConfidence = speechConfidence,
            confidenceWarning = if (lowConfidence) {
                "Speech recognition confidence is low. Review the full message before playing Morse."
            } else {
                ""
            },
            errorMessage = ""
        )
    }

    fun confirmShortMessage(state: CommunicationState): CommunicationState {
        if (state.originalMessage.isBlank() || state.shortMessage.isBlank()) return state
        return state.copy(phase = CommunicationPhase.ReadyToPlay)
    }

    /**
     * Applies a user-edited short message and deliberately returns to review.
     * The edited text is the source of truth for the next Morse conversion.
     */
    fun updateShortMessage(
        state: CommunicationState,
        shortMessage: String
    ): CommunicationState {
        if (state.originalMessage.isBlank()) return state

        val morseMessage = MorseCodeConverter.encode(shortMessage)
        val unsupported = MorseCodeConverter.unsupportedCharacters(shortMessage)
            .takeIf { it.isNotEmpty() }
            ?.joinToString { "'$it'" }
            ?.let { "Unsupported characters omitted from Morse: $it" }
            .orEmpty()

        return state.copy(
            phase = CommunicationPhase.AwaitingConfirmation,
            shortMessage = shortMessage,
            morseMessage = morseMessage,
            morseWarning = unsupported,
            errorMessage = if (shortMessage.isBlank()) {
                "Short message cannot be empty. Enter a message before confirming."
            } else {
                ""
            }
        )
    }

    fun beginPlayback(
        state: CommunicationState,
        chunkCount: Int = 1
    ): CommunicationState =
        if (state.phase == CommunicationPhase.ReadyToPlay) {
            state.copy(
                phase = CommunicationPhase.Playing,
                playbackChunkIndex = 0,
                playbackChunkCount = chunkCount.coerceAtLeast(1)
            )
        } else {
            state
        }

    fun pausePlayback(state: CommunicationState): CommunicationState =
        if (state.phase == CommunicationPhase.Playing) {
            state.copy(phase = CommunicationPhase.Paused)
        } else {
            state
        }

    fun resumePlayback(state: CommunicationState): CommunicationState =
        if (state.phase == CommunicationPhase.Paused) {
            state.copy(phase = CommunicationPhase.Playing)
        } else {
            state
        }

    fun advancePlaybackChunk(state: CommunicationState): CommunicationState =
        if (state.phase == CommunicationPhase.Playing) {
            state.copy(playbackChunkIndex = state.playbackChunkIndex + 1)
        } else {
            state
        }

    fun stopPlayback(state: CommunicationState): CommunicationState =
        if (state.phase == CommunicationPhase.Playing || state.phase == CommunicationPhase.Paused) {
            state.copy(
                phase = CommunicationPhase.ReadyToPlay,
                playbackChunkIndex = 0,
                playbackChunkCount = 0
            )
        } else {
            state
        }

    fun leaveActiveInteraction(state: CommunicationState): CommunicationState = when (state.phase) {
        CommunicationPhase.Listening -> state.copy(
            phase = CommunicationPhase.Idle,
            partialMessage = ""
        )
        CommunicationPhase.Playing, CommunicationPhase.Paused -> state.copy(
            phase = CommunicationPhase.ReadyToPlay,
            playbackChunkIndex = 0,
            playbackChunkCount = 0
        )
        else -> state
    }

    fun fail(state: CommunicationState, message: String): CommunicationState = state.copy(
        phase = CommunicationPhase.Error,
        errorMessage = message
    )

    private fun normalizeForComparison(message: String): String = message
        .trim()
        .replace(Regex("\\s+"), " ")
}

