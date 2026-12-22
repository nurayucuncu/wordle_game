package com.example.wordle.model

import androidx.compose.runtime.Immutable

@Immutable
data class GameSettings(
    val hardMode: Boolean = false,
    val darkTheme: Boolean? = null,
    val colorBlind: Boolean = false,
    val helpSeen: Boolean = false
)