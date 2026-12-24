package com.example.wordle.ui.room

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordle.R
import com.example.wordle.data.RoomRepository
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import com.example.wordle.model.RoomError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RoomViewModel(
    private val repository: RoomRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoomUiState())
    val uiState: StateFlow<RoomUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun onSingleClick() = openScreen(AppScreen.SINGLE)

    fun onJourneyClick() = openScreen(AppScreen.JOURNEY)

    fun onCreateClick() = openScreen(AppScreen.CREATE)

    fun onJoinClick() = openScreen(AppScreen.JOIN)

    fun onStatsClick() = openScreen(AppScreen.STATS)

    fun onFriendsClick() = openScreen(AppScreen.FRIENDS)

    fun onCompareClick() = openScreen(AppScreen.COMPARE)

    private fun openScreen(screen: AppScreen) =
        _uiState.update { it.copy(screen = screen, codeInput = "", error = null) }

    fun onLanguageChange(language: GameLanguage) = _uiState.update { it.copy(language = language) }

    fun onLengthDecrease() = changeLength(-1)

    fun onLengthIncrease() = changeLength(1)

    private fun changeLength(change: Int) = _uiState.update {
        val length = (it.wordLength + change)
            .coerceIn(GameRules.MIN_WORD_LENGTH, GameRules.MAX_WORD_LENGTH)
        it.copy(wordLength = length)
    }

    fun onCodeChange(value: String) = _uiState.update {
        it.copy(
            codeInput = value.filter(Char::isDigit).take(RoomUiState.CODE_LENGTH),
            error = null
        )
    }

    fun onCreateRoom() {
        val state = _uiState.value
        if (state.isLoading) return
        startLoading()
        job = viewModelScope.launch {
            val code = repository.createRoom(state.language, state.wordLength)
            if (code == null) showError(R.string.room_error_connection) else enterRoom(code)
        }
    }

    fun onJoinRoom() {
        val state = _uiState.value
        if (!state.canJoin) return
        startLoading()
        job = viewModelScope.launch {
            val error = repository.joinRoom(state.codeInput)
            if (error == null) enterRoom(state.codeInput) else showError(messageFor(error))
        }
    }

    // Kabul edilen davetteki odaya katılır, hata olursa Odaya Katıl ekranında görünür
    fun onJoinInvite(code: String) {
        if (_uiState.value.isLoading) return
        openScreen(AppScreen.JOIN)
        onCodeChange(code)
        onJoinRoom()
    }

    private suspend fun enterRoom(code: String) {
        repository.observeRoom(code).collect { room ->
            if (room == null) {
                _uiState.update {
                    it.copy(
                        screen = AppScreen.MENU,
                        room = null,
                        isLoading = false,
                        error = R.string.room_closed
                    )
                }
                job?.cancel()
            } else {
                _uiState.update {
                    it.copy(
                        screen = if (room.players.size == 2) AppScreen.DUEL else AppScreen.LOBBY,
                        room = room,
                        isLoading = false,
                        error = null
                    )
                }
            }
        }
    }

    // Menüye döner, odadaysa odadan da çıkar. Karşılaştırmadan arkadaş listesine dönülür
    fun onBack() {
        if (_uiState.value.screen == AppScreen.COMPARE) {
            openScreen(AppScreen.FRIENDS)
            return
        }
        job?.cancel()
        val code = _uiState.value.room?.code
        _uiState.update {
            it.copy(screen = AppScreen.MENU, room = null, isLoading = false, error = null)
        }
        if (code != null) viewModelScope.launch { repository.leaveRoom(code) }
    }

    private fun startLoading() = _uiState.update { it.copy(isLoading = true, error = null) }

    private fun showError(message: Int) =
        _uiState.update { it.copy(isLoading = false, error = message) }

    private fun messageFor(error: RoomError): Int = when (error) {
        RoomError.NOT_FOUND -> R.string.room_error_not_found
        RoomError.FULL -> R.string.room_error_full
        RoomError.CONNECTION -> R.string.room_error_connection
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RoomViewModel(RoomRepository()) }
        }
    }
}
