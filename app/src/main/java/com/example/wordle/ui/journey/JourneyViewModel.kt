package com.example.wordle.ui.journey

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordle.R
import com.example.wordle.data.JourneyRepository
import com.example.wordle.data.WordRepository
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import com.example.wordle.model.GuessRow
import com.example.wordle.model.JourneyPhase
import com.example.wordle.model.JourneyRules
import com.example.wordle.model.LetterCell
import com.example.wordle.model.LetterState
import com.example.wordle.model.WordRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

// Her bilinen kelimede harf sayısı bir artar, bilinemezse yolculuk baştan başlar
class JourneyViewModel(
    private val journeyRepository: JourneyRepository,
    private val wordRepository: WordRepository,
    private val defaultLanguage: GameLanguage
) : ViewModel() {

    private val _uiState = MutableStateFlow(JourneyUiState(language = defaultLanguage))
    val uiState: StateFlow<JourneyUiState> = _uiState.asStateFlow()

    private var userId = ""
    private var hardMode = false
    private var targetWord = ""
    private var submittedRows: List<GuessRow> = emptyList()
    private var currentInput = ""
    private var job: Job? = null

    // Ekran açılırken çağrılır
    fun load(hardMode: Boolean) {
        this.hardMode = hardMode
        val isSameUser = userId == journeyRepository.myId
        if (isSameUser && _uiState.value.phase != JourneyPhase.LOADING) return

        userId = journeyRepository.myId
        targetWord = ""
        job?.cancel()
        _uiState.value = JourneyUiState(language = defaultLanguage)
        job = viewModelScope.launch {
            val progress = journeyRepository.load()
            _uiState.update {
                if (progress == null) {
                    it.copy(message = R.string.room_error_connection)
                } else {
                    it.copy(
                        phase = JourneyPhase.START,
                        level = progress.level,
                        best = progress.best,
                        language = progress.language ?: defaultLanguage
                    )
                }
            }
        }
    }

    fun onLanguageChange(language: GameLanguage) {
        val state = _uiState.value
        if (!state.canChangeLanguage || language == state.language) return
        targetWord = "" // yarım kalan kelime eski dildeydi
        _uiState.update { it.copy(language = language, hasOpenLevel = false) }
    }

    // Oyundan yolculuk haritasına döner. Zaten haritadaysa false döner
    fun onBack(): Boolean {
        val state = _uiState.value
        val level = when (state.phase) {
            JourneyPhase.LOADING, JourneyPhase.START -> return false
            JourneyPhase.PLAYING -> state.level
            JourneyPhase.PASSED -> state.level + 1
            JourneyPhase.FAILED, JourneyPhase.COMPLETED -> 1
        }
        job?.cancel()
        if (state.phase != JourneyPhase.PLAYING) targetWord = ""
        showMap(level)
        return true
    }

    fun onRestartClick() = _uiState.update { it.copy(showRestartDialog = true) }

    fun onRestartDismiss() = _uiState.update { it.copy(showRestartDialog = false) }

    // Birinci seviyeye döner, rekor silinmez
    fun onRestartConfirm() {
        val state = _uiState.value
        journeyRepository.save(1, state.best, state.language)
        targetWord = ""
        showMap(level = 1)
    }

    private fun showMap(level: Int) = _uiState.update {
        JourneyUiState(
            phase = JourneyPhase.START,
            language = it.language,
            level = level,
            best = it.best,
            hasOpenLevel = targetWord.isNotEmpty()
        )
    }

    // Başla, sonraki seviye ve baştan başla düğmeleri
    fun onPlay() {
        val state = _uiState.value
        val level = when (state.phase) {
            JourneyPhase.START -> state.level
            JourneyPhase.PASSED -> state.level + 1
            JourneyPhase.FAILED, JourneyPhase.COMPLETED -> 1
            JourneyPhase.LOADING, JourneyPhase.PLAYING -> return
        }
        // Yarım kalan seviye varsa kaldığı yerden devam eder
        val isResuming = state.phase == JourneyPhase.START && targetWord.isNotEmpty()
        if (!isResuming) {
            targetWord = ""
            submittedRows = emptyList()
            currentInput = ""
        }
        _uiState.update {
            JourneyUiState(
                phase = JourneyPhase.PLAYING,
                language = it.language,
                level = level,
                best = it.best
            )
        }
        refreshRows()
        if (isResuming) return
        job = viewModelScope.launch {
            targetWord = wordRepository.randomWord(state.language, JourneyRules.wordLength(level))
        }
    }

    fun onLetter(letter: Char) {
        if (!canType() || currentInput.length >= _uiState.value.wordLength) return
        currentInput += letter
        refreshRows()
    }

    fun onDelete() {
        if (!canType() || currentInput.isEmpty()) return
        currentInput = currentInput.dropLast(1)
        refreshRows()
    }

    fun onEnter() {
        if (!canType()) return
        if (currentInput.length < _uiState.value.wordLength) {
            showMessage(R.string.msg_not_enough_letters)
            return
        }
        val guess = currentInput
        job = viewModelScope.launch {
            when {
                !wordRepository.isValidWord(guess, _uiState.value.language) ->
                    showMessage(R.string.msg_not_in_list)

                hardMode && WordRules.violatesHardMode(guess, submittedRows) ->
                    showMessage(R.string.msg_hard_mode)

                else -> submit(guess)
            }
        }
    }

    private suspend fun submit(guess: String) {
        val states = withContext(Dispatchers.Default) { WordRules.evaluate(guess, targetWord) }
        submittedRows = submittedRows + GuessRow(
            guess.mapIndexed { i, letter -> LetterCell(letter, states[i]) }
        )
        currentInput = ""
        refreshRows()

        val solved = states.all { it == LetterState.CORRECT }
        if (solved) finishLevel()
        else if (submittedRows.size == GameRules.MAX_GUESSES) failLevel()
    }

    private fun finishLevel() {
        val state = _uiState.value
        val isLast = state.level == JourneyRules.LAST_LEVEL
        val best = maxOf(state.best, state.level)
        journeyRepository.save(if (isLast) 1 else state.level + 1, best, state.language)
        _uiState.update {
            it.copy(
                phase = if (isLast) JourneyPhase.COMPLETED else JourneyPhase.PASSED,
                best = best,
                isNewRecord = best > state.best
            )
        }
    }

    private fun failLevel() {
        val state = _uiState.value
        journeyRepository.save(1, state.best, state.language)
        _uiState.update { it.copy(phase = JourneyPhase.FAILED, answer = targetWord) }
    }

    private fun canType(): Boolean =
        _uiState.value.phase == JourneyPhase.PLAYING &&
            targetWord.isNotEmpty() && job?.isActive != true

    private fun showMessage(message: Int) = _uiState.update { it.copy(message = message) }

    private fun refreshRows() = _uiState.update {
        it.copy(
            rows = buildRows(it.wordLength),
            keyStates = buildKeyStates(),
            message = null
        )
    }

    private fun buildRows(length: Int): List<GuessRow> {
        val inputRow = GuessRow(List(length) { i -> LetterCell(currentInput.getOrNull(i)) })
        val emptyRow = GuessRow(List(length) { LetterCell() })
        val rows = submittedRows + inputRow + List(GameRules.MAX_GUESSES) { emptyRow }
        return rows.take(GameRules.MAX_GUESSES)
    }

    private fun buildKeyStates(): Map<Char, LetterState> {
        val result = mutableMapOf<Char, LetterState>()
        submittedRows.flatMap { it.cells }.forEach { cell ->
            val letter = cell.letter ?: return@forEach
            val old = result[letter]
            if (old == null || cell.state.ordinal > old.ordinal) result[letter] = cell.state
        }
        return result
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val defaultLanguage =
                    if (Locale.getDefault().language == "tr") GameLanguage.TURKISH
                    else GameLanguage.ENGLISH
                JourneyViewModel(JourneyRepository(), WordRepository(app), defaultLanguage)
            }
        }
    }
}
