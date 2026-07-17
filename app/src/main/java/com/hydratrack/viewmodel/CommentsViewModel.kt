package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.model.CommentDto
import com.hydratrack.repository.GroupRepository
import com.hydratrack.utils.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CommentsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val comments: List<CommentDto> = emptyList(),
    val isSending: Boolean = false,
)

class CommentsViewModel(private val groupRepository: GroupRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CommentsUiState())
    val uiState: StateFlow<CommentsUiState> = _uiState.asStateFlow()

    fun load(logId: Int) {
        _uiState.update { CommentsUiState(isLoading = true) }
        viewModelScope.launch {
            when (val result = groupRepository.comments(logId)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, comments = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun send(logId: Int, text: String, onSent: () -> Unit) {
        if (text.isBlank()) return
        _uiState.update { it.copy(isSending = true) }
        viewModelScope.launch {
            when (val result = groupRepository.addComment(logId, text)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSending = false, comments = it.comments + result.data)
                    }
                    onSent()
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isSending = false, error = result.message) }
            }
        }
    }
}
