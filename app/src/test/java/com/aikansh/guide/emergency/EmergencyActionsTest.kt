package com.aikansh.guide.emergency

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencyActionsTest {
    @Test
    fun `number must have at least three digits`() {
        assertTrue(EmergencyActions.isValidPhoneNumber("+91 98765 43210"))
        assertFalse(EmergencyActions.isValidPhoneNumber("12"))
        assertFalse(EmergencyActions.isValidPhoneNumber("help123"))
    }
}

