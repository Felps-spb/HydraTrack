package com.hydratrack.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hydratrack.HydraTrackApp
import com.hydratrack.notifications.SyncWorker
import com.hydratrack.repository.AddWaterOutcome
import com.hydratrack.repository.WaterRepository
import com.hydratrack.utils.ImageUtils
import com.hydratrack.widget.HydraWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class AddWaterUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
    val queued: Boolean = false,
    val addedMl: Int = 0,
    val totalTodayMl: Int = 0,
    val goalMl: Int = 2000,
)

class AddWaterViewModel(
    private val waterRepository: WaterRepository,
    private val app: Application,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddWaterUiState())
    val uiState: StateFlow<AddWaterUiState> = _uiState.asStateFlow()

    fun addWater(amountMl: Int, photoFile: File? = null) {
        if (amountMl <= 0) {
            _uiState.update { it.copy(error = "Informe uma quantidade válida") }
            return
        }
        if (amountMl > 5000) {
            _uiState.update { it.copy(error = "Máximo de 5000 ml por registro") }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val uploadFile = photoFile?.let { file ->
                withContext(Dispatchers.IO) {
                    try {
                        val compressed = File(file.parentFile, "upload_${file.name}")
                        ImageUtils.compress(file, compressed)
                    } catch (_: Exception) {
                        file
                    }
                }
            }
            when (val outcome = waterRepository.addWaterOrQueue(amountMl, uploadFile)) {
                is AddWaterOutcome.Synced -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            success = true,
                            addedMl = amountMl,
                            totalTodayMl = outcome.today.totalMl,
                            goalMl = outcome.today.goalMl,
                        )
                    }
                    try {
                        (app as? HydraTrackApp)?.container?.tokenManager
                            ?.saveTodayProgress(outcome.today.totalMl, outcome.today.goalMl)
                        HydraWidget.refresh(app)
                    } catch (_: Exception) {
                    }
                }
                is AddWaterOutcome.Queued -> {
                    SyncWorker.enqueue(app)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            success = true,
                            queued = true,
                            addedMl = amountMl,
                        )
                    }
                }
                is AddWaterOutcome.Failed ->
                    _uiState.update { it.copy(isLoading = false, error = outcome.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
