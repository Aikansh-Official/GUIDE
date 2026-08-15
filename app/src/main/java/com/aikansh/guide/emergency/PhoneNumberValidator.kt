package com.aikansh.guide.emergency

object PhoneNumberValidator {
    fun isValid(phoneNumber: String): Boolean {
        val normalized = phoneNumber.trim()
        if (normalized.count { it.isDigit() } < 3) return false
        if (!normalized.all { it.isDigit() || it in setOf('+', ' ', '-', '(', ')') }) return false

        val plusCount = normalized.count { it == '+' }
        return plusCount <= 1 && (plusCount == 0 || normalized.startsWith('+'))
    }
}

