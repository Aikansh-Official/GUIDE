package com.aikansh.guide.emergency

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumberValidatorTest {
    @Test
    fun `accepts formatted phone numbers and rejects text`() {
        assertTrue(PhoneNumberValidator.isValid("+91 (98765) 43210"))
        assertFalse(PhoneNumberValidator.isValid("help123"))
        assertFalse(PhoneNumberValidator.isValid("12"))
    }

    @Test
    fun `rejects malformed plus signs`() {
        assertFalse(PhoneNumberValidator.isValid("++123"))
        assertFalse(PhoneNumberValidator.isValid("12+34"))
    }
}

