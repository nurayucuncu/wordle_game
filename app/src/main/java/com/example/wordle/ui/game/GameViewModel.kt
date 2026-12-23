package com.example.wordle.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordle.R
import com.example.wordle.data.SettingsRepository
import com.example.wordle.data.StatsRepository
import com.example.wordle.data.WordRepository
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import com.example.wordle.model.GameSettings
import com.example.wordle.model.GameStatus
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterCell
import com.example.wordle.model.LetterState
import com.example.wordle.model.WordRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class GameViewModel(
    private val repository: WordRepository,
    private val settingsRepository: SettingsRepository,
    private val statsRepository: StatsRepository,
    initialLanguage: GameLanguage
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState(language = initialLanguage))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val settings: StateFlow<GameSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, GameSettings())

    private var targetWord = ""
    private var submittedRows: List<GuessRow> = emptyList()
    private var currentInput = ""
    private var isChecking = false
    private var job: Job? = null

    init {
        newGame()
        viewModelScope.launch {
            if (!settingsRepository.settings.first().helpSeen) {
                _uiState.update { it.copy(showHelp = true) }
                settingsRepository.setHelpSeen()
            }
        }
    }

    fun newGame() {
        val language = _uiState.value.language
        val length = _uiState.value.wordLength
        job?.cancel()
        targetWord = ""
        isChecking = false
        job = viewModelScope.launch {
            targetWord = repository.randomWord(language, length)
            submittedRows = emptyList()
            currentInput = ""
            _uiState.update {
                GameUiState(
                    language = language,
                    wordLength = length,
                    showHelp = it.showHelp,
                    showSettings = it.showSettings
                )
            }
        }
    }

    fun onLanguageChange(language: GameLanguage) {
        if (language == _uiState.value.language) return
        _uiState.update { it.copy(language = language) }
        newGame()
    }

    fun onLengthDecrease() = changeLength(_uiState.value.wordLength - 1)

    fun onLengthIncrease() = changeLength(_uiState.value.wordLength + 1)

    private fun changeLength(length: Int) {
        val newLength = length.coerceIn(GameRules.MIN_WORD_LENGTH, GameRules.MAX_WORD_LENGTH)
        if (newLength == _uiState.value.wordLength) return
        _uiState.update { it.copy(wordLength = newLength, rows = emptyRows(newLength)) }
        newGame()
    }

    fun onHelpClick() = _uiState.update { it.copy(showHelp = true) }

    fun onSettingsClick() = _uiState.update { it.copy(showSettings = true) }

    fun onDialogDismiss() = _uiState.update { it.copy(showHelp = false, showSettings = false) }

    fun onHardModeChange(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHardMode(enabled) }
    }

    fun onDarkThemeChange(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkTheme(enabled) }
    }

    fun onColorBlindChange(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setColorBlind(enabled) }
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
        val language = _uiState.value.language
        isChecking = true

        job = viewModelScope.launch {
            if (!repository.isValidWord(guess, language)) {
                showMessage(R.string.msg_not_in_list)
                isChecking = false
                return@launch
            }
            if (settings.value.hardMode && WordRules.violatesHardMode(guess, submittedRows)) {
                showMessage(R.string.msg_hard_mode)
                isChecking = false
                return@launch
            }

            val states = withContext(Dispatchers.Default) { WordRules.evaluate(guess, targetWord) }
            submittedRows = submittedRows + GuessRow(
                guess.mapIndexed { i, c -> LetterCell(c, states[i]) }
            )
            currentInput = ""

            val status = when {
                states.all { it == LetterState.CORRECT } -> GameStatus.WON
                submittedRows.size == GameRules.MAX_GUESSES -> GameStatus.LOST
                else -> GameStatus.PLAYING
            }

            _uiState.update {
                it.copy(
                    rows = buildRows(),
                    keyStates = buildKeyStates(),
                    status = status,
                    message = null,
                    answer = if (status == GameStatus.LOST) targetWord else null
                )
            }
            if (status != GameStatus.PLAYING) {
                statsRepository.recordSingleGame(status == GameStatus.WON, submittedRows.size)
            }
            isChecking = false
        }
    }

    private fun canType(): Boolean =
        _uiState.value.status == GameStatus.PLAYING && !isChecking && targetWord.isNotEmpty()

    private fun showMessage(messageRes: Int) {
        _uiState.update { it.copy(message = messageRes) }
    }

    private fun refreshRows() {
        _uiState.update { it.copy(rows = buildRows(), message = null) }
    }

    private fun buildRows(): List<GuessRow> {
        val length = _uiState.value.wordLength
        val rows = submittedRows.toMutableList()
        if (rows.size < GameRules.MAX_GUESSES) {
            rows += GuessRow(List(length) { i -> LetterCell(currentInput.getOrNull(i)) })
        }
        while (rows.size < GameRules.MAX_GUESSES) {
            rows += GuessRow(List(length) { LetterCell() })
        }
        return rows
    }

    private fun buildKeyStates(): Map<Char, LetterState> {
        val result = mutableMapOf<Char, LetterState>()
        submittedRows.flatMap { it.cells }.forEach { cell ->
            val letter = cell.letter ?: return@forEach
            val old = result[letter]
            if (old == null || cell.state.ordinal > old.ordinal) {
                result[letter] = cell.state
            }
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
                GameViewModel(
                    WordRepository(app),
                    SettingsRepository(app),
                    StatsRepository(),
                    defaultLanguage
                )
            }
        }
    }
}
