package com.example.wordle.model

import androidx.compose.runtime.Immutable

@Immutable
data class RoomPlayer(
    val id: String,
    val name: String,
    val word: String? = null, // rakibi için seçtiği gizli kelime
    val guesses: List<String> = emptyList(),
    val finishedAt: Long? = null,
    val score: MatchScore? = null, // maçın skoru, bu oyuncunun gözünden
    val isOffline: Boolean = false
)

@Immutable
data class Room(
    val code: String,
    val language: GameLanguage,
    val wordLength: Int,
    val players: List<RoomPlayer>
)

enum class RoomError { NOT_FOUND, FULL, CONNECTION }

enum class DuelPhase { CHOOSE_WORD, WAIT_WORD, PLAYING, WAIT_FINISH, FINISHED }

enum class DuelResult { WIN, LOSE, DRAW }
