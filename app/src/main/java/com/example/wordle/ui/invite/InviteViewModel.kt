package com.example.wordle.ui.invite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordle.data.FriendsRepository
import com.example.wordle.data.InviteRepository
import com.example.wordle.model.Friend
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InviteViewModel(
    private val inviteRepository: InviteRepository,
    private val friendsRepository: FriendsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InviteUiState())
    val uiState: StateFlow<InviteUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    // Giriş yapılınca davetleri ve arkadaş listesini dinlemeye başlar
    fun onUserChange(isSignedIn: Boolean) {
        job?.cancel()
        _uiState.update { it.copy(friends = emptyList(), incoming = null) }
        if (!isSignedIn) return
        job = viewModelScope.launch {
            launch {
                friendsRepository.observeFriends().collect { friends ->
                    _uiState.update { it.copy(friends = friends) }
                }
            }
            inviteRepository.observeInvites().collect { invites ->
                _uiState.update { it.copy(incoming = invites.firstOrNull()) }
            }
        }
    }

    fun onInvite(friend: Friend, code: String) {
        inviteRepository.send(friend.id, code)
        _uiState.update { it.copy(invitedIds = it.invitedIds + friend.id) }
    }

    // Odadan çıkınca ya da rakip gelince bekleyen davetler geri çekilir
    fun onLobbyClosed() {
        _uiState.value.invitedIds.forEach { inviteRepository.withdraw(it) }
        _uiState.update { it.copy(invitedIds = emptySet()) }
    }

    // Gelen davet kabul de edilse reddedilse de silinir
    fun onIncomingDismiss() {
        _uiState.value.incoming?.let { inviteRepository.dismiss(it) }
        _uiState.update { it.copy(incoming = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { InviteViewModel(InviteRepository(), FriendsRepository()) }
        }
    }
}
