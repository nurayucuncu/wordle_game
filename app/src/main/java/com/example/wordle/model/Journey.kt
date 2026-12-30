package com.example.wordle.model

import androidx.compose.runtime.Immutable

object JourneyRules {
    const val LAST_LEVEL = GameRules.MAX_WORD_LENGTH - GameRules.MIN_WORD_LENGTH + 1

    fun wordLength(level: Int): Int = GameRules.MIN_WORD_LENGTH + level - 1
}

@Immutable
data class JourneyProgress(
    val level: Int = 1,
    val best: Int = 0,
    val language: GameLanguage? = null
)

enum class JourneyPhase { LOADING, START, PLAYING, PASSED, FAILED, COMPLETED }
