package com.aikansh.guide.communication

import org.junit.Assert.assertEquals
import org.junit.Test

class CommunicationViewModelTest {
    @Test
    fun `short mode requires confirmation when padding is removed`() {
        val viewModel = CommunicationViewModel()

        viewModel.receiveTranscript("hello I need help", CompressionMode.Short)

        assertEquals(CommunicationPhase.AwaitingConfirmation, viewModel.state.value.phase)
        assertEquals("I need help", viewModel.state.value.shortMessage)
    }

    @Test
    fun `exact mode is immediately ready when normalized text is unchanged`() {
        val viewModel = CommunicationViewModel()

        viewModel.receiveTranscript("I need help", CompressionMode.Exact)

        assertEquals(CommunicationPhase.ReadyToPlay, viewModel.state.value.phase)
        assertEquals(MorseCodeConverter.encode("I need help"), viewModel.state.value.morseMessage)
    }

    @Test
    fun `low confidence speech is exposed as review-required state`() {
        val viewModel = CommunicationViewModel()

        viewModel.receiveTranscript("I need help", CompressionMode.Exact, speechConfidence = 0.2f)

        assertEquals(CommunicationPhase.AwaitingConfirmation, viewModel.state.value.phase)
        assertEquals(true, viewModel.state.value.confidenceWarning.isNotBlank())
    }

    @Test
    fun `editing a suggested message updates Morse and returns to review`() {
        val viewModel = CommunicationViewModel()

        viewModel.receiveTranscript("hello I need help", CompressionMode.Short)
        viewModel.updateShortMessage("Call Aikansh")

        assertEquals(CommunicationPhase.AwaitingConfirmation, viewModel.state.value.phase)
        assertEquals("Call Aikansh", viewModel.state.value.shortMessage)
        assertEquals(
            MorseCodeConverter.encode("Call Aikansh"),
            viewModel.state.value.morseMessage
        )
    }
}

