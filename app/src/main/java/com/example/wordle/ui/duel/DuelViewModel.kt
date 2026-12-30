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
import com.example.wordle.model.MatchScore
import com.example.wordle.model.Room
import com.example.wordle.model.RoomPlayer
import com.example.wordle.model.WordRules
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

    private val _notice = MutableStateFlow<MatchNotice?>(null)
    val notice: StateFlow<MatchNotice?> = _notice.asStateFlow()

    private var room: Room? = null
    private var input = ""
    private var observeJob: Job? = null
    private var checkJob: Job? = null
    private var connectionJob: Job? = null
    private var countdownJob: Job? = null
    private var isHidden = false
    private var wasAway = false
    private var observedCode: String? = null
    private var settledUser: String? = null

    private val me: RoomPlayer?
        get() = room?.players?.firstOrNull { it.id == roomRepository.myId }
    private val opponent: RoomPlayer?
        get() = room?.players?.firstOrNull { it.id != roomRepository.myId }

    fun onRoomChange(code: String?) {
        if (code != null && code == observedCode) return
        if (code == null) opponent?.let { onOpponentGone(it) }
        stop()
        observedCode = code ?: return
        connectionJob = viewModelScope.launch {
            roomRepository.observeConnection(code).collect { onConnectionChange(it, code) }
        }
        observeJob = viewModelScope.launch {
            roomRepository.observeRoom(code).collect { onRoomUpdate(it) }
        }
    }

    private fun stop() {
        observeJob?.cancel()
        checkJob?.cancel()
        connectionJob?.cancel()
        countdownJob?.cancel()
        countdownJob = null
        wasAway = false
        observedCode = null
        room = null
        input = ""
        _uiState.value = DuelUiState()
    }

    fun onSignedIn() {
        val userId = roomRepository.myId
        if (settledUser == userId || room != null) return
        settledUser = userId
        viewModelScope.launch {
            if (statsRepository.settleAbandonedMatch()) _notice.value = MatchNotice.ABANDONED
        }
    }

    private suspend fun onConnectionChange(isConnected: Boolean, code: String) {
        if (isConnected) {
            if (!isHidden) returnToMatch(code)
        } else if (_uiState.value.isMatchActive) {
            wasAway = true
            updateCountdown()
        }
    }

    fun onAppHidden() {
        isHidden = true
        markAway()
    }

    fun onAppVisible() {
        if (!isHidden) return
        isHidden = false
        val code = observedCode ?: return
        viewModelScope.launch { returnToMatch(code) }
    }

    private fun markAway() {
        val code = observedCode ?: return
        val player = me ?: return
        if (!isHidden || opponent == null) return
        if (_uiState.value.isMatchActive) wasAway = true
        if (!player.isOffline) roomRepository.markOffline(code)
        updateCountdown()
    }

    private suspend fun returnToMatch(code: String) {
        if (roomRepository.markOnline(code) && opponent != null && !isHidden) wasAway = false
        updateCountdown()
    }

    private fun updateCountdown() {
        val isWaiting = _uiState.value.isMatchActive && opponent?.isOffline == true && !wasAway
        if (!isWaiting) {
            countdownJob?.cancel()
            countdownJob = null
            _uiState.value = _uiState.value.copy(secondsToWin = null)
        } else if (countdownJob?.isActive != true) {
            countdownJob = viewModelScope.launch {
                for (seconds in RETURN_SECONDS downTo 1) {
                    _uiState.value = _uiState.value.copy(secondsToWin = seconds)
                    delay(1000)
                }
                opponent?.let { statsRepository.recordDuel(DuelResult.WIN, it.id) }
                _notice.value = MatchNotice.OPPONENT_TIMEOUT
                stop()
            }
        }
    }

    private fun onOpponentGone(rival: RoomPlayer) {
        if (!_uiState.value.isMatchActive) return
        val result = if (wasAway) DuelResult.LOSE else DuelResult.WIN
        statsRepository.recordDuel(result, rival.id)
        _notice.value =
            if (wasAway) MatchNotice.DISCONNECTED else MatchNotice.OPPONENT_LEFT
        wasAway = false
        _uiState.value = DuelUiState()
    }

    fun onBackClick(): Boolean {
        val isActive = _uiState.value.isMatchActive
        if (isActive) _uiState.value = _uiState.value.copy(showLeaveDialog = true)
        return isActive
    }

    fun onLeaveDismiss() {
        _uiState.value = _uiState.value.copy(showLeaveDialog = false)
    }

    fun onLeaveConfirm() {
        val rival = opponent
        if (rival != null && _uiState.value.isMatchActive) {
            val result = if (rival.isOffline) DuelResult.WIN else DuelResult.LOSE
            statsRepository.recordDuel(result, rival.id)
        }
        stop()
    }

    fun onNoticeDismiss() {
        _notice.value = null
    }

    private fun onRoomUpdate(newRoom: Room?) {
        val oldRival = opponent
        room = newRoom
        if (oldRival != null && opponent == null) onOpponentGone(oldRival)
        val hasOldData = me?.word != null || me?.score != null
        if (newRoom != null && opponent == null && hasOldData) {
            input = ""
            roomRepository.resetPlayers(newRoom.code, listOf(roomRepository.myId), score = null)
        }

        val oldState = _uiState.value
        val oldPhase = oldState.phase
        refresh(_uiState.value.message)
        val state = _uiState.value

        if (!oldState.isMatchActive && state.isMatchActive) {
            opponent?.let { statsRepository.markMatchStarted(it.id) }
        }

        markAway()
        updateCountdown()

        val wasPlaying = oldPhase == DuelPhase.PLAYING || oldPhase == DuelPhase.WAIT_FINISH
        if (wasPlaying && state.phase == DuelPhase.FINISHED) {
            val result = state.matchResult ?: return
            val rival = opponent ?: return
            statsRepository.recordDuel(result, rival.id)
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

    fun onNextRound() {
        val currentRoom = room ?: return
        val state = _uiState.value
        if (state.phase != DuelPhase.FINISHED) return
        val newScore =
            if (state.matchResult == null) state.score
            else MatchScore(match = state.score.match + 1)
        input = ""
        roomRepository.resetPlayers(currentRoom.code, currentRoom.players.map { it.id }, newScore)
    }

    private fun savedScore(player: RoomPlayer, rival: RoomPlayer): MatchScore =
        listOfNotNull(player.score, rival.score?.reversed())
            .maxWithOrNull(compareBy({ it.match }, { it.played }))
            ?: MatchScore()

    private fun canType(): Boolean = _uiState.value.showKeyboard && checkJob?.isActive != true

    private fun refresh(message: Int?) {
        val currentRoom = room ?: return
        val player = me ?: return
        val rival = opponent ?: return
        val length = currentRoom.wordLength
        val phase = phaseOf(player, rival)
        val myGuesses = player.guesses.map { toRow(it, rival.word) }
        val result = if (phase == DuelPhase.FINISHED) resultOf(player, rival) else null
        val oldScore = savedScore(player, rival)
        val score = if (result == null) oldScore else oldScore.add(result)

        val newState = DuelUiState(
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
            result = result,
            answer = if (player.finishedAt != null) rival.word else null,
            round = oldScore.played + 1,
            score = score,
            matchResult = if (result != null && score.isOver) score.result else null,
            isOpponentOffline = rival.isOffline,
            secondsToWin = _uiState.value.secondsToWin,
            showLeaveDialog = _uiState.value.showLeaveDialog
        )
        _uiState.value =
            if (newState.isMatchActive) newState else newState.copy(showLeaveDialog = false)
    }

    private fun phaseOf(player: RoomPlayer, rival: RoomPlayer): DuelPhase = when {
        player.word == null -> DuelPhase.CHOOSE_WORD
        rival.word == null -> DuelPhase.WAIT_WORD
        player.finishedAt == null -> DuelPhase.PLAYING
        rival.finishedAt == null -> DuelPhase.WAIT_FINISH
        else -> DuelPhase.FINISHED
    }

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
        private const val RETURN_SECONDS = 30

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                DuelViewModel(RoomRepository(), WordRepository(app), StatsRepository())
            }
        }
    }
}
