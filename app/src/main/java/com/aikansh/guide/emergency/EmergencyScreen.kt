package com.aikansh.guide.emergency

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.aikansh.guide.communication.HapticCue
import com.aikansh.guide.communication.MorseHapticPlayer

@Composable
fun EmergencyScreen() {
    val context = LocalContext.current
    val contactStore = remember { EmergencyContactStore(context.applicationContext) }
    val hapticPlayer = remember { MorseHapticPlayer(context.applicationContext) }
    var phoneNumber by rememberSaveable { mutableStateOf(contactStore.phoneNumber) }
    var emergencyMessage by rememberSaveable { mutableStateOf(contactStore.message) }
    var statusMessage by rememberSaveable { mutableStateOf("") }
    var pendingAction by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { hapticPlayer.stop() }
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "EMERGENCY",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp
        )
        HorizontalDivider(thickness = 3.dp)
        Text("GUIDE opens your phone or messaging app. You confirm the call or message there.")

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = {
                phoneNumber = it
                contactStore.save(it, emergencyMessage)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("EMERGENCY CONTACT NUMBER") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        OutlinedTextField(
            value = emergencyMessage,
            onValueChange = {
                emergencyMessage = it
                contactStore.save(phoneNumber, it)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("SOS MESSAGE") },
            minLines = 3
        )
        OutlinedButton(
            onClick = { confirmClear = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape
        ) {
            Text("CLEAR SAVED CONTACT")
        }

        Button(
            onClick = {
                when {
                    !EmergencyActions.isValidPhoneNumber(phoneNumber) -> {
                        statusMessage = "Enter a valid emergency contact number first."
                    }
                    else -> pendingAction = "dialer"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text("OPEN DIALER", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = {
                when {
                    !EmergencyActions.isValidPhoneNumber(phoneNumber) -> {
                        statusMessage = "Enter a valid emergency contact number first."
                    }
                    emergencyMessage.isBlank() -> {
                        statusMessage = "Enter an SOS message first."
                    }
                    else -> pendingAction = "sms"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            shape = RectangleShape
        ) {
            Text("OPEN SOS MESSAGE", fontWeight = FontWeight.Bold)
        }

        if (statusMessage.isNotBlank()) {
            Text(
                text = statusMessage,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    pendingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = { Text("CONFIRM EMERGENCY ACTION") },
            text = {
                Text(
                    if (action == "dialer") {
                        "Open the dialer for $phoneNumber? You will still confirm the call there."
                    } else {
                        "Open an SOS message for $phoneNumber? You will still confirm sending it there."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val result =
                            if (action == "dialer") {
                                EmergencyActions.openDialer(context, phoneNumber)
                            } else {
                                EmergencyActions.composeSms(context, phoneNumber, emergencyMessage)
                            }
                        if (result == EmergencyActionResult.Launched) {
                            hapticPlayer.cue(HapticCue.Emergency)
                        } else {
                            hapticPlayer.cue(HapticCue.Error)
                        }
                        statusMessage = statusFor(result)
                        pendingAction = null
                    }
                ) {
                    Text("CONTINUE")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) {
                    Text("CANCEL")
                }
            }
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("CLEAR SAVED CONTACT?") },
            text = { Text("This removes the stored emergency number and message from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        contactStore.clear()
                        phoneNumber = ""
                        emergencyMessage = contactStore.message
                        statusMessage = "Saved emergency contact cleared."
                        confirmClear = false
                    }
                ) {
                    Text("CLEAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

private fun statusFor(result: EmergencyActionResult): String = when (result) {
    EmergencyActionResult.Launched -> "Your phone's app is open. Confirm the action there."
    EmergencyActionResult.InvalidNumber -> "Enter a valid emergency contact number first."
    EmergencyActionResult.NoCompatibleApp -> "No phone or SMS app is available on this device."
}

