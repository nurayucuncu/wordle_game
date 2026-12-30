package com.example.wordle.model

import androidx.compose.runtime.Immutable

@Immutable
data class VersusStats(
    val played: Int = 0,
    val won: Int = 0,
    val lost: Int = 0,
    val draw: Int = 0
) {
    val winRate: Int get() = if (played == 0) 0 else won * 100 / played
}
