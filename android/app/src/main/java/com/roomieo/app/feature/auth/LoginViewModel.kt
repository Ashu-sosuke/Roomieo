package com.roomieo.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.data.repository.MockAuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val phoneNumber: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isConsentChecked: Boolean = true
) {
    val isPhoneValid: Boolean
        get() = phoneNumber.length == 10 && phoneNumber.all { it.isDigit() }

    val canSubmit: Boolean
        get() = isPhoneValid && isConsentChecked && !isLoading
}

sealed interface LoginNavigationEvent {
    data class NavigateToOtp(val phoneNumber: String) : LoginNavigationEvent
    data object NavigateToDemoMode : LoginNavigationEvent
}

class LoginViewModel(
    private val authRepository: AuthRepository = MockAuthRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<LoginNavigationEvent>()
    val navigationEvent: SharedFlow<LoginNavigationEvent> = _navigationEvent.asSharedFlow()

    fun onPhoneNumberChange(input: String) {
        val filtered = input.filter { it.isDigit() }.take(10)
        _uiState.update {
            it.copy(
                phoneNumber = filtered,
                errorMessage = null
            )
        }
    }

    fun onConsentChange(checked: Boolean) {
        _uiState.update { it.copy(isConsentChecked = checked) }
    }

    fun submitPhone() {
        val phone = _uiState.value.phoneNumber
        if (phone.length != 10) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid 10-digit mobile number") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.sendOtp(phone)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess {
                _navigationEvent.emit(LoginNavigationEvent.NavigateToOtp(phone))
            }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to send OTP") }
            }
        }
    }

    fun onEnterDemoMode() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.enterDemoMode()
            _uiState.update { it.copy(isLoading = false) }
            _navigationEvent.emit(LoginNavigationEvent.NavigateToDemoMode)
        }
    }
}
