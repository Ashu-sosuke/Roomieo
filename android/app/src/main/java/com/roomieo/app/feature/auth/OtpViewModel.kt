package com.roomieo.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.data.repository.MockAuthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OtpUiState(
    val phoneNumber: String = "",
    val otp: String = "",
    val countdownSeconds: Int = 30,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isOtpComplete: Boolean
        get() = otp.length == 6 && otp.all { it.isDigit() }

    val canResend: Boolean
        get() = countdownSeconds <= 0 && !isLoading
}

sealed interface OtpNavigationEvent {
    data object NavigateToAgeGate : OtpNavigationEvent
    data object NavigateBackToLogin : OtpNavigationEvent
}

class OtpViewModel(
    val phoneNumber: String,
    private val authRepository: AuthRepository = MockAuthRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtpUiState(phoneNumber = phoneNumber))
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<OtpNavigationEvent>()
    val navigationEvent: SharedFlow<OtpNavigationEvent> = _navigationEvent.asSharedFlow()

    private var countdownJob: Job? = null

    init {
        startCountdown()
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            _uiState.update { it.copy(countdownSeconds = 30) }
            for (sec in 29 downTo 0) {
                delay(1000)
                _uiState.update { it.copy(countdownSeconds = sec) }
            }
        }
    }

    fun onOtpChange(newOtp: String) {
        val filtered = newOtp.filter { it.isDigit() }.take(6)
        _uiState.update {
            it.copy(
                otp = filtered,
                errorMessage = null
            )
        }
    }

    fun onDigitEntered(index: Int, char: Char) {
        if (!char.isDigit()) return
        val current = _uiState.value.otp.padEnd(6, ' ').toCharArray()
        current[index] = char
        val cleaned = String(current).trimEnd()
        onOtpChange(cleaned)
    }

    fun verifyOtp() {
        val otp = _uiState.value.otp
        if (otp.length != 6) {
            _uiState.update { it.copy(errorMessage = "Please enter the full 6-digit code") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.verifyOtp(phoneNumber, otp)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess {
                _navigationEvent.emit(OtpNavigationEvent.NavigateToAgeGate)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        errorMessage = error.message ?: "Invalid code. Use ${MockAuthRepository.DEMO_OTP} for demo."
                    )
                }
            }
        }
    }

    fun resendOtp() {
        if (!_uiState.value.canResend) return

        viewModelScope.launch {
            authRepository.sendOtp(phoneNumber)
            _uiState.update { it.copy(errorMessage = null) }
            startCountdown()
        }
    }

    fun onChangePhone() {
        viewModelScope.launch {
            _navigationEvent.emit(OtpNavigationEvent.NavigateBackToLogin)
        }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
    }
}
