package com.aikansh.guide

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aikansh.guide.ui.theme.GUIDETheme
import com.aikansh.guide.communication.MessageShortener
import com.aikansh.guide.communication.MorseCodeConverter
import com.aikansh.guide.communication.MorseHapticPlayer
import com.aikansh.guide.communication.OnDeviceSpeechRecognizer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val HomeRoute = "home"
private const val ListenRoute = "listen"

private enum class MicrophoneAccess {
    NotRequested,
    Granted,
    Denied
}

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GUIDETheme(darkTheme = false) {
                GuideApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuideApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isListeningRoute = backStackEntry?.destination?.route == ListenRoute

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = if (isListeningRoute) ({}) else ({
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "GUIDE",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        letterSpacing = 4.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }),
        bottomBar = if (isListeningRoute) ({}) else ({ GuideBottomBar() }),
        floatingActionButton = if (isListeningRoute) ({}) else ({
            FloatingActionButton(
                onClick = { },
                shape = RectangleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text(text = "SOS", fontWeight = FontWeight.Bold)
            }
        })
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(HomeRoute) {
                GuideHomeScreen(onListen = { navController.navigate(ListenRoute) })
            }
            composable(ListenRoute) {
                ListeningScreen()
            }
        }
    }
}

@Composable
private fun GuideHomeScreen(
    modifier: Modifier = Modifier,
    onListen: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HorizontalDivider(thickness = 3.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GuideDashboardTile(
                label = "LISTEN",
                symbol = ")))",
                modifier = Modifier.weight(1f),
                onClick = onListen
            )
            GuideDashboardTile(
                label = "LEARN",
                symbol = "A  .-",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GuideDashboardTile(
                label = "EMERGENCY",
                symbol = "SOS",
                modifier = Modifier.weight(1f)
            )
            GuideDashboardTile(
                label = "SETTINGS",
                symbol = "•••",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GuideDashboardTile(
    label: String,
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = { }
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(190.dp),
        shape = RectangleShape,
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.onBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = symbol,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                modifier = Modifier.padding(top = 20.dp),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ListeningScreen() {
    val context = LocalContext.current
    val shortener = remember { MessageShortener() }
    val speechRecognizer = remember { OnDeviceSpeechRecognizer(context.applicationContext) }
    val hapticPlayer = remember { MorseHapticPlayer(context.applicationContext) }
    var microphoneAccess by remember {
        mutableStateOf(
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                MicrophoneAccess.Granted
            } else {
                MicrophoneAccess.NotRequested
            }
        )
    }
    var partialTranscript by remember { mutableStateOf("") }
    var originalTranscript by remember { mutableStateOf("") }
    var shortenedTranscript by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val gestureScope = rememberCoroutineScope()
    var tapCount by remember { mutableStateOf(0) }
    var pendingTapJob by remember { mutableStateOf<Job?>(null) }

    val microphonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        microphoneAccess = if (granted) MicrophoneAccess.Granted else MicrophoneAccess.Denied
    }

    val startOrStopListening = {
        when {
            microphoneAccess != MicrophoneAccess.Granted -> {
                microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
            isListening -> {
                speechRecognizer.stop()
                isListening = false
            }
            else -> {
                errorMessage = ""
                partialTranscript = ""
                isListening = true
                speechRecognizer.start(
                    onPartialResult = { partialTranscript = it },
                    onFinalResult = {
                        isListening = false
                        errorMessage = ""
                        originalTranscript = it
                        shortenedTranscript = shortener.shorten(it)
                    },
                    onError = {
                        isListening = false
                        errorMessage = it
                    }
                )
            }
        }
    }
    val playOrStopMorse = {
        when {
            isPlaying -> {
                hapticPlayer.stop()
                isPlaying = false
            }
            shortenedTranscript.isNotBlank() -> {
                hapticPlayer.play(shortenedTranscript)
                isPlaying = true
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer.destroy()
            hapticPlayer.stop()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "Communication surface. Double tap to start or stop listening. Triple tap to play or stop Morse vibration."
                customActions = listOf(
                    CustomAccessibilityAction("Start or stop listening") { startOrStopListening(); true },
                    CustomAccessibilityAction("Play or stop Morse vibration") { playOrStopMorse(); true }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        tapCount += 1
                        pendingTapJob?.cancel()
                        pendingTapJob = gestureScope.launch {
                            delay(350)
                            when (tapCount) {
                                2 -> startOrStopListening()
                                3 -> playOrStopMorse()
                            }
                            tapCount = 0
                        }
                    }
                )
            }
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = if (isListening) "LISTENING" else "LISTEN",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            letterSpacing = 3.sp
        )
        HorizontalDivider(thickness = 3.dp)
        TranscriptRegion(
            label = "FULL MESSAGE",
            message = when {
                isListening -> partialTranscript.ifBlank { "Listening..." }
                originalTranscript.isNotBlank() -> originalTranscript
                microphoneAccess == MicrophoneAccess.Denied -> "Microphone permission denied. Double tap and allow it in Settings."
                else -> "Double tap anywhere to listen."
            }
        )
        TranscriptRegion(
            label = "SHORT MESSAGE",
            message = shortenedTranscript.ifBlank { "The shortened message will appear here." }
        )
        TranscriptRegion(
            label = "MORSE CODE",
            message = shortenedTranscript
                .takeIf { it.isNotBlank() }
                ?.let(MorseCodeConverter::encode)
                ?: "Morse code will appear here."
        )
        if (errorMessage.isNotBlank()) {
            Text(text = errorMessage, fontFamily = FontFamily.Monospace)
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TranscriptRegion(label: String, message: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text(text = message, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
private fun GuideBottomBar() {
    NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = { Text("H") },
            label = { Text("HOME") },
            colors = guideNavigationColors()
        )
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = { Text("L") },
            label = { Text("LEARN") },
            colors = guideNavigationColors()
        )
        NavigationBarItem(
            selected = false,
            onClick = { },
            icon = { Text("S") },
            label = { Text("SETTINGS") },
            colors = guideNavigationColors()
        )
    }
}

@Composable
private fun guideNavigationColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
    selectedTextColor = MaterialTheme.colorScheme.onPrimary,
    indicatorColor = MaterialTheme.colorScheme.primary,
    unselectedIconColor = MaterialTheme.colorScheme.onBackground,
    unselectedTextColor = MaterialTheme.colorScheme.onBackground
)

@Preview(showBackground = true)
@Composable
private fun GuideAppPreview() {
    GUIDETheme(darkTheme = false) {
        GuideApp()
    }
}
