package com.example.wordle.ui.duel

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.wordle.model.DuelPhase
import com.example.wordle.model.DuelResult
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterState

@Immutable
data class DuelUiState(
    val phase: DuelPhase = DuelPhase.CHOOSE_WORD,
    val language: GameLanguage = GameLanguage.TURKISH,
    val wordLength: Int = GameRules.DEFAULT_WORD_LENGTH,
    val opponentName: String = "",
    val rows: List<GuessRow> = emptyList(),
    val opponentRows: List<GuessRow> = emptyList(),
    val keyStates: Map<Char, LetterState> = emptyMap(),
    @param:StringRes val message: Int? = null,
    val result: DuelResult? = null,
    val answer: String? = null
) {
    val compactCells: Boolean get() = wordLength >= GameRules.COMPACT_FROM_LENGTH
    val showKeyboard: Boolean
        get() = phase == DuelPhase.CHOOSE_WORD || phase == DuelPhase.PLAYING
}
