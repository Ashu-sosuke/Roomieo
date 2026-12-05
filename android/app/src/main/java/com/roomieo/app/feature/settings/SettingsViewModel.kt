package com.roomieo.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.data.repository.DiscoverRepository
import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.data.repository.MockDiscoverRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.data.repository.MockSafetySettingsRepository
import com.roomieo.app.core.data.repository.ProfileRepository
import com.roomieo.app.core.data.repository.SafetySettingsRepository
import com.roomieo.app.core.di.AppContainer
import com.roomieo.app.core.model.AuthSessionState
import com.roomieo.app.core.model.UserRole
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class SettingsUiState(
    val maskedPhone: String = "+91 ******3210",
    val notificationsEnabled: Boolean = true,
    val girlsOnlyMode: Boolean = false,
    val currentRole: UserRole = UserRole.SEEKER,
    val isDarkMode: Boolean = false,
    val blockedCount: Int = 0,
    val reportCount: Int = 0,
    val isLiveBackend: Boolean = false,
    val apiBaseUrl: String = AppContainer.config.apiBaseUrl,
    val backendHealthStatus: String? = null
)

sealed interface SettingsNavigationEvent {
    data object AccountDeletedNavigateToLogin : SettingsNavigationEvent
}

class SettingsViewModel(
    private val safetySettingsRepository: SafetySettingsRepository = MockSafetySettingsRepository.instance,
    private val discoverRepository: DiscoverRepository = MockDiscoverRepository.instance,
    private val profileRepository: ProfileRepository = MockProfileRepository.instance,
    private val authRepository: AuthRepository = MockAuthRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState

    private val _navigationEvent = MutableSharedFlow<SettingsNavigationEvent>()
    val navigationEvent: SharedFlow<SettingsNavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            combine(
                safetySettingsRepository.isDarkMode,
                safetySettingsRepository.notificationsEnabled,
                discoverRepository.filters,
                profileRepository.currentProfile,
                discoverRepository.blockedUserIds,
                safetySettingsRepository.reportHistory
            ) { values ->
                val dark = values[0] as Boolean?
                val notif = values[1] as Boolean
                val filters = values[2] as com.roomieo.app.core.model.DiscoverFilters
                val profile = values[3] as com.roomieo.app.core.model.UserProfile
                val blocked = values[4] as Set<*>
                val reports = values[5] as List<*>

                val phone = when (val session = authRepository.sessionState.value) {
                    is AuthSessionState.Authenticated -> {
                        val last4 = session.phoneNumber.takeLast(4).ifEmpty { "3210" }
                        "+91 ******$last4"
                    }
                    else -> "+91 ******3210"
                }

                SettingsUiState(
                    maskedPhone = phone,
                    notificationsEnabled = notif,
                    girlsOnlyMode = filters.girlsOnlyMode,
                    currentRole = profile.role,
                    isDarkMode = dark ?: false,
                    blockedCount = blocked.size,
                    reportCount = reports.size,
                    isLiveBackend = AppContainer.isLiveBackendActive,
                    apiBaseUrl = AppContainer.config.apiBaseUrl,
                    backendHealthStatus = _uiState.value.backendHealthStatus
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        safetySettingsRepository.setNotificationsEnabled(enabled)
    }

    fun toggleGirlsOnlyMode(enabled: Boolean) {
        val current = discoverRepository.filters.value
        discoverRepository.updateFilters(current.copy(girlsOnlyMode = enabled))
    }

    fun toggleDarkMode(enabled: Boolean) {
        safetySettingsRepository.setDarkMode(enabled)
    }

    fun switchRole() {
        viewModelScope.launch {
            val current = profileRepository.currentProfile.value.role
            val next = if (current == UserRole.HOST) UserRole.SEEKER else UserRole.HOST
            authRepository.selectRole(next)
            profileRepository.updateProfile { it.copy(role = next) }
        }
    }

    fun checkBackendHealth() {
        _uiState.value = _uiState.value.copy(backendHealthStatus = "Checking...")
        viewModelScope.launch {
            val result = AppContainer.apiClient.checkHealth()
            val statusText = result.fold(
                onSuccess = { "Connected: $it" },
                onFailure = { "Offline (${it.message ?: "unreachable"})" }
            )
            _uiState.value = _uiState.value.copy(backendHealthStatus = statusText)
        }
    }

    fun deleteAccountMock() {
        viewModelScope.launch {
            authRepository.signOut()
            _navigationEvent.emit(SettingsNavigationEvent.AccountDeletedNavigateToLogin)
        }
    }
}
