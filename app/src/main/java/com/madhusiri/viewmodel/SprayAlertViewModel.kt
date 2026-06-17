package com.madhusiri.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint
import com.madhusiri.model.AlertStatus
import com.madhusiri.model.PesticideType
import com.madhusiri.model.SprayAlert
import com.madhusiri.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AlertUiState(
    val activeAlerts: List<SprayAlert> = emptyList(),
    val allAlerts: List<SprayAlert> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null
)

class SprayAlertViewModel : ViewModel() {

    private val repo = FirebaseRepository()

    private val _uiState = MutableStateFlow(AlertUiState())
    val uiState: StateFlow<AlertUiState> = _uiState.asStateFlow()

    init {
        observeActiveAlerts()
        observeAllAlerts()
    }

    private fun observeActiveAlerts() {
        viewModelScope.launch {
            repo.getActiveAlertsFlow().collect { alerts ->
                _uiState.value = _uiState.value.copy(activeAlerts = alerts)
            }
        }
    }

    private fun observeAllAlerts() {
        viewModelScope.launch {
            repo.getAllAlertsFlow().collect { alerts ->
                _uiState.value = _uiState.value.copy(allAlerts = alerts)
            }
        }
    }

    fun sendSprayAlert(
        lat: Double, lng: Double, village: String,
        pesticideType: PesticideType, radiusKm: Double,
        durationHours: Int, notes: String, farmerName: String
    ) {
        val uid = repo.currentUserId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val alert = SprayAlert(
                farmerId = uid,
                farmerName = farmerName,
                location = GeoPoint(lat, lng),
                village = village,
                pesticideType = pesticideType,
                radiusKm = radiusKm,
                scheduledAt = Timestamp.now(),
                durationHours = durationHours,
                notes = notes,
                status = AlertStatus.ACTIVE
            )
            repo.createSprayAlert(alert)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        success = "Spray alert sent! Beekeepers have been notified."
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, error = e.message
                    )
                }
        }
    }

    fun cancelAlert(alertId: String) {
        viewModelScope.launch {
            repo.cancelAlert(alertId)
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, success = null)
    }
}
