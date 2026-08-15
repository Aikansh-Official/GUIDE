package com.aikansh.guide.emergency

import android.content.Context
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri

enum class EmergencyActionResult {
    Launched,
    InvalidNumber,
    NoCompatibleApp
}

object EmergencyActions {
    fun openDialer(context: Context, phoneNumber: String): EmergencyActionResult {
        return launch(context, phoneNumber) { number ->
            Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
        }
    }

    fun composeSms(
        context: Context,
        phoneNumber: String,
        message: String
    ): EmergencyActionResult {
        return launch(context, phoneNumber) { number ->
            Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null)).apply {
                putExtra("sms_body", message)
            }
        }
    }

    fun isValidPhoneNumber(phoneNumber: String): Boolean {
        return PhoneNumberValidator.isValid(phoneNumber)
    }

    private fun launch(
        context: Context,
        phoneNumber: String,
        createIntent: (String) -> Intent
    ): EmergencyActionResult {
        if (!isValidPhoneNumber(phoneNumber)) return EmergencyActionResult.InvalidNumber

        val intent = createIntent(phoneNumber)
        if (intent.resolveActivity(context.packageManager) == null) {
            return EmergencyActionResult.NoCompatibleApp
        }

        return try {
            context.startActivity(intent)
            EmergencyActionResult.Launched
        } catch (_: ActivityNotFoundException) {
            EmergencyActionResult.NoCompatibleApp
        } catch (_: SecurityException) {
            EmergencyActionResult.NoCompatibleApp
        }
    }
}

