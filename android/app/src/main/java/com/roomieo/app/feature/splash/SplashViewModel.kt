package com.roomieo.app.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.model.AuthSessionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed interface SplashNavigationEvent {
    data object NavigateToOnboarding : SplashNavigationEvent
    data object NavigateToRoleSelection : SplashNavigationEvent
    data object NavigateToMain : SplashNavigationEvent
}

class SplashViewModel(
    private val authRepository: AuthRepository = MockAuthRepository.instance
) : ViewModel() {

    private val _navigationEvent = MutableSharedFlow<SplashNavigationEvent>()
    val navigationEvent: SharedFlow<SplashNavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            // Short branded delay for smooth logo reveal animation
            delay(1200)
            when (val state = authRepository.sessionState.value) {
                is AuthSessionState.Authenticated -> {
                    _navigationEvent.emit(SplashNavigationEvent.NavigateToMain)
                }
                is AuthSessionState.RoleRequired -> {
                    _navigationEvent.emit(SplashNavigationEvent.NavigateToRoleSelection)
                }
                else -> {
                    _navigationEvent.emit(SplashNavigationEvent.NavigateToOnboarding)
                }
            }
        }
    }
}
