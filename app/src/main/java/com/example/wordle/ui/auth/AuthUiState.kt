package com.example.wordle.ui.auth

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable

@Immutable
data class AuthUiState(
    val signedInAs: String? = null,
    val isSignUp: Boolean = false,
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    @param:StringRes val error: Int? = null,
    @param:StringRes val info: Int? = null
)