package com.example.wordle.model

import androidx.compose.runtime.Immutable

@Immutable
data class LetterCell(
    val letter: Char? = null,
    val state: LetterState = LetterState.EMPTY
)

@Immutable
data class GuessRow(val cells: List<LetterCell>)