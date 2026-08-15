package com.aikansh.guide.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aikansh.guide.communication.MorseHapticPlayer
import com.aikansh.guide.communication.CompressionMode

@Composable
fun GuideSettingsScreen(
    themeMode: GuideThemeMode,
    onThemeChanged: (GuideThemeMode) -> Unit
) {
    val context = LocalContext.current
    val settings = remember { HapticSettingsStore(context.applicationContext) }
    val messageModeStore = remember { MessageModeStore(context.applicationContext) }
    val player = remember { MorseHapticPlayer(context.applicationContext) }
    var unitMillis by rememberSaveable { mutableFloatStateOf(settings.unitMillis.toFloat()) }
    var compressionMode by rememberSaveable { mutableStateOf(messageModeStore.mode) }

    DisposableEffect(Unit) {
        onDispose { player.stop() }
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SETTINGS",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp
        )
        HorizontalDivider(thickness = 3.dp)
        Text("MORSE SPEED", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text("One dot lasts ${unitMillis.toLong()} ms. A dash lasts three times longer.")
        Slider(
            value = unitMillis,
            onValueChange = {
                unitMillis = it
                settings.unitMillis = it.toLong()
            },
            valueRange = 60f..240f,
            steps = 5,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { player.play("E", unitMillis.toLong()) },
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = RectangleShape
        ) {
            Text("TEST DOT", fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Calibrate until one short vibration is comfortable and easy to distinguish.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text("MESSAGE MODE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text("Exact keeps every word. Safe Short removes only conversational padding.")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CompressionMode.entries.forEach { mode ->
                Button(
                    onClick = {
                        compressionMode = mode
                        messageModeStore.mode = mode
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RectangleShape,
                    enabled = compressionMode != mode
                ) {
                    Text(
                        text = if (compressionMode == mode) "USING ${mode.displayName}" else mode.displayName,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Text("PRIVACY", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text(
            "GUIDE requests Android's on-device speech recognizer when available. " +
                "Transcripts stay in memory, are not uploaded by GUIDE, and can be cleared from Listen. " +
                "If on-device speech is unavailable, use the typed message field."
        )
        Text("DISPLAY", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text("Choose a pure black or pure white GUIDE surface.")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GuideThemeMode.entries.forEach { mode ->
                Button(
                    onClick = { onThemeChanged(mode) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RectangleShape,
                    enabled = themeMode != mode
                ) {
                    Text(
                        text = if (themeMode == mode) "USING ${mode.name.uppercase()}" else mode.name.uppercase(),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

