package com.aikansh.guide

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import org.junit.Rule
import org.junit.Test

class GuideAccessibilityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun listenSurfaceExposesSemanticActionsAndTypedFallback() {
        composeRule.onNodeWithText("LISTEN").assertHasClickAction().performClick()

        composeRule
            .onNode(
                hasContentDescription(
                    "Communication surface. Double tap to start or stop listening. " +
                        "Triple tap to play Morse vibration. " +
                        "Use the Clear Transcript accessibility action to erase this message."
                )
            )
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.CustomActions))

        composeRule
            .onNodeWithContentDescription("Type a message. Press the keyboard Done action to use it.")
            .assertIsDisplayed()

        composeRule
            .onNodeWithContentDescription(
                "Edit the short message. Press the keyboard Done action or use the Save edited short message accessibility action to review it."
            )
            .assertIsDisplayed()
    }
}

