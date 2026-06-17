package com.madhusiri.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint
import com.madhusiri.model.Hive
import com.madhusiri.model.HiveStatus
import com.madhusiri.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HiveUiState(
    val allHives: List<Hive> = emptyList(),
    val myHives: List<Hive> = emptyList(),
    val selectedHive: Hive? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null
)

class HiveViewModel : ViewModel() {

    private val repo = FirebaseRepository()

    private val _uiState = MutableStateFlow(HiveUiState())
    val uiState: StateFlow<HiveUiState> = _uiState.asStateFlow()

    init {
        loadAllHives()
        loadMyHives()
    }

    private fun loadAllHives() {
        viewModelScope.launch {
            repo.getAllHivesFlow().collect { hives ->
                _uiState.value = _uiState.value.copy(allHives = hives)
            }
        }
    }

    private fun loadMyHives() {
        viewModelScope.launch {
            repo.getMyHivesFlow().collect { hives ->
                _uiState.value = _uiState.value.copy(myHives = hives)
            }
        }
    }

    fun loadHive(hiveId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val hive = repo.getHive(hiveId)
            _uiState.value = _uiState.value.copy(isLoading = false, selectedHive = hive)
        }
    }

    fun addHive(
        name: String, lat: Double, lng: Double,
        village: String, colonyCount: Int, notes: String,
        ownerName: String
    ) {
        val uid = repo.currentUserId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val hive = Hive(
                ownerId = uid,
                ownerName = ownerName,
                name = name,
                location = GeoPoint(lat, lng),
                village = village,
                colonyCount = colonyCount,
                notes = notes
            )
            repo.addHive(hive)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, success = "Hive added successfully!"
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, error = e.message
                    )
                }
        }
    }

    fun updateHive(hive: Hive) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repo.updateHive(hive.copy(updatedAt = Timestamp.now()))
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, success = "Hive updated!"
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun updateHiveStatus(hiveId: String, status: HiveStatus) {
        viewModelScope.launch {
            val hive = repo.getHive(hiveId) ?: return@launch
            repo.updateHive(hive.copy(status = status, updatedAt = Timestamp.now()))
        }
    }

    fun deleteHive(hiveId: String) {
        viewModelScope.launch {
            repo.deleteHive(hiveId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(success = "Hive removed.")
                }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, success = null)
    }
}
