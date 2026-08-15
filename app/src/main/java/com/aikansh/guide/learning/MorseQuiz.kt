package com.aikansh.guide.learning

data class MorseQuizQuestion(
    val character: Char,
    val correctPattern: String,
    val options: List<String>
)

object BeginnerMorseQuiz {
    val questions = listOf(
        MorseQuizQuestion('A', ".-", listOf(".-", "-.", "..")),
        MorseQuizQuestion('N', "-.", listOf("..", "-.", "--")),
        MorseQuizQuestion('S', "...", listOf("...", ".-.", "---"))
    )
}

