package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.model.AchievementDto
import com.hydratrack.model.UpdateUserRequest
import com.hydratrack.model.UserDto
import com.hydratrack.model.UserStats
import com.hydratrack.repository.AuthRepository
import com.hydratrack.repository.UserRepository
import com.hydratrack.utils.ApiResult
import com.hydratrack.utils.ImageUtils
import com.hydratrack.utils.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class ProfileUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val user: UserDto? = null,
    val stats: UserStats? = null,
    val achievements: List<AchievementDto> = emptyList(),
    val loggedOut: Boolean = false,
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val remindersEnabled: StateFlow<Boolean> = tokenManager.remindersEnabledFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            tokenManager.setRemindersEnabled(enabled)
        }
    }

    fun load() {
        _uiState.update { it.copy(isLoading = it.user == null, error = null) }
        viewModelScope.launch {
            val userDeferred = async { userRepository.getMe() }
            val statsDeferred = async { userRepository.getStats() }
            val achievementsDeferred = async { userRepository.getAchievements() }

            val userResult = userDeferred.await()
            val statsResult = statsDeferred.await()
            val achievementsResult = achievementsDeferred.await()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    user = (userResult as? ApiResult.Success)?.data ?: state.user,
                    stats = (statsResult as? ApiResult.Success)?.data ?: state.stats,
                    achievements = (achievementsResult as? ApiResult.Success)?.data
                        ?: state.achievements,
                    error = (userResult as? ApiResult.Error)?.message,
                )
            }
        }
    }

    fun updateDailyGoal(goalMl: Int) {
        if (goalMl < 500 || goalMl > 10000) {
            _uiState.update { it.copy(error = "Meta deve estar entre 500 e 10000 ml") }
            return
        }
        viewModelScope.launch {
            when (val result = userRepository.updateMe(UpdateUserRequest(dailyGoalMl = goalMl))) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(user = result.data) }
                    load()
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun uploadAvatar(file: File) {
        viewModelScope.launch {
            val compressed = withContext(Dispatchers.IO) {
                try {
                    ImageUtils.compress(file, File(file.parentFile, "avatar_${file.name}"), maxDim = 512)
                } catch (_: Exception) {
                    file
                }
            }
            when (val result = userRepository.uploadAvatar(compressed)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(user = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(loggedOut = true) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
