package com.madhusiri.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.madhusiri.model.HiveHealthLog
import com.madhusiri.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HealthUiState(
    val logs: List<HiveHealthLog> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null
)

class HiveHealthViewModel : ViewModel() {

    private val repo = FirebaseRepository()

    private val _uiState = MutableStateFlow(HealthUiState())
    val uiState: StateFlow<HealthUiState> = _uiState.asStateFlow()

    init { loadMyLogs() }

    private fun loadMyLogs() {
        viewModelScope.launch {
            repo.getMyHealthLogsFlow().collect { logs ->
                _uiState.value = _uiState.value.copy(logs = logs)
            }
        }
    }

    fun loadLogsForHive(hiveId: String) {
        viewModelScope.launch {
            repo.getHealthLogsFlow(hiveId).collect { logs ->
                _uiState.value = _uiState.value.copy(logs = logs)
            }
        }
    }

    fun addHealthLog(
        hiveId: String,
        queenSeen: Boolean,
        honeyFrames: Int,
        broodFrames: Int,
        beePopulation: Int,
        varroa: Boolean,
        mood: String,
        honeyHarvestedKg: Double,
        notes: String
    ) {
        val uid = repo.currentUserId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val log = HiveHealthLog(
                hiveId = hiveId,
                ownerId = uid,
                date = Timestamp.now(),
                queenSeen = queenSeen,
                honeyFrames = honeyFrames,
                broodFrames = broodFrames,
                beePopulation = beePopulation,
                varroa = varroa,
                mood = mood,
                honeyHarvestedKg = honeyHarvestedKg,
                notes = notes
            )
            repo.addHealthLog(log)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, success = "Health log saved!"
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, error = e.message
                    )
                }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, success = null)
    }
}
