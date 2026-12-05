package com.roomieo.app.feature.listing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.ListingRepository
import com.roomieo.app.core.data.repository.MockListingRepository
import com.roomieo.app.core.model.BathroomType
import com.roomieo.app.core.model.FlatType
import com.roomieo.app.core.model.FurnishedStatus
import com.roomieo.app.core.model.HostListing
import com.roomieo.app.core.model.RoomType
import com.roomieo.app.core.model.StayDuration
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HostListingUiState(
    val listing: HostListing = HostListing(),
    val isPreviewMode: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val isValid: Boolean
        get() = listing.city.isNotBlank() &&
            listing.area.isNotBlank() &&
            listing.addressApproximation.isNotBlank() &&
            listing.rentShare > 0
}

sealed interface HostListingNavigationEvent {
    data object SavedAndNavigateBack : HostListingNavigationEvent
}

class HostListingViewModel(
    private val listingRepository: ListingRepository = MockListingRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HostListingUiState(listing = listingRepository.myListing.value ?: HostListing())
    )
    val uiState: StateFlow<HostListingUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<HostListingNavigationEvent>()
    val navigationEvent: SharedFlow<HostListingNavigationEvent> = _navigationEvent.asSharedFlow()

    fun togglePreviewMode() {
        _uiState.update { it.copy(isPreviewMode = !it.isPreviewMode) }
    }

    fun updateCity(city: String) = updateListing { it.copy(city = city) }
    fun updateArea(area: String) = updateListing { it.copy(area = area) }
    fun updateAddressApprox(addr: String) = updateListing { it.copy(addressApproximation = addr) }
    fun updateTotalRent(rent: String) = updateListing { it.copy(totalRent = rent.filter(Char::isDigit).toIntOrNull() ?: 0) }
    fun updateRentShare(rent: String) = updateListing { it.copy(rentShare = rent.filter(Char::isDigit).toIntOrNull() ?: 0) }
    fun updateDeposit(dep: String) = updateListing { it.copy(deposit = dep.filter(Char::isDigit).toIntOrNull() ?: 0) }
    fun updateAvailableDate(date: String) = updateListing { it.copy(availableDate = date) }
    fun updateStayDuration(duration: StayDuration) = updateListing { it.copy(stayDuration = duration) }
    fun updateRoomType(type: RoomType) = updateListing { it.copy(roomType = type) }
    fun updateFlatType(type: FlatType) = updateListing { it.copy(flatType = type) }
    fun updateNumberOfFlatmates(count: Int) = updateListing { it.copy(numberOfFlatmates = count.coerceIn(1, 8)) }
    fun updateFurnishedStatus(status: FurnishedStatus) = updateListing { it.copy(furnishedStatus = status) }
    fun updateBathrooms(type: BathroomType) = updateListing { it.copy(bathrooms = type) }
    fun updateLandlordRules(rules: String) = updateListing { it.copy(landlordRules = rules) }
    fun updateSocietyRestrictions(rules: String) = updateListing { it.copy(societyRestrictions = rules) }
    fun updateBachelorsAllowed(allowed: Boolean) = updateListing { it.copy(bachelorsAllowed = allowed) }
    fun updateMixedGenderAllowed(allowed: Boolean) = updateListing { it.copy(mixedGenderAllowed = allowed) }
    fun updateNonVegAllowed(allowed: Boolean) = updateListing { it.copy(nonVegAllowed = allowed) }
    fun updateNonVegCookingAllowed(allowed: Boolean) = updateListing { it.copy(nonVegCookingAllowed = allowed) }
    fun updatePetsAllowed(allowed: Boolean) = updateListing { it.copy(petsAllowed = allowed) }

    private inline fun updateListing(transform: (HostListing) -> HostListing) {
        _uiState.update { state ->
            state.copy(listing = transform(state.listing), errorMessage = null)
        }
    }

    fun saveListing() {
        val current = _uiState.value
        if (!current.isValid) {
            _uiState.update { it.copy(errorMessage = "Please fill city, area, approximate address, and valid rent share.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            listingRepository.saveListing(current.listing)
            _uiState.update { it.copy(isSaving = false) }
            _navigationEvent.emit(HostListingNavigationEvent.SavedAndNavigateBack)
        }
    }
}
