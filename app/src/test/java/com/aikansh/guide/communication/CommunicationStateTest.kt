package com.aikansh.guide.communication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class CommunicationStateTest {
    @Test
    fun `changed suggestion waits for confirmation before playback`() {
        val review = CommunicationStateReducer.receiveTranscript(
            state = CommunicationState(),
            originalMessage = "Hello I want to go eat food",
            shortMessage = "I go eat food",
            morseMessage = ".. / --"
        )

        assertEquals(CommunicationPhase.AwaitingConfirmation, review.phase)
        assertSame(review, CommunicationStateReducer.beginPlayback(review))
        assertEquals(
            CommunicationPhase.Playing,
            CommunicationStateReducer.beginPlayback(
                CommunicationStateReducer.confirmShortMessage(review)
            ).phase
        )
    }

    @Test
    fun `unchanged message is ready immediately`() {
        val ready = CommunicationStateReducer.receiveTranscript(
            state = CommunicationState(),
            originalMessage = "I need help",
            shortMessage = "I need help",
            morseMessage = ".."
        )

        assertEquals(CommunicationPhase.ReadyToPlay, ready.phase)
    }

    @Test
    fun `low confidence speech requires review even when shortening is unchanged`() {
        val review = CommunicationStateReducer.receiveTranscript(
            state = CommunicationState(),
            originalMessage = "I need help",
            shortMessage = "I need help",
            morseMessage = "..",
            speechConfidence = 0.42f
        )

        assertEquals(CommunicationPhase.AwaitingConfirmation, review.phase)
        assertEquals(
            "Speech recognition confidence is low. Review the full message before playing Morse.",
            review.confidenceWarning
        )
        assertEquals(CommunicationPhase.ReadyToPlay, CommunicationStateReducer.confirmShortMessage(review).phase)
    }

    @Test
    fun `editing the short message recalculates Morse and requires confirmation`() {
        val ready = CommunicationState(
            phase = CommunicationPhase.ReadyToPlay,
            originalMessage = "I need help",
            shortMessage = "I need help",
            morseMessage = MorseCodeConverter.encode("I need help")
        )

        val edited = CommunicationStateReducer.updateShortMessage(ready, "Call Aikansh")

        assertEquals(CommunicationPhase.AwaitingConfirmation, edited.phase)
        assertEquals("Call Aikansh", edited.shortMessage)
        assertEquals(MorseCodeConverter.encode("Call Aikansh"), edited.morseMessage)
        assertEquals(CommunicationPhase.ReadyToPlay, CommunicationStateReducer.confirmShortMessage(edited).phase)
    }

    @Test
    fun `blank edited short message cannot be confirmed`() {
        val ready = CommunicationState(
            phase = CommunicationPhase.ReadyToPlay,
            originalMessage = "I need help",
            shortMessage = "I need help",
            morseMessage = MorseCodeConverter.encode("I need help")
        )

        val edited = CommunicationStateReducer.updateShortMessage(ready, " ")

        assertEquals(CommunicationPhase.AwaitingConfirmation, edited.phase)
        assertEquals("Short message cannot be empty. Enter a message before confirming.", edited.errorMessage)
        assertEquals(CommunicationPhase.AwaitingConfirmation, CommunicationStateReducer.confirmShortMessage(edited).phase)
    }

    @Test
    fun `leaving the screen stops active listening without deleting the transcript`() {
        val listening = CommunicationStateReducer.receivePartial(
            CommunicationStateReducer.beginListening(CommunicationState()),
            "hello"
        )

        val stopped = CommunicationStateReducer.leaveActiveInteraction(listening)

        assertEquals(CommunicationPhase.Idle, stopped.phase)
        assertEquals("", stopped.partialMessage)
    }

    @Test
    fun `blank transcript cannot become playable`() {
        val state = CommunicationStateReducer.receiveTranscript(
            state = CommunicationState(),
            originalMessage = " ",
            shortMessage = "",
            morseMessage = ""
        )

        assertEquals(CommunicationPhase.Error, state.phase)
        assertEquals("No message was captured. Try again or type a message.", state.errorMessage)
    }

    @Test
    fun `whitespace-only normalization does not require confirmation`() {
        val state = CommunicationStateReducer.receiveTranscript(
            state = CommunicationState(),
            originalMessage = "I   need help",
            shortMessage = "I need help",
            morseMessage = ".."
        )

        assertEquals(CommunicationPhase.ReadyToPlay, state.phase)
    }

    @Test
    fun `playback can pause resume and stop without losing the reviewed message`() {
        val ready = CommunicationState(
            phase = CommunicationPhase.ReadyToPlay,
            originalMessage = "A longer message",
            shortMessage = "A longer message",
            morseMessage = ".-"
        )

        val playing = CommunicationStateReducer.beginPlayback(ready, chunkCount = 3)
        assertEquals(CommunicationPhase.Playing, playing.phase)
        assertEquals(3, playing.playbackChunkCount)

        val advanced = CommunicationStateReducer.advancePlaybackChunk(playing)
        assertEquals(1, advanced.playbackChunkIndex)
        val paused = CommunicationStateReducer.pausePlayback(advanced)
        assertEquals(CommunicationPhase.Paused, paused.phase)
        val resumed = CommunicationStateReducer.resumePlayback(paused)
        assertEquals(CommunicationPhase.Playing, resumed.phase)

        val stopped = CommunicationStateReducer.stopPlayback(resumed)
        assertEquals(CommunicationPhase.ReadyToPlay, stopped.phase)
        assertEquals("A longer message", stopped.shortMessage)
        assertEquals(0, stopped.playbackChunkCount)
    }
}

