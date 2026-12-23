package com.example.wordle.ui.game

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import com.example.wordle.model.GameStatus
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterCell
import com.example.wordle.model.LetterState

@Immutable
data class GameUiState(
    val language: GameLanguage = GameLanguage.TURKISH,
    val wordLength: Int = GameRules.DEFAULT_WORD_LENGTH,
    val rows: List<GuessRow> = emptyRows(wordLength),
    val keyStates: Map<Char, LetterState> = emptyMap(),
    val status: GameStatus = GameStatus.PLAYING,
    @param:StringRes val message: Int? = null,
    val answer: String? = null,
    val showHelp: Boolean = false,
    val showSettings: Boolean = false
) {
    val canDecreaseLength: Boolean get() = wordLength > GameRules.MIN_WORD_LENGTH
    val canIncreaseLength: Boolean get() = wordLength < GameRules.MAX_WORD_LENGTH
    val compactCells: Boolean get() = wordLength >= GameRules.COMPACT_FROM_LENGTH
}

fun emptyRows(length: Int): List<GuessRow> =
    List(GameRules.MAX_GUESSES) {
        GuessRow(List(length) { LetterCell() })
    }