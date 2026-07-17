package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.model.GroupDto
import com.hydratrack.repository.GroupRepository
import com.hydratrack.utils.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GroupsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val groups: List<GroupDto> = emptyList(),
    val isSubmitting: Boolean = false,
    val lastCreatedGroup: GroupDto? = null,
)

class GroupsViewModel(private val groupRepository: GroupRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupsUiState())
    val uiState: StateFlow<GroupsUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(isLoading = it.groups.isEmpty(), error = null) }
        viewModelScope.launch {
            when (val result = groupRepository.myGroups()) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, groups = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun createGroup(name: String, dailyGoalMl: Int, durationDays: Int) {
        if (name.isBlank()) {
            _uiState.update { it.copy(error = "Informe o nome do grupo") }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val result = groupRepository.createGroup(name, dailyGoalMl, durationDays)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, lastCreatedGroup = result.data)
                    }
                    load()
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun joinGroup(code: String) {
        if (code.isBlank()) {
            _uiState.update { it.copy(error = "Informe o código do grupo") }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val result = groupRepository.joinGroup(code)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    load()
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun consumeCreatedGroup() {
        _uiState.update { it.copy(lastCreatedGroup = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
