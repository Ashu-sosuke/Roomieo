package com.roomieo.app.feature.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.DiscoverRepository
import com.roomieo.app.core.data.repository.MatchRepository
import com.roomieo.app.core.data.repository.MockDiscoverRepository
import com.roomieo.app.core.data.repository.MockMatchRepository
import com.roomieo.app.core.data.repository.MockSafetySettingsRepository
import com.roomieo.app.core.data.repository.MockSwipeRepository
import com.roomieo.app.core.data.repository.SafetySettingsRepository
import com.roomieo.app.core.data.repository.SwipeRepository
import com.roomieo.app.core.model.DiscoverFilters
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.SwipeDirection
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiscoverUiState(
    val profiles: List<DiscoverProfile> = emptyList(),
    val filters: DiscoverFilters = DiscoverFilters(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isFilterSheetOpen: Boolean = false,
    val isNotificationsSheetOpen: Boolean = false,
    val matchedProfile: DiscoverProfile? = null,
    val statusBannerMessage: String? = null
) {
    val currentProfile: DiscoverProfile?
        get() = profiles.firstOrNull()

    val nextProfile: DiscoverProfile?
        get() = profiles.getOrNull(1)

    val activeFilterCount: Int
        get() = filters.activeFilterCount()

    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && profiles.isEmpty()
}

class DiscoverViewModel(
    private val discoverRepository: DiscoverRepository = MockDiscoverRepository.instance,
    private val swipeRepository: SwipeRepository = MockSwipeRepository.instance,
    private val matchRepository: MatchRepository = MockMatchRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DiscoverUiState(filters = discoverRepository.filters.value)
    )
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    init {
        loadProfiles(showLoadingIndicator = true)
    }

    fun loadProfiles(showLoadingIndicator: Boolean = false) {
        viewModelScope.launch {
            if (showLoadingIndicator) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                delay(250)
            } else {
                _uiState.update { it.copy(errorMessage = null) }
            }

            val currentFilters = discoverRepository.filters.value
            val swiped = swipeRepository.swipedProfileIds.value
            val result = discoverRepository.getProfiles(currentFilters)

            result.onSuccess { allMatching ->
                val remaining = allMatching.filter { it.id !in swiped }
                _uiState.update {
                    it.copy(
                        profiles = remaining,
                        filters = currentFilters,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Unable to load profiles"
                    )
                }
            }
        }
    }

    fun swipeCurrentProfile(direction: SwipeDirection) {
        val current = _uiState.value.currentProfile ?: return
        swipeProfile(current, direction)
    }

    fun swipeProfileById(profileId: String, direction: SwipeDirection) {
        val profile = _uiState.value.profiles.firstOrNull { it.id == profileId }
            ?: discoverRepository.getProfileById(profileId)
            ?: return
        swipeProfile(profile, direction)
    }

    private fun swipeProfile(profile: DiscoverProfile, direction: SwipeDirection) {
        // Optimistically remove from deck immediately for snappy animations
        _uiState.update { state ->
            state.copy(
                profiles = state.profiles.filterNot { it.id == profile.id }
            )
        }

        viewModelScope.launch {
            val result = swipeRepository.recordSwipe(profile, direction)
            result.onSuccess { swipeResult ->
                if (swipeResult.isMatch && swipeResult.matchedProfile != null) {
                    matchRepository.addMatch(swipeResult.matchedProfile)
                    _uiState.update {
                        it.copy(matchedProfile = swipeResult.matchedProfile)
                    }
                }
            }
        }
    }

    fun applyFilters(newFilters: DiscoverFilters) {
        discoverRepository.updateFilters(newFilters)
        _uiState.update {
            it.copy(
                filters = newFilters,
                isFilterSheetOpen = false
            )
        }
        loadProfiles(showLoadingIndicator = true)
    }

    fun resetFilters() {
        discoverRepository.resetFilters()
        val defaultFilters = DiscoverFilters()
        _uiState.update {
            it.copy(
                filters = defaultFilters,
                isFilterSheetOpen = false
            )
        }
        loadProfiles(showLoadingIndicator = true)
    }

    fun tryAgainResetDeck() {
        viewModelScope.launch {
            swipeRepository.resetSwipes()
            loadProfiles(showLoadingIndicator = true)
        }
    }

    fun reportAndHideProfile(profileId: String, reason: String) {
        val targetName = discoverRepository.getProfileById(profileId)?.fullName ?: "User"
        discoverRepository.blockOrReportUser(profileId)
        MockSafetySettingsRepository.instance.addReport(profileId, targetName, reason)
        _uiState.update { state ->
            state.copy(
                profiles = state.profiles.filterNot { it.id == profileId },
                statusBannerMessage = "Reported ($reason) and removed from your feed."
            )
        }
    }

    fun openFilterSheet() {
        _uiState.update { it.copy(isFilterSheetOpen = true) }
    }

    fun closeFilterSheet() {
        _uiState.update { it.copy(isFilterSheetOpen = false) }
    }

    fun openNotificationsSheet() {
        _uiState.update { it.copy(isNotificationsSheetOpen = true) }
    }

    fun closeNotificationsSheet() {
        _uiState.update { it.copy(isNotificationsSheetOpen = false) }
    }

    fun dismissMatchModal() {
        _uiState.update { it.copy(matchedProfile = null) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun getProfileById(profileId: String): DiscoverProfile? {
        return discoverRepository.getProfileById(profileId)
    }
}
