package com.hydratrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.model.GroupDto
import com.hydratrack.model.RankingEntryDto
import com.hydratrack.repository.GroupRepository
import com.hydratrack.utils.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RankingUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val groups: List<GroupDto> = emptyList(),
    val selectedGroup: GroupDto? = null,
    val period: String = "daily",
    val entries: List<RankingEntryDto> = emptyList(),
)

class RankingViewModel(private val groupRepository: GroupRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RankingUiState())
    val uiState: StateFlow<RankingUiState> = _uiState.asStateFlow()

    fun load(preferredGroupId: Int? = null) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = groupRepository.myGroups()) {
                is ApiResult.Success -> {
                    val groups = result.data
                    val selected = groups.firstOrNull { it.id == preferredGroupId }
                        ?: _uiState.value.selectedGroup?.let { current ->
                            groups.firstOrNull { it.id == current.id }
                        }
                        ?: groups.firstOrNull()
                    _uiState.update { it.copy(groups = groups, selectedGroup = selected) }
                    if (selected != null) {
                        loadRanking()
                    } else {
                        _uiState.update { it.copy(isLoading = false, entries = emptyList()) }
                    }
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun selectGroup(group: GroupDto) {
        _uiState.update { it.copy(selectedGroup = group) }
        loadRanking()
    }

    fun selectPeriod(period: String) {
        _uiState.update { it.copy(period = period) }
        loadRanking()
    }

    private fun loadRanking() {
        val group = _uiState.value.selectedGroup ?: return
        val period = _uiState.value.period
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = groupRepository.ranking(group.id, period)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, entries = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}
