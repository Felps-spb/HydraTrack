package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.model.DayHistoryDto
import com.hydratrack.repository.UserRepository
import com.hydratrack.repository.WaterRepository
import com.hydratrack.utils.ApiResult
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val days: List<DayHistoryDto> = emptyList(),
    val goalMl: Int = 2000,
)

class HistoryViewModel(
    private val waterRepository: WaterRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(isLoading = it.days.isEmpty(), error = null) }
        viewModelScope.launch {
            val historyDeferred = async { waterRepository.getHistory() }
            val userDeferred = async { userRepository.getMe() }

            val historyResult = historyDeferred.await()
            val userResult = userDeferred.await()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    days = (historyResult as? ApiResult.Success)?.data ?: state.days,
                    goalMl = (userResult as? ApiResult.Success)?.data?.dailyGoalMl
                        ?: state.goalMl,
                    error = (historyResult as? ApiResult.Error)?.message,
                )
            }
        }
    }
}
