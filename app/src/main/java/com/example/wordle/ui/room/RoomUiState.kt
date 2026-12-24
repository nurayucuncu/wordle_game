package com.example.wordle.ui.room

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import com.example.wordle.model.Room

enum class AppScreen { MENU, SINGLE, JOURNEY, CREATE, JOIN, LOBBY, DUEL, STATS, FRIENDS, COMPARE }

@Immutable
data class RoomUiState(
    val screen: AppScreen = AppScreen.MENU,
    val language: GameLanguage = GameLanguage.TURKISH,
    val wordLength: Int = GameRules.DEFAULT_WORD_LENGTH,
    val codeInput: String = "",
    val room: Room? = null,
    val isLoading: Boolean = false,
    @param:StringRes val error: Int? = null
) {
    val canDecreaseLength: Boolean get() = wordLength > GameRules.MIN_WORD_LENGTH
    val canIncreaseLength: Boolean get() = wordLength < GameRules.MAX_WORD_LENGTH
    val canJoin: Boolean get() = codeInput.length == CODE_LENGTH && !isLoading
    val isRoomFull: Boolean get() = room?.players?.size == 2

    companion object {
        const val CODE_LENGTH = 4
    }
}
