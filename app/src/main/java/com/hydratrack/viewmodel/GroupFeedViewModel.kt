package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.model.FeedEntryDto
import com.hydratrack.model.GroupDto
import com.hydratrack.repository.GroupRepository
import com.hydratrack.utils.ApiResult
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GroupFeedUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val group: GroupDto? = null,
    val entries: List<FeedEntryDto> = emptyList(),
)

class GroupFeedViewModel(private val groupRepository: GroupRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupFeedUiState())
    val uiState: StateFlow<GroupFeedUiState> = _uiState.asStateFlow()

    fun load(groupId: Int) {
        _uiState.update { it.copy(isLoading = it.group == null, error = null) }
        viewModelScope.launch {
            val groupDeferred = async { groupRepository.groupDetail(groupId) }
            val feedDeferred = async { groupRepository.feed(groupId) }

            val groupResult = groupDeferred.await()
            val feedResult = feedDeferred.await()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    group = (groupResult as? ApiResult.Success)?.data ?: state.group,
                    entries = (feedResult as? ApiResult.Success)?.data ?: state.entries,
                    error = (feedResult as? ApiResult.Error)?.message
                        ?: (groupResult as? ApiResult.Error)?.message,
                )
            }
        }
    }

    fun toggleLike(logId: Int) {
        _uiState.update { state ->
            state.copy(
                entries = state.entries.map { entry ->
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
                        entries = state.entries.map { entry ->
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
                entries = state.entries.map { entry ->
                    if (entry.logId == logId) {
                        entry.copy(commentCount = entry.commentCount + 1)
                    } else entry
                },
            )
        }
    }
}
