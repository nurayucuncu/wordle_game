package com.example.wordle.ui.duel

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.wordle.model.DuelPhase
import com.example.wordle.model.DuelResult
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterState
import com.example.wordle.model.MatchScore

// Maç normal bitmediğinde gösterilen bilgi
enum class MatchNotice { OPPONENT_LEFT, DISCONNECTED, ABANDONED }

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
    val result: DuelResult? = null, // raundun sonucu
    val answer: String? = null,
    val round: Int = 1,
    val score: MatchScore = MatchScore(),
    val matchResult: DuelResult? = null, // maç bittiyse dolu
    val isOpponentOffline: Boolean = false,
    val showLeaveDialog: Boolean = false
) {
    val compactCells: Boolean get() = wordLength >= GameRules.COMPACT_FROM_LENGTH
    // İki kelime de seçildiyse maç başlamıştır, bundan sonra çıkan kaybeder
    val isMatchActive: Boolean
        get() = when (phase) {
            DuelPhase.CHOOSE_WORD, DuelPhase.WAIT_WORD -> score.played > 0
            DuelPhase.PLAYING, DuelPhase.WAIT_FINISH -> true
            DuelPhase.FINISHED -> matchResult == null
        }
    val totalRounds: Int get() = MatchScore.TOTAL_ROUNDS
    val showKeyboard: Boolean
        get() = phase == DuelPhase.CHOOSE_WORD || phase == DuelPhase.PLAYING
}
