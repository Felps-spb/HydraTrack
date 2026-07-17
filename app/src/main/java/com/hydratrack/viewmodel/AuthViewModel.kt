package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.repository.AuthRepository
import com.hydratrack.utils.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    suspend fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Preencha email e senha") }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = authRepository.login(email, password)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, loggedIn = true) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun register(
        name: String,
        username: String,
        email: String,
        password: String,
        confirmPassword: String,
    ) {
        when {
            name.isBlank() || username.isBlank() || email.isBlank() || password.isBlank() -> {
                _uiState.update { it.copy(error = "Preencha todos os campos") }
                return
            }
            password.length < 6 -> {
                _uiState.update { it.copy(error = "A senha deve ter pelo menos 6 caracteres") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(error = "As senhas não coincidem") }
                return
            }
        }
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = authRepository.register(name, username, email, password)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, loggedIn = true) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
