package com.roomieo.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.data.repository.ListingRepository
import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.data.repository.MockListingRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.data.repository.MockVerificationRepository
import com.roomieo.app.core.data.repository.ProfileRepository
import com.roomieo.app.core.data.repository.VerificationRepository
import com.roomieo.app.core.model.HostListing
import com.roomieo.app.core.model.UserProfile
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.core.model.VerificationInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileTabUiState(
    val profile: UserProfile = MockProfileRepository.instance.currentProfile.value,
    val listing: HostListing? = null,
    val verification: VerificationInfo = VerificationInfo(),
    val isLoading: Boolean = false
) {
    val completionPercentage: Int
        get() = profile.calculateCompletionPercentage().coerceAtLeast(65)
}

class ProfileTabViewModel(
    private val profileRepository: ProfileRepository = MockProfileRepository.instance,
    private val listingRepository: ListingRepository = MockListingRepository.instance,
    private val verificationRepository: VerificationRepository = MockVerificationRepository.instance,
    private val authRepository: AuthRepository = MockAuthRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileTabUiState())
    val uiState: StateFlow<ProfileTabUiState> = _uiState.asStateFlow()

    init {
        observeState()
    }

    private fun observeState() {
        viewModelScope.launch {
            combine(
                profileRepository.currentProfile,
                listingRepository.myListing,
                verificationRepository.verificationInfo
            ) { profile, listing, verification ->
                ProfileTabUiState(
                    profile = profile,
                    listing = listing,
                    verification = verification,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun switchRole() {
        viewModelScope.launch {
            val currentRole = _uiState.value.profile.role
            val newRole = if (currentRole == UserRole.HOST) UserRole.SEEKER else UserRole.HOST
            authRepository.selectRole(newRole)
            profileRepository.updateProfile { it.copy(role = newRole) }
        }
    }
}
