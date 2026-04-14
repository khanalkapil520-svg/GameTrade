package com.example.myfirstapp.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapp.model.User
import com.example.myfirstapp.model.UserRole
import com.example.myfirstapp.service.AuthService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val currentUser: User? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authService = AuthService(application)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun register(name: String, email: String, password: String, role: UserRole) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Please fill in all fields")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            val result = authService.register(name, email, password, role)

            _uiState.value = result.fold(
                onSuccess = {
                    AuthUiState(successMessage = "Registration successful. Please log in.")
                },
                onFailure = {
                    AuthUiState(errorMessage = it.message)
                }
            )
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email and password are required")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            val result = authService.login(email, password)

            _uiState.value = result.fold(
                onSuccess = { user ->
                    AuthUiState(currentUser = user)
                },
                onFailure = {
                    AuthUiState(errorMessage = it.message)
                }
            )
        }
    }

    fun updateProfile(user: User) {
        viewModelScope.launch {
            val result = authService.updateUser(user)

            _uiState.value = result.fold(
                onSuccess = { updatedUser ->
                    _uiState.value.copy(
                        currentUser = updatedUser,
                        successMessage = "Profile updated"
                    )
                },
                onFailure = {
                    _uiState.value.copy(errorMessage = it.message)
                }
            )
        }
    }

    fun logout() {
        _uiState.value = AuthUiState()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}
