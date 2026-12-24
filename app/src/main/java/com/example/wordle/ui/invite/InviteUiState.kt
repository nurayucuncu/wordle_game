package com.example.wordle.ui.invite

import androidx.compose.runtime.Immutable
import com.example.wordle.model.Friend
import com.example.wordle.model.Invite

@Immutable
data class InviteUiState(
    val friends: List<Friend> = emptyList(),
    val invitedIds: Set<String> = emptySet(),
    val incoming: Invite? = null
)
