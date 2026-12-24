package com.example.wordle.model

import androidx.compose.runtime.Immutable

// Bir maçın raund skoru. match, odadaki kaçıncı maç olduğudur
@Immutable
data class MatchScore(
    val match: Int = 1,
    val won: Int = 0,
    val lost: Int = 0,
    val draw: Int = 0
) {
    val played: Int get() = won + lost + draw

    // 2 raund alan kazanır, en fazla 3 raund oynanır
    val isOver: Boolean
        get() = won == WINS_NEEDED || lost == WINS_NEEDED || played == TOTAL_ROUNDS

    val result: DuelResult
        get() = when {
            won > lost -> DuelResult.WIN
            won < lost -> DuelResult.LOSE
            else -> DuelResult.DRAW
        }

    fun add(result: DuelResult): MatchScore = when (result) {
        DuelResult.WIN -> copy(won = won + 1)
        DuelResult.LOSE -> copy(lost = lost + 1)
        DuelResult.DRAW -> copy(draw = draw + 1)
    }

    // Aynı skorun rakibin gözünden hali
    fun reversed(): MatchScore = copy(won = lost, lost = won)

    companion object {
        const val TOTAL_ROUNDS = 3
        const val WINS_NEEDED = 2
    }
}
