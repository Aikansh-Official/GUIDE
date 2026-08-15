package com.aikansh.guide

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aikansh.guide.ui.theme.GUIDETheme
import com.aikansh.guide.communication.CommunicationPhase
import com.aikansh.guide.communication.CommunicationViewModel
import com.aikansh.guide.communication.MorseHapticPlayer
import com.aikansh.guide.communication.HapticCue
import com.aikansh.guide.communication.MorsePlaybackPlan
import com.aikansh.guide.communication.MorsePlaybackPlanner
import com.aikansh.guide.communication.OnDeviceSpeechRecognizer
import com.aikansh.guide.emergency.EmergencyScreen
import com.aikansh.guide.learning.MorseLearningScreen
import com.aikansh.guide.settings.GuideSettingsScreen
import com.aikansh.guide.settings.HapticSettingsStore
import com.aikansh.guide.settings.MessageModeStore
import com.aikansh.guide.settings.ThemeSettingsStore
import com.aikansh.guide.settings.GuideThemeMode
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val HomeRoute = "home"
private const val ListenRoute = "listen"
private const val LearnRoute = "learn"
private const val EmergencyRoute = "emergency"
private const val SettingsRoute = "settings"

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
            GuideRoot()
        }
    }
}

@Composable
private fun GuideRoot() {
    val context = LocalContext.current
    val themeStore = remember { ThemeSettingsStore(context.applicationContext) }
    var themeMode by rememberSaveable { mutableStateOf(themeStore.mode) }

    GUIDETheme(darkTheme = themeMode == GuideThemeMode.Black) {
        GuideApp(
            themeMode = themeMode,
            onThemeChanged = { mode ->
                themeMode = mode
                themeStore.mode = mode
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuideApp(
    themeMode: GuideThemeMode = GuideThemeMode.White,
    onThemeChanged: (GuideThemeMode) -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isListeningRoute = backStackEntry?.destination?.route == ListenRoute
    val snackbarHostState = remember { SnackbarHostState() }
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(currentRoute) {
        val routeLabel = when (currentRoute) {
            LearnRoute -> "Learn"
            EmergencyRoute -> "Emergency"
            SettingsRoute -> "Settings"
            ListenRoute -> "Listen"
            else -> null
        }
        if (routeLabel != null && currentRoute != ListenRoute) {
            snackbarHostState.showSnackbar("$routeLabel opened")
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
        bottomBar = if (isListeningRoute) ({}) else ({
            GuideBottomBar(
                selectedRoute = backStackEntry?.destination?.route,
                onHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo(HomeRoute)
                        launchSingleTop = true
                    }
                },
                onLearn = {
                    navController.navigate(LearnRoute) {
                        popUpTo(HomeRoute)
                        launchSingleTop = true
                    }
                },
                onSettings = {
                    navController.navigate(SettingsRoute) {
                        popUpTo(HomeRoute)
                        launchSingleTop = true
                    }
                }
            )
        }),
        floatingActionButton = if (isListeningRoute) ({}) else ({
            FloatingActionButton(
                onClick = { navController.navigate(EmergencyRoute) },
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
                GuideHomeScreen(
                    onListen = { navController.navigate(ListenRoute) },
                    onLearn = { navController.navigate(LearnRoute) },
                    onEmergency = { navController.navigate(EmergencyRoute) },
                    onSettings = { navController.navigate(SettingsRoute) }
                )
            }
            composable(ListenRoute) {
                ListeningScreen(onEmergency = { navController.navigate(EmergencyRoute) })
            }
            composable(LearnRoute) {
                MorseLearningScreen()
            }
            composable(EmergencyRoute) {
                EmergencyScreen()
            }
            composable(SettingsRoute) {
                GuideSettingsScreen(
                    themeMode = themeMode,
                    onThemeChanged = onThemeChanged
                )
            }
        }
    }
}

@Composable
private fun GuideHomeScreen(
    modifier: Modifier = Modifier,
    onListen: () -> Unit,
    onLearn: () -> Unit,
    onEmergency: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HorizontalDivider(thickness = 3.dp)

        Text(
            text = "QUICK GUIDE",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "LISTEN: DOUBLE TAP TO START OR STOP. TRIPLE TAP TO PLAY, PAUSE, OR RESUME MORSE. TALKBACK CUSTOM ACTIONS ARE AVAILABLE.",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodyMedium
        )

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
                modifier = Modifier.weight(1f),
                onClick = onLearn
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GuideDashboardTile(
                label = "EMERGENCY",
                symbol = "SOS",
                modifier = Modifier.weight(1f),
                onClick = onEmergency
            )
            GuideDashboardTile(
                label = "SETTINGS",
                symbol = "•••",
                modifier = Modifier.weight(1f),
                onClick = onSettings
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
                modifier = Modifier.clearAndSetSemantics { },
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
private fun ListeningScreen(onEmergency: () -> Unit) {
    val context = LocalContext.current
    val messageModeStore = remember { MessageModeStore(context.applicationContext) }
    val compressionMode = messageModeStore.mode
    val hapticSettings = remember { HapticSettingsStore(context.applicationContext) }
    val hapticUnitMillis = hapticSettings.unitMillis
    var typedMessage by rememberSaveable { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current
    val communicationViewModel: CommunicationViewModel = viewModel()
    val communicationState by communicationViewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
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
    var editableShortMessage by rememberSaveable { mutableStateOf("") }
    val gestureScope = rememberCoroutineScope()
    var tapCount by remember { mutableStateOf(0) }
    var pendingTapJob by remember { mutableStateOf<Job?>(null) }
    var playbackJob by remember { mutableStateOf<Job?>(null) }
    var activePlaybackPlan by remember { mutableStateOf<MorsePlaybackPlan?>(null) }
    var playbackChunkIndex by remember { mutableStateOf(0) }

    val microphonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        microphoneAccess = if (granted) MicrophoneAccess.Granted else MicrophoneAccess.Denied
    }
    val openMicrophoneSettings = {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
        )
    }

    fun stopMorsePlayback() {
        playbackJob?.cancel()
        playbackJob = null
        hapticPlayer.stop()
        activePlaybackPlan = null
        playbackChunkIndex = 0
        communicationViewModel.stopPlayback()
    }

    fun startPlaybackChunk(plan: MorsePlaybackPlan, index: Int) {
        val chunk = plan.chunks.getOrNull(index) ?: run {
            stopMorsePlayback()
            communicationViewModel.fail("Playback chunk is unavailable. Start Morse again.")
            return
        }
        playbackChunkIndex = index
        if (!hapticPlayer.play(chunk.text, plan.unitMillis)) {
            activePlaybackPlan = null
            hapticPlayer.stop()
            communicationViewModel.fail("Vibration could not start on this device.")
            return
        }

        playbackJob?.cancel()
        playbackJob = gestureScope.launch {
            delay(chunk.durationMillis)
            if (communicationViewModel.state.value.phase != CommunicationPhase.Playing) return@launch
            if (playbackChunkIndex != index) return@launch

            if (index + 1 < plan.chunks.size) {
                communicationViewModel.advancePlaybackChunk()
                startPlaybackChunk(plan, index + 1)
            } else {
                hapticPlayer.stop()
                hapticPlayer.cue(HapticCue.Complete, plan.unitMillis)
                activePlaybackPlan = null
                playbackChunkIndex = 0
                communicationViewModel.stopPlayback()
            }
        }
    }

    val startOrStopListening = {
        when {
            communicationState.phase == CommunicationPhase.Listening -> {
                speechRecognizer.stop()
                speechRecognizer.destroy()
                communicationViewModel.stopListening()
            }
            communicationState.phase == CommunicationPhase.AwaitingConfirmation -> {
                communicationViewModel.confirmShortMessage()
            }
            communicationState.phase == CommunicationPhase.Playing ||
                communicationState.phase == CommunicationPhase.Paused -> {
                stopMorsePlayback()
            }
            microphoneAccess == MicrophoneAccess.Denied -> {
                openMicrophoneSettings()
            }
            microphoneAccess == MicrophoneAccess.NotRequested -> {
                microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
            else -> {
                stopMorsePlayback()
                communicationViewModel.beginListening()
                hapticPlayer.cue(HapticCue.Start, hapticUnitMillis)
                speechRecognizer.start(
                    onPartialResult = { communicationViewModel.receivePartial(it) },
                    onFinalResult = { result ->
                        speechRecognizer.destroy()
                        hapticPlayer.cue(HapticCue.Complete, hapticUnitMillis)
                        communicationViewModel.receiveTranscript(
                            original = result.text,
                            mode = compressionMode,
                            speechConfidence = result.confidence
                        )
                    },
                    onError = {
                        speechRecognizer.destroy()
                        hapticPlayer.cue(HapticCue.Error, hapticUnitMillis)
                        communicationViewModel.fail(it)
                    }
                )
            }
        }
    }
    val playPauseResumeMorse = {
        when {
            communicationState.phase == CommunicationPhase.Playing -> {
                playbackJob?.cancel()
                hapticPlayer.stop()
                hapticPlayer.cue(HapticCue.Pause, hapticUnitMillis)
                communicationViewModel.pausePlayback()
            }
            communicationState.phase == CommunicationPhase.Paused -> {
                val plan = activePlaybackPlan
                if (plan == null) {
                    communicationViewModel.fail("Playback state was lost. Start Morse again.")
                } else {
                    communicationViewModel.resumePlayback()
                    hapticPlayer.cue(HapticCue.Resume, hapticUnitMillis)
                    startPlaybackChunk(plan, playbackChunkIndex)
                }
            }
            communicationState.phase == CommunicationPhase.ReadyToPlay -> {
                val plan = MorsePlaybackPlanner.create(communicationState.shortMessage, hapticUnitMillis)
                if (plan.chunks.isEmpty() && plan.durationMillis <= MorsePlaybackPlanner.MAX_DURATION_MILLIS) {
                    hapticPlayer.cue(HapticCue.Error, hapticUnitMillis)
                    communicationViewModel.fail("There is no supported Morse content to play.")
                } else if (!plan.isWithinSafetyLimit) {
                    hapticPlayer.cue(HapticCue.Error, hapticUnitMillis)
                    communicationViewModel.fail("Message is too long to play safely. Use a shorter message.")
                } else if (!hapticPlayer.canVibrate()) {
                    communicationViewModel.fail("This device has no usable vibrator.")
                } else if (communicationViewModel.beginPlayback(plan.chunks.size)) {
                    activePlaybackPlan = plan
                    playbackChunkIndex = 0
                    startPlaybackChunk(plan, 0)
                }
            }
        }
    }
    val submitTypedMessage = {
        val message = typedMessage.trim()
        if (message.isNotBlank()) {
            if (communicationState.phase == CommunicationPhase.Listening) {
                speechRecognizer.stop()
                speechRecognizer.destroy()
                communicationViewModel.stopListening()
            } else if (communicationState.phase == CommunicationPhase.Playing ||
                communicationState.phase == CommunicationPhase.Paused
            ) {
                stopMorsePlayback()
            }
            communicationViewModel.receiveTranscript(message, compressionMode)
            typedMessage = ""
            keyboardController?.hide()
        }
    }
    LaunchedEffect(communicationState.originalMessage) {
        editableShortMessage = communicationState.shortMessage
    }
    val submitEditedShortMessage = {
        if (communicationState.phase == CommunicationPhase.Playing ||
            communicationState.phase == CommunicationPhase.Paused
        ) {
            stopMorsePlayback()
        }
        communicationViewModel.updateShortMessage(editableShortMessage.trim())
        keyboardController?.hide()
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer.stop()
            speechRecognizer.destroy()
            stopMorsePlayback()
            communicationViewModel.leaveActiveInteraction()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        microphoneAccess = MicrophoneAccess.Granted
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    speechRecognizer.stop()
                    speechRecognizer.destroy()
                    stopMorsePlayback()
                    communicationViewModel.leaveActiveInteraction()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                val reviewInstruction = if (communicationState.confidenceWarning.isNotBlank()) {
                    " Low-confidence speech must be reviewed before Morse."
                } else {
                    ""
                }
                val morseInstruction = when (communicationState.phase) {
                    CommunicationPhase.Playing -> "Triple tap to pause Morse vibration."
                    CommunicationPhase.Paused -> "Triple tap to resume Morse vibration."
                    else -> "Triple tap to play Morse vibration."
                }
                val chunkInstruction = if (
                    communicationState.phase == CommunicationPhase.Playing ||
                    communicationState.phase == CommunicationPhase.Paused
                ) {
                    " Morse chunk ${communicationState.playbackChunkIndex + 1} of ${communicationState.playbackChunkCount}."
                } else {
                    ""
                }
                contentDescription = if (communicationState.phase == CommunicationPhase.AwaitingConfirmation) {
                    "Communication surface. Double tap to confirm the short message. $morseInstruction Use the Clear Transcript accessibility action to erase this message."
                } else {
                    "Communication surface. Double tap to start or stop listening. $morseInstruction Use the Clear Transcript accessibility action to erase this message."
                } + chunkInstruction + reviewInstruction
                customActions = listOf(
                    CustomAccessibilityAction(
                        when {
                            communicationState.phase == CommunicationPhase.AwaitingConfirmation -> "Confirm short message"
                            communicationState.phase == CommunicationPhase.Playing ||
                                communicationState.phase == CommunicationPhase.Paused -> "Stop Morse playback"
                            else -> "Start or stop listening"
                        }
                    ) { startOrStopListening(); true },
                    CustomAccessibilityAction(
                        when (communicationState.phase) {
                            CommunicationPhase.Playing -> "Pause Morse vibration"
                            CommunicationPhase.Paused -> "Resume Morse vibration"
                            else -> "Play Morse vibration"
                        }
                    ) { playPauseResumeMorse(); true },
                    CustomAccessibilityAction("Stop Morse vibration") { stopMorsePlayback(); true },
                    CustomAccessibilityAction("Open emergency actions") { onEmergency(); true },
                    CustomAccessibilityAction("Open microphone settings") {
                        openMicrophoneSettings()
                        true
                    },
                    CustomAccessibilityAction("Clear transcript") {
                        speechRecognizer.stop()
                        speechRecognizer.destroy()
                        stopMorsePlayback()
                        pendingTapJob?.cancel()
                        tapCount = 0
                        typedMessage = ""
                        communicationViewModel.clearTranscript()
                        true
                    },
                    CustomAccessibilityAction("Use typed message") {
                        submitTypedMessage()
                        true
                    },
                    CustomAccessibilityAction("Save edited short message") {
                        submitEditedShortMessage()
                        true
                    }
                )
            }
            .pointerInput(communicationState.phase, microphoneAccess) {
                detectTapGestures(
                    onTap = {
                        tapCount += 1
                        pendingTapJob?.cancel()
                        pendingTapJob = gestureScope.launch {
                            delay(350)
                            when (tapCount) {
                                2 -> startOrStopListening()
                                3 -> playPauseResumeMorse()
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
            text = if (communicationState.phase == CommunicationPhase.Listening) "LISTENING" else "LISTEN",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            letterSpacing = 3.sp
        )
        HorizontalDivider(thickness = 3.dp)
        Text(
            text = "MESSAGE MODE: ${compressionMode.displayName}",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "TYPE MESSAGE OFFLINE",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        BasicTextField(
            value = typedMessage,
            onValueChange = { typedMessage = it },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Type a message. Press the keyboard Done action to use it." },
            textStyle = MaterialTheme.typography.headlineSmall,
            singleLine = false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submitTypedMessage() })
        )
        TranscriptRegion(
            label = "FULL MESSAGE",
            message = when {
                communicationState.phase == CommunicationPhase.Listening -> communicationState.partialMessage.ifBlank { "Listening..." }
                communicationState.originalMessage.isNotBlank() -> communicationState.originalMessage
                microphoneAccess == MicrophoneAccess.Denied -> "Microphone permission denied. Double tap to open GUIDE microphone settings."
                else -> "Double tap anywhere to listen."
            }
        )
        TranscriptRegion(
            label = "SHORT MESSAGE",
            message = communicationState.shortMessage.ifBlank { "The shortened message will appear here." }
        )
        Text(
            text = "EDIT SHORT MESSAGE",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        BasicTextField(
            value = editableShortMessage,
            onValueChange = { editableShortMessage = it },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Edit the short message. Press the keyboard Done action or use the Save edited short message accessibility action to review it."
                },
            textStyle = MaterialTheme.typography.headlineSmall,
            singleLine = false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submitEditedShortMessage() })
        )
        if (
            communicationState.originalMessage.isNotBlank() &&
            communicationState.originalMessage == communicationState.shortMessage
        ) {
            Text(
                text = "SAFE MODE: semantic words were preserved.",
                fontFamily = FontFamily.Monospace
            )
        }
        if (communicationState.phase == CommunicationPhase.AwaitingConfirmation) {
            Text(
                text = "DOUBLE TAP TO CONFIRM SHORT MESSAGE",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "REVIEW: FULL MESSAGE IS AUTHORITATIVE. EDIT THE SHORT MESSAGE IF ANY WORD IS WRONG.",
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                fontFamily = FontFamily.Monospace
            )
        }
        TranscriptRegion(
            label = "MORSE CODE",
            message = communicationState.morseMessage.ifBlank { "Morse code will appear here." }
        )
        if (
            communicationState.phase == CommunicationPhase.Playing ||
            communicationState.phase == CommunicationPhase.Paused
        ) {
            Text(
                text = "${if (communicationState.phase == CommunicationPhase.Paused) "PAUSED" else "PLAYING"} MORSE CHUNK ${communicationState.playbackChunkIndex + 1}/${communicationState.playbackChunkCount}",
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
        if (communicationState.confidenceWarning.isNotBlank()) {
            Text(
                text = communicationState.confidenceWarning,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                fontFamily = FontFamily.Monospace
            )
        }
        if (communicationState.morseWarning.isNotBlank()) {
            Text(
                text = communicationState.morseWarning,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                fontFamily = FontFamily.Monospace
            )
        }
        if (communicationState.errorMessage.isNotBlank()) {
            Text(
                text = communicationState.errorMessage,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                fontFamily = FontFamily.Monospace
            )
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
private fun GuideBottomBar(
    selectedRoute: String?,
    onHome: () -> Unit,
    onLearn: () -> Unit,
    onSettings: () -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
        NavigationBarItem(
            selected = selectedRoute == HomeRoute,
            onClick = onHome,
            icon = { Text("H") },
            label = { Text("HOME") },
            colors = guideNavigationColors()
        )
        NavigationBarItem(
            selected = selectedRoute == LearnRoute,
            onClick = onLearn,
            icon = { Text("L") },
            label = { Text("LEARN") },
            colors = guideNavigationColors()
        )
        NavigationBarItem(
            selected = selectedRoute == SettingsRoute,
            onClick = onSettings,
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
        GuideApp(themeMode = GuideThemeMode.White)
    }
}

