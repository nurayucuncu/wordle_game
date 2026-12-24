package com.example.wordle.model

import androidx.compose.runtime.Immutable

object JourneyRules {
    // İlk seviye 3, son seviye 11 harflidir
    const val LAST_LEVEL = GameRules.MAX_WORD_LENGTH - GameRules.MIN_WORD_LENGTH + 1

    fun wordLength(level: Int): Int = GameRules.MIN_WORD_LENGTH + level - 1
}

@Immutable
data class JourneyProgress(
    val level: Int = 1, // oynanacak seviye
    val best: Int = 0, // geçilen en yüksek seviye
    val language: GameLanguage? = null
)

enum class JourneyPhase { LOADING, START, PLAYING, PASSED, FAILED, COMPLETED }
