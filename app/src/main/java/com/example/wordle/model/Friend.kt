package com.example.wordle.model

import androidx.compose.runtime.Immutable

@Immutable
data class Friend(val id: String, val name: String)

enum class FriendError { NOT_FOUND, SELF, ALREADY_ADDED, CONNECTION }
