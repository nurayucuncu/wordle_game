package com.example.wordle.model

import androidx.compose.runtime.Immutable

// Bir arkadaştan gelen oda daveti
@Immutable
data class Invite(val fromId: String, val fromName: String, val code: String)
