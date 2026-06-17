package com.madhusiri.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madhusiri.model.User
import com.madhusiri.model.UserRole
import com.madhusiri.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: User? = null,
    val error: String? = null
)

class AuthViewModel : ViewModel() {

    private val repo = FirebaseRepository()

    private val _uiState = MutableStateFlow(AuthUiState(isLoggedIn = repo.isLoggedIn))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        if (repo.isLoggedIn) loadCurrentUser()
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val user = repo.getCurrentUser()
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isLoggedIn = user != null,
                currentUser = user
            )
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repo.login(email, password)
                .onSuccess {
                    val user = repo.getCurrentUser()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, isLoggedIn = true, currentUser = user
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, error = e.message ?: "Login failed"
                    )
                }
        }
    }

    fun register(
        email: String, password: String,
        name: String, phone: String,
        role: UserRole, village: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repo.register(email, password, name, phone, role, village)
                .onSuccess {
                    val user = repo.getCurrentUser()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, isLoggedIn = true, currentUser = user
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, error = e.message ?: "Registration failed"
                    )
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _uiState.value = AuthUiState(isLoggedIn = false)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
