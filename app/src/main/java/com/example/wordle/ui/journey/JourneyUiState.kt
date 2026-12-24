package com.example.wordle.ui.journey

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import com.example.wordle.model.GuessRow
import com.example.wordle.model.JourneyPhase
import com.example.wordle.model.JourneyRules
import com.example.wordle.model.LetterState

enum class StepState { DONE, CURRENT, LOCKED }

@Immutable
data class JourneyStep(val wordLength: Int, val state: StepState)

@Immutable
data class JourneyUiState(
    val phase: JourneyPhase = JourneyPhase.LOADING,
    val language: GameLanguage = GameLanguage.TURKISH,
    val level: Int = 1,
    val best: Int = 0,
    val isNewRecord: Boolean = false,
    val hasOpenLevel: Boolean = false, // yarım bırakılan seviye var mı
    val showRestartDialog: Boolean = false,
    val rows: List<GuessRow> = emptyList(),
    val keyStates: Map<Char, LetterState> = emptyMap(),
    @param:StringRes val message: Int? = null,
    val answer: String? = null
) {
    val wordLength: Int get() = JourneyRules.wordLength(level)
    val lastLevel: Int get() = JourneyRules.LAST_LEVEL
    val compactCells: Boolean get() = wordLength >= GameRules.COMPACT_FROM_LENGTH
    val canContinue: Boolean get() = level > 1 || hasOpenLevel
    val canRestart: Boolean get() = level > 1

    // Yolculuk ortasında dil değişmez
    val canChangeLanguage: Boolean get() = level == 1

    val steps: List<JourneyStep>
        get() = (1..lastLevel).map { step ->
            JourneyStep(
                wordLength = JourneyRules.wordLength(step),
                state = when {
                    step < level -> StepState.DONE
                    step > level -> StepState.LOCKED
                    phase == JourneyPhase.PASSED || phase == JourneyPhase.COMPLETED -> StepState.DONE
                    else -> StepState.CURRENT
                }
            )
        }
}
