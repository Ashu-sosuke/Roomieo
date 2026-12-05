package com.roomieo.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.model.UserRole
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoleSelectionUiState(
    val selectedRole: UserRole? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val canProceed: Boolean
        get() = selectedRole != null && !isLoading
}

sealed interface RoleSelectionNavigationEvent {
    data class NavigateToProfileOnboarding(val role: UserRole) : RoleSelectionNavigationEvent
}

class RoleSelectionViewModel(
    private val authRepository: AuthRepository = MockAuthRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoleSelectionUiState())
    val uiState: StateFlow<RoleSelectionUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<RoleSelectionNavigationEvent>()
    val navigationEvent: SharedFlow<RoleSelectionNavigationEvent> = _navigationEvent.asSharedFlow()

    fun onSelectRole(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role, errorMessage = null) }
    }

    fun submitRole() {
        val role = _uiState.value.selectedRole ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = authRepository.selectRole(role)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess {
                _navigationEvent.emit(RoleSelectionNavigationEvent.NavigateToProfileOnboarding(role))
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
            }
        }
    }
}
