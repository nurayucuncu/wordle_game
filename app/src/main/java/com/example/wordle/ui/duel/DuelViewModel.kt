package com.example.wordle.ui.duel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordle.R
import com.example.wordle.data.RoomRepository
import com.example.wordle.data.StatsRepository
import com.example.wordle.data.WordRepository
import com.example.wordle.model.DuelPhase
import com.example.wordle.model.DuelResult
import com.example.wordle.model.GameRules
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterCell
import com.example.wordle.model.LetterState
import com.example.wordle.model.Room
import com.example.wordle.model.RoomPlayer
import com.example.wordle.model.WordRules
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DuelViewModel(
    private val roomRepository: RoomRepository,
    private val wordRepository: WordRepository,
    private val statsRepository: StatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DuelUiState())
    val uiState: StateFlow<DuelUiState> = _uiState.asStateFlow()

    private var room: Room? = null
    private var input = ""
    private var observeJob: Job? = null
    private var checkJob: Job? = null

    private val me: RoomPlayer?
        get() = room?.players?.firstOrNull { it.id == roomRepository.myId }
    private val opponent: RoomPlayer?
        get() = room?.players?.firstOrNull { it.id != roomRepository.myId }

    // Odaya girince kodu, çıkınca null gelir
    fun onRoomChange(code: String?) {
        observeJob?.cancel()
        checkJob?.cancel()
        room = null
        input = ""
        _uiState.value = DuelUiState()
        if (code == null) return
        observeJob = viewModelScope.launch {
            roomRepository.observeRoom(code).collect { onRoomUpdate(it) }
        }
    }

    private fun onRoomUpdate(newRoom: Room?) {
        room = newRoom
        // Rakip çıktıysa eski oyunun verisini temizle
        if (newRoom != null && opponent == null && me?.word != null) {
            input = ""
            roomRepository.resetPlayers(newRoom.code, listOf(roomRepository.myId))
        }

        val oldPhase = _uiState.value.phase
        refresh(_uiState.value.message)
        val state = _uiState.value

        // Sonucu yalnızca oyun gözümüzün önünde bittiyse, bir kez kaydet
        val wasPlaying = oldPhase == DuelPhase.PLAYING || oldPhase == DuelPhase.WAIT_FINISH
        if (wasPlaying && state.phase == DuelPhase.FINISHED) {
            state.result?.let { statsRepository.recordDuel(it) }
        }
    }

    fun onLetter(letter: Char) {
        if (!canType() || input.length >= _uiState.value.wordLength) return
        input += letter
        refresh(null)
    }

    fun onDelete() {
        if (!canType() || input.isEmpty()) return
        input = input.dropLast(1)
        refresh(null)
    }

    fun onEnter() {
        val currentRoom = room ?: return
        if (!canType()) return
        if (input.length < currentRoom.wordLength) {
            refresh(R.string.msg_not_enough_letters)
            return
        }
        val word = input
        checkJob = viewModelScope.launch {
            if (wordRepository.isValidWord(word, currentRoom.language)) {
                input = ""
                // Ekran, veritabanından gelen güncellemeyle yenilenir
                _uiState.value = _uiState.value.copy(message = null)
                send(currentRoom.code, word)
            } else {
                refresh(R.string.msg_not_in_list)
            }
        }
    }

    private fun send(code: String, word: String) {
        val player = me ?: return
        if (player.word == null) {
            roomRepository.setWord(code, word)
        } else {
            val solved = word == opponent?.word
            val isLast = player.guesses.size + 1 >= GameRules.MAX_GUESSES
            roomRepository.submitGuess(code, player.guesses.size, word, solved || isLast)
        }
    }

    fun onRematch() {
        val currentRoom = room ?: return
        input = ""
        roomRepository.resetPlayers(currentRoom.code, currentRoom.players.map { it.id })
    }

    private fun canType(): Boolean = _uiState.value.showKeyboard && checkJob?.isActive != true

    private fun refresh(message: Int?) {
        val currentRoom = room ?: return
        val player = me ?: return
        val rival = opponent ?: return
        val length = currentRoom.wordLength
        val phase = phaseOf(player, rival)
        val myGuesses = player.guesses.map { toRow(it, rival.word) }

        _uiState.value = DuelUiState(
            phase = phase,
            language = currentRoom.language,
            wordLength = length,
            opponentName = rival.name,
            rows = when (phase) {
                DuelPhase.CHOOSE_WORD -> listOf(inputRow(input, length))
                DuelPhase.WAIT_WORD -> listOf(inputRow(player.word.orEmpty(), length))
                DuelPhase.PLAYING -> fillRows(myGuesses + inputRow(input, length), length)
                else -> fillRows(myGuesses, length)
            },
            opponentRows = fillRows(rival.guesses.map { hideLetters(toRow(it, player.word)) }, length),
            keyStates = buildKeyStates(myGuesses),
            message = message,
            result = if (phase == DuelPhase.FINISHED) resultOf(player, rival) else null,
            answer = if (player.finishedAt != null) rival.word else null
        )
    }

    private fun phaseOf(player: RoomPlayer, rival: RoomPlayer): DuelPhase = when {
        player.word == null -> DuelPhase.CHOOSE_WORD
        rival.word == null -> DuelPhase.WAIT_WORD
        player.finishedAt == null -> DuelPhase.PLAYING
        rival.finishedAt == null -> DuelPhase.WAIT_FINISH
        else -> DuelPhase.FINISHED
    }

    // Az denemede bulan kazanır, eşitlikte önce bitiren
    private fun resultOf(player: RoomPlayer, rival: RoomPlayer): DuelResult {
        val iSolved = player.guesses.lastOrNull() == rival.word
        val rivalSolved = rival.guesses.lastOrNull() == player.word
        if (!iSolved && !rivalSolved) return DuelResult.DRAW
        if (iSolved != rivalSolved) return if (iSolved) DuelResult.WIN else DuelResult.LOSE

        val byGuesses = player.guesses.size.compareTo(rival.guesses.size)
        val order =
            if (byGuesses != 0) byGuesses
            else (player.finishedAt ?: 0L).compareTo(rival.finishedAt ?: 0L)
        return when {
            order < 0 -> DuelResult.WIN
            order > 0 -> DuelResult.LOSE
            else -> DuelResult.DRAW
        }
    }

    private fun toRow(guess: String, target: String?): GuessRow {
        if (target == null || target.length != guess.length) return inputRow(guess, guess.length)
        val states = WordRules.evaluate(guess, target)
        return GuessRow(guess.mapIndexed { i, letter -> LetterCell(letter, states[i]) })
    }

    private fun inputRow(text: String, length: Int): GuessRow =
        GuessRow(List(length) { i -> LetterCell(text.getOrNull(i)) })

    private fun hideLetters(row: GuessRow): GuessRow =
        GuessRow(row.cells.map { it.copy(letter = null) })

    private fun fillRows(rows: List<GuessRow>, length: Int): List<GuessRow> =
        rows + List((GameRules.MAX_GUESSES - rows.size).coerceAtLeast(0)) { inputRow("", length) }

    private fun buildKeyStates(rows: List<GuessRow>): Map<Char, LetterState> {
        val result = mutableMapOf<Char, LetterState>()
        rows.flatMap { it.cells }.forEach { cell ->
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
                DuelViewModel(RoomRepository(), WordRepository(app), StatsRepository())
            }
        }
    }
}
