package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.model.ChallengeDto
import com.hydratrack.repository.UserRepository
import com.hydratrack.utils.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChallengesUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val challenges: List<ChallengeDto> = emptyList(),
)

class ChallengesViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ChallengesUiState())
    val uiState: StateFlow<ChallengesUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(isLoading = it.challenges.isEmpty(), error = null) }
        viewModelScope.launch {
            when (val result = userRepository.getChallenges()) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, challenges = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}
