package com.example.wordle.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordle.R
import com.example.wordle.data.FriendsRepository
import com.example.wordle.data.StatsRepository
import com.example.wordle.model.Friend
import com.example.wordle.model.FriendError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FriendsViewModel(
    private val friendsRepository: FriendsRepository,
    private val statsRepository: StatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendsUiState())
    val uiState: StateFlow<FriendsUiState> = _uiState.asStateFlow()

    private var listJob: Job? = null
    private var compareJob: Job? = null

    // Arkadaşlar ekranı açılırken çağrılır, o anki kullanıcının verisini dinler
    fun load() {
        listJob?.cancel()
        compareJob?.cancel()
        _uiState.value = FriendsUiState()
        listJob = viewModelScope.launch {
            launch {
                friendsRepository.observeFriends().collect { friends ->
                    _uiState.update { it.copy(friends = friends) }
                }
            }
            val code = friendsRepository.getMyCode()
            if (code == null) showMessage(R.string.room_error_connection, isError = true)
            else _uiState.update { it.copy(myCode = code) }
        }
    }

    fun onCodeChange(value: String) = _uiState.update {
        it.copy(
            codeInput = value.filter(Char::isDigit).take(FriendsUiState.CODE_LENGTH),
            message = null
        )
    }

    fun onAddFriend() {
        val state = _uiState.value
        if (!state.canAdd) return
        _uiState.update { it.copy(isAdding = true, message = null) }
        viewModelScope.launch {
            val error = friendsRepository.addFriend(state.codeInput)
            if (error == null) {
                _uiState.update { it.copy(codeInput = "") }
                showMessage(R.string.friends_added, isError = false)
            } else {
                showMessage(messageFor(error), isError = true)
            }
        }
    }

    // Seçilen arkadaşla oynanan düelloların sonucunu canlı dinler
    fun onFriendClick(friend: Friend) {
        compareJob?.cancel()
        _uiState.update { it.copy(selected = friend, versus = null, message = null) }
        compareJob = viewModelScope.launch {
            statsRepository.observeVersus(friend.id).collect { versus ->
                _uiState.update { it.copy(versus = versus) }
            }
        }
    }

    fun onRemoveClick() = _uiState.update { it.copy(showRemoveDialog = true) }

    fun onRemoveDismiss() = _uiState.update { it.copy(showRemoveDialog = false) }

    fun onRemoveConfirm() {
        compareJob?.cancel()
        _uiState.value.selected?.let { friendsRepository.removeFriend(it.id) }
        onRemoveDismiss()
    }

    private fun showMessage(message: Int, isError: Boolean) =
        _uiState.update { it.copy(isAdding = false, message = message, isError = isError) }

    private fun messageFor(error: FriendError): Int = when (error) {
        FriendError.NOT_FOUND -> R.string.friends_error_not_found
        FriendError.SELF -> R.string.friends_error_self
        FriendError.ALREADY_ADDED -> R.string.friends_error_already
        FriendError.CONNECTION -> R.string.room_error_connection
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { FriendsViewModel(FriendsRepository(), StatsRepository()) }
        }
    }
}
