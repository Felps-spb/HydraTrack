package com.hydratrack.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.HydraTrackApp
import com.hydratrack.model.FeedEntryDto
import com.hydratrack.model.TodayResponse
import com.hydratrack.model.UserDto
import com.hydratrack.model.UserStats
import com.hydratrack.notifications.SyncWorker
import com.hydratrack.repository.AddWaterOutcome
import com.hydratrack.repository.GroupRepository
import com.hydratrack.repository.UserRepository
import com.hydratrack.repository.WaterRepository
import com.hydratrack.utils.ApiResult
import com.hydratrack.widget.HydraWidget
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val user: UserDto? = null,
    val today: TodayResponse? = null,
    val stats: UserStats? = null,
    val feed: List<FeedEntryDto> = emptyList(),
    val isAdding: Boolean = false,
    val justAdded: Boolean = false,
)

class HomeViewModel(
    private val userRepository: UserRepository,
    private val waterRepository: WaterRepository,
    private val groupRepository: GroupRepository,
    private val app: Application,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(isLoading = it.user == null, error = null) }
        viewModelScope.launch {
            val userDeferred = async { userRepository.getMe() }
            val todayDeferred = async { waterRepository.getToday() }
            val statsDeferred = async { userRepository.getStats() }
            val feedDeferred = async { groupRepository.myFeed() }

            val userResult = userDeferred.await()
            val todayResult = todayDeferred.await()
            val statsResult = statsDeferred.await()
            val feedResult = feedDeferred.await()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    user = (userResult as? ApiResult.Success)?.data ?: state.user,
                    today = (todayResult as? ApiResult.Success)?.data ?: state.today,
                    stats = (statsResult as? ApiResult.Success)?.data ?: state.stats,
                    feed = (feedResult as? ApiResult.Success)?.data ?: state.feed,
                    error = (userResult as? ApiResult.Error)?.message
                        ?: (todayResult as? ApiResult.Error)?.message,
                )
            }
            (todayResult as? ApiResult.Success)?.data?.let { today ->
                updateWidget(today)
            }
        }
    }

    fun addWater(amountMl: Int) {
        if (amountMl <= 0) return
        _uiState.update { it.copy(isAdding = true) }
        viewModelScope.launch {
            when (val outcome = waterRepository.addWaterOrQueue(amountMl)) {
                is AddWaterOutcome.Synced -> {
                    _uiState.update {
                        it.copy(isAdding = false, today = outcome.today, justAdded = true)
                    }
                    updateWidget(outcome.today)
                    refreshStats()
                }
                is AddWaterOutcome.Queued -> {
                    SyncWorker.enqueue(app)
                    _uiState.update { state ->
                        state.copy(
                            isAdding = false,
                            today = state.today?.copy(
                                totalMl = state.today.totalMl + amountMl,
                            ),
                            error = "Sem internet — registro salvo e será sincronizado",
                        )
                    }
                }
                is AddWaterOutcome.Failed ->
                    _uiState.update { it.copy(isAdding = false, error = outcome.message) }
            }
        }
    }

    fun updateDailyGoal(goalMl: Int) {
        if (goalMl < 500 || goalMl > 10000) return
        viewModelScope.launch {
            val result = userRepository.updateMe(
                com.hydratrack.model.UpdateUserRequest(dailyGoalMl = goalMl),
            )
            if (result is ApiResult.Success) {
                _uiState.update { it.copy(user = result.data) }
                load()
            }
        }
    }

    fun toggleLike(logId: Int) {
        _uiState.update { state ->
            state.copy(
                feed = state.feed.map { entry ->
                    if (entry.logId == logId) {
                        entry.copy(
                            likedByMe = !entry.likedByMe,
                            likeCount = entry.likeCount + if (entry.likedByMe) -1 else 1,
                        )
                    } else entry
                },
            )
        }
        viewModelScope.launch {
            val result = groupRepository.toggleLike(logId)
            if (result is ApiResult.Success) {
                _uiState.update { state ->
                    state.copy(
                        feed = state.feed.map { entry ->
                            if (entry.logId == logId) {
                                entry.copy(
                                    likedByMe = result.data.liked,
                                    likeCount = result.data.likeCount,
                                )
                            } else entry
                        },
                    )
                }
            }
        }
    }

    fun incrementCommentCount(logId: Int) {
        _uiState.update { state ->
            state.copy(
                feed = state.feed.map { entry ->
                    if (entry.logId == logId) {
                        entry.copy(commentCount = entry.commentCount + 1)
                    } else entry
                },
            )
        }
    }

    fun consumeJustAdded() {
        _uiState.update { it.copy(justAdded = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun refreshStats() {
        viewModelScope.launch {
            val result = userRepository.getStats()
            if (result is ApiResult.Success) {
                _uiState.update { it.copy(stats = result.data) }
            }
        }
    }

    private suspend fun updateWidget(today: TodayResponse) {
        try {
            (app as? HydraTrackApp)?.container?.tokenManager
                ?.saveTodayProgress(today.totalMl, today.goalMl)
            HydraWidget.refresh(app)
        } catch (_: Exception) {
        }
    }
}
