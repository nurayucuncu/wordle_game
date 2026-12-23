package com.example.wordle.model

import androidx.compose.runtime.Immutable

@Immutable
data class PlayerStats(
    val singlePlayed: Int = 0,
    val singleWon: Int = 0,
    val singleStreak: Int = 0,
    val guessCounts: List<Int> = List(GameRules.MAX_GUESSES) { 0 },
    val duelPlayed: Int = 0,
    val duelWon: Int = 0,
    val duelLost: Int = 0,
    val duelDraw: Int = 0
) {
    val singleWinRate: Int
        get() = if (singlePlayed == 0) 0 else singleWon * 100 / singlePlayed

    // Dağılım grafiğindeki çubukların uzunluğu (0 ile 1 arasında)
    val guessFractions: List<Float>
        get() {
            val max = guessCounts.maxOrNull() ?: 0
            return guessCounts.map { if (max == 0) 0f else it.toFloat() / max }
        }
}
