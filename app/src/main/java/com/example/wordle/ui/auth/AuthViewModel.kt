package com.example.wordle.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordle.R
import com.example.wordle.data.AuthRepository
import com.example.wordle.model.AuthError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(signedInAs = repository.currentUsername()))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) = _uiState.update { it.copy(username = value, error = null) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun onModeToggle() = _uiState.update { it.copy(isSignUp = !it.isSignUp, error = null) }
    fun onPasswordVisibilityToggle() =
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return

        val username = state.username.trim()
        val email = state.email.trim()
        if (email.isEmpty() || state.password.isEmpty() || (state.isSignUp && username.isEmpty())) {
            _uiState.update { it.copy(error = R.string.auth_error_empty) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val error =
                if (state.isSignUp) repository.signUp(username, email, state.password)
                else repository.signIn(email, state.password)

            if (error == null) {
                _uiState.value =
                    if (state.isSignUp) AuthUiState(email = email, info = R.string.auth_verify_sent)
                    else AuthUiState(signedInAs = repository.currentUsername())
            } else {
                _uiState.update { it.copy(isLoading = false, error = messageFor(error)) }
            }
        }
    }

    fun onSignOut() {
        repository.signOut()
        _uiState.value = AuthUiState()
    }

    private fun messageFor(error: AuthError): Int = when (error) {
        AuthError.CREDENTIALS -> R.string.auth_error_credentials
        AuthError.WEAK_PASSWORD -> R.string.auth_error_weak_password
        AuthError.EMAIL_USED -> R.string.auth_error_email_used
        AuthError.NOT_VERIFIED -> R.string.auth_error_not_verified
        AuthError.NETWORK -> R.string.auth_error_network
        AuthError.UNKNOWN -> R.string.auth_error_unknown
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AuthViewModel(AuthRepository()) }
        }
    }
}