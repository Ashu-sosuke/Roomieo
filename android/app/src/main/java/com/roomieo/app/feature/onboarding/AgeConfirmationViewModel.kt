package com.roomieo.app.feature.onboarding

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
import java.time.LocalDate
import java.time.Period

data class AgeConfirmationUiState(
    val day: String = "",
    val month: String = "",
    val year: String = "",
    val calculatedAge: Int? = null,
    val isUnder18: Boolean = false,
    val isEligible: Boolean = false,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
) {
    val isCompleteDateEntered: Boolean
        get() = day.length in 1..2 && month.length in 1..2 && year.length == 4
}

sealed interface AgeConfirmationNavigationEvent {
    data object NavigateToRoleSelection : AgeConfirmationNavigationEvent
}

class AgeConfirmationViewModel(
    private val authRepository: AuthRepository = MockAuthRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgeConfirmationUiState())
    val uiState: StateFlow<AgeConfirmationUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<AgeConfirmationNavigationEvent>()
    val navigationEvent: SharedFlow<AgeConfirmationNavigationEvent> = _navigationEvent.asSharedFlow()

    fun onDateChanged(day: String, month: String, year: String) {
        val cleanDay = day.filter { it.isDigit() }.take(2)
        val cleanMonth = month.filter { it.isDigit() }.take(2)
        val cleanYear = year.filter { it.isDigit() }.take(4)

        var age: Int? = null
        var under18 = false
        var eligible = false
        var error: String? = null

        if (cleanDay.isNotEmpty() && cleanMonth.isNotEmpty() && cleanYear.length == 4) {
            try {
                val d = cleanDay.toInt()
                val m = cleanMonth.toInt()
                val y = cleanYear.toInt()

                if (m in 1..12 && d in 1..31 && y in 1920..LocalDate.now().year) {
                    val dob = LocalDate.of(y, m, d)
                    val years = Period.between(dob, LocalDate.now()).years
                    age = years
                    if (years >= 18) {
                        eligible = true
                        under18 = false
                    } else {
                        eligible = false
                        under18 = true
                    }
                } else {
                    error = "Please enter a valid calendar date"
                }
            } catch (e: Exception) {
                error = "Please enter a valid calendar date"
            }
        }

        _uiState.update {
            it.copy(
                day = cleanDay,
                month = cleanMonth,
                year = cleanYear,
                calculatedAge = age,
                isUnder18 = under18,
                isEligible = eligible,
                errorMessage = error
            )
        }
    }

    fun confirmAge() {
        val state = _uiState.value
        if (!state.isEligible || state.calculatedAge == null) return

        try {
            val dob = LocalDate.of(state.year.toInt(), state.month.toInt(), state.day.toInt())
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                val result = authRepository.confirmAge(dob)
                _uiState.update { it.copy(isLoading = false) }

                result.onSuccess {
                    _navigationEvent.emit(AgeConfirmationNavigationEvent.NavigateToRoleSelection)
                }.onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = "Invalid date of birth") }
        }
    }
}
