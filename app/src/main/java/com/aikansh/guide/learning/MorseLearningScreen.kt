package com.aikansh.guide.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.aikansh.guide.communication.MorseHapticPlayer
import com.aikansh.guide.communication.HapticCue
import com.aikansh.guide.settings.HapticSettingsStore

@Composable
fun MorseLearningScreen() {
    val context = LocalContext.current
    val progressStore = remember { LearningProgressStore(context.applicationContext) }
    val hapticSettings = remember { HapticSettingsStore(context.applicationContext) }
    val hapticUnitMillis = hapticSettings.unitMillis
    val hapticPlayer = remember { MorseHapticPlayer(context.applicationContext) }
    var lastPlayedLesson by remember { mutableStateOf<MorseLesson?>(null) }
    var completedCharacters by rememberSaveable { mutableStateOf(progressStore.completedCharacters) }
    var quizIndex by rememberSaveable { mutableStateOf(0) }
    var quizFeedback by rememberSaveable { mutableStateOf("") }
    val completedCount = completedCharacters.length
    val learningProgress = completedCount.toFloat() / BeginnerMorseLessons.lessons.size.toFloat()

    DisposableEffect(Unit) {
        onDispose { hapticPlayer.stop() }
    }

    LazyColumn(
        modifier = Modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "MORSE: START",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp
                )
                HorizontalDivider(thickness = 3.dp)
                Text("Tap a character to see and feel its Morse pattern.")
                Text(
                    text = "TIMING: dot = 1 unit, dash = 3 units, gap inside a letter = 1, between letters = 3, between words = 7.",
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "LESSONS FELT: ${completedCharacters.length}/${BeginnerMorseLessons.lessons.size}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { learningProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "Morse lesson progress: $completedCount of ${BeginnerMorseLessons.lessons.size} complete."
                        }
                )
                OutlinedButton(
                    onClick = {
                        progressStore.clear()
                        completedCharacters = ""
                        lastPlayedLesson = null
                        quizIndex = 0
                        quizFeedback = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RectangleShape
                ) {
                    Text("RESET LESSON PROGRESS")
                }
                lastPlayedLesson?.let { lesson ->
                    Text(
                        text = "PLAYING: ${lesson.character}  ${lesson.pattern}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        items(BeginnerMorseLessons.lessons, key = { it.character }) { lesson ->
            LessonCard(
                lesson = lesson,
                onPlay = {
                    lastPlayedLesson = lesson
                    if (lesson.character !in completedCharacters) {
                        completedCharacters += lesson.character
                        progressStore.completedCharacters = completedCharacters
                    }
                    hapticPlayer.play(lesson.character.toString(), hapticUnitMillis)
                }
            )
        }
        item {
            val question = BeginnerMorseQuiz.questions[quizIndex % BeginnerMorseQuiz.questions.size]
            QuizCard(
                question = question,
                feedback = quizFeedback,
                onAnswer = { answer ->
                    if (answer == question.correctPattern) {
                        hapticPlayer.cue(HapticCue.Complete, hapticUnitMillis)
                        if (question.character !in completedCharacters) {
                            completedCharacters += question.character
                            progressStore.completedCharacters = completedCharacters
                        }
                        quizFeedback = "CORRECT. Feel ${question.character} again, then try the next one."
                        quizIndex = (quizIndex + 1) % BeginnerMorseQuiz.questions.size
                    } else {
                        hapticPlayer.cue(HapticCue.Error, hapticUnitMillis)
                        quizFeedback = "NOT YET. Feel the lesson and try again."
                    }
                }
            )
        }
    }
}

@Composable
private fun LessonCard(lesson: MorseLesson, onPlay: () -> Unit) {
    OutlinedButton(
        onClick = onPlay,
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp),
        shape = RectangleShape
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "${lesson.character}   ${lesson.pattern}",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
            Text(text = lesson.timingHint, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun QuizCard(
    question: MorseQuizQuestion,
    feedback: String,
    onAnswer: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(thickness = 3.dp)
        Text("PRACTICE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text(
            text = "Which pattern means ${question.character}?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        question.options.forEach { option ->
            OutlinedButton(
                onClick = { onAnswer(option) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RectangleShape
            ) {
                Text(option, fontFamily = FontFamily.Monospace, fontSize = 24.sp)
            }
        }
        if (feedback.isNotBlank()) {
            Text(
                text = feedback,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

