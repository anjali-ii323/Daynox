package com.example.daywell.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.daywell.data.repository.AuthRepository
import com.example.daywell.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isCloudAuthEnabled: Boolean = false,
    val resetEmailSent: Boolean = false,
    val resetErrorMessage: String? = null,
    val resetSuccessMessage: String? = null,
    val showForgotPasswordDialog: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isCloudAuthEnabled = authRepository.isCloudAuthEnabled())
    )
    val uiState = _uiState.asStateFlow()

    private val _authSuccessEvent = MutableSharedFlow<User>()
    val authSuccessEvent = _authSuccessEvent.asSharedFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onConfirmPasswordChange(confirm: String) {
        _uiState.update { it.copy(confirmPassword = confirm, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun openForgotPasswordDialog() {
        _uiState.update {
            it.copy(
                showForgotPasswordDialog = true,
                resetEmailSent = false,
                resetErrorMessage = null,
                resetSuccessMessage = null,
                isCloudAuthEnabled = authRepository.isCloudAuthEnabled(),
                errorMessage = null
            )
        }
    }

    fun closeForgotPasswordDialog() {
        _uiState.update {
            it.copy(
                showForgotPasswordDialog = false,
                resetErrorMessage = null,
                resetSuccessMessage = null,
                errorMessage = null
            )
        }
    }

    fun clearResetError() {
        _uiState.update { it.copy(resetErrorMessage = null) }
    }

    fun register() {
        val state = _uiState.value
        val name = state.name.trim()
        val email = state.email.trim()
        val password = state.password
        val confirm = state.confirmPassword

        if (name.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter your full name.") }
            return
        }

        if (!isValidEmail(email)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address.") }
            return
        }

        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }

        if (password != confirm) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.register(name, email, password)
            _uiState.update { it.copy(isLoading = false) }
            result.onSuccess { user ->
                _authSuccessEvent.emit(user)
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.localizedMessage ?: "Registration failed.") }
            }
        }
    }

    fun login() {
        val state = _uiState.value
        val email = state.email.trim()
        val password = state.password

        if (!isValidEmail(email)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address.") }
            return
        }

        if (password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter your password.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.login(email, password)
            _uiState.update { it.copy(isLoading = false) }
            result.onSuccess { user ->
                _authSuccessEvent.emit(user)
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.localizedMessage ?: "Invalid email or password.") }
            }
        }
    }

    fun sendPasswordReset(resetEmail: String, newPassword: String = "") {
        val cleanEmail = resetEmail.trim()
        if (!isValidEmail(cleanEmail)) {
            _uiState.update { it.copy(resetErrorMessage = "Please enter a valid email address.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, resetErrorMessage = null) }
            val result = if (authRepository.isCloudAuthEnabled()) {
                authRepository.sendPasswordReset(cleanEmail)
            } else {
                authRepository.resetLocalPassword(cleanEmail, newPassword)
            }
            _uiState.update { it.copy(isLoading = false) }
            result.onSuccess {
                val successMsg = if (authRepository.isCloudAuthEnabled()) {
                    "A password reset link has been sent to $cleanEmail. Please also check your Spam folder."
                } else {
                    "Your password has been updated for $cleanEmail. You can now log in."
                }
                _uiState.update {
                    it.copy(
                        resetEmailSent = true,
                        resetSuccessMessage = successMsg,
                        resetErrorMessage = null
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(resetErrorMessage = error.localizedMessage ?: "Failed to reset password.")
                }
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
