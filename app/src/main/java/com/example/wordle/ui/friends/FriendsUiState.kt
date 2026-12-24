package com.example.wordle.ui.friends

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.wordle.model.Friend
import com.example.wordle.model.VersusStats

@Immutable
data class FriendsUiState(
    val myCode: String? = null,
    val codeInput: String = "",
    val friends: List<Friend> = emptyList(),
    val isAdding: Boolean = false,
    @param:StringRes val message: Int? = null,
    val isError: Boolean = false,
    val selected: Friend? = null,
    val versus: VersusStats? = null,
    val showRemoveDialog: Boolean = false
) {
    val canAdd: Boolean get() = codeInput.length == CODE_LENGTH && myCode != null && !isAdding

    companion object {
        const val CODE_LENGTH = 8
    }
}
