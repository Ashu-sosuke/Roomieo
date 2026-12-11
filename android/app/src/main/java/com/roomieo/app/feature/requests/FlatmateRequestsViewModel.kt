package com.roomieo.app.feature.requests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.DiscoverRepository
import com.roomieo.app.core.data.repository.MockDiscoverRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.data.repository.ProfileRepository
import com.roomieo.app.core.model.DiscoverFilters
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.FoodPreference
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.RoomType
import com.roomieo.app.core.model.StayDuration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class FlatmateRequestItem(
    val id: String,
    val requesterName: String,
    val requesterAge: Int,
    val requesterGender: Gender,
    val avatarResId: Int?,
    val isVerified: Boolean,
    val occupation: String,
    val city: String,
    val preferredArea: String,
    val budget: Int,
    val stayDuration: StayDuration,
    val roomRequirement: RoomType,
    val foodPreference: FoodPreference,
    val note: String,
    val profileId: String? = null
)

data class FlatmateRequestsUiState(
    val requests: List<FlatmateRequestItem> = emptyList(),
    val isLoading: Boolean = false,
    val isCreateSheetOpen: Boolean = false,
    val draftArea: String = "Rajpur Road",
    val draftBudget: Int = 10000,
    val draftDuration: StayDuration = StayDuration.MONTHS_6_12,
    val draftRoomType: RoomType = RoomType.PRIVATE,
    val draftNote: String = ""
)

class FlatmateRequestsViewModel(
    private val discoverRepository: DiscoverRepository = MockDiscoverRepository.instance,
    private val profileRepository: ProfileRepository = MockProfileRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlatmateRequestsUiState())
    val uiState: StateFlow<FlatmateRequestsUiState> = _uiState.asStateFlow()

    init {
        loadRequests()
    }

    fun loadRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = discoverRepository.getProfiles(DiscoverFilters())
            val items = result.getOrDefault(emptyList()).take(10).map { p ->
                toRequestItem(p)
            }
            _uiState.update { it.copy(requests = items, isLoading = false) }
        }
    }

    fun openCreateSheet() = _uiState.update { it.copy(isCreateSheetOpen = true) }
    fun closeCreateSheet() = _uiState.update { it.copy(isCreateSheetOpen = false) }
    fun updateDraftArea(area: String) = _uiState.update { it.copy(draftArea = area) }
    fun updateDraftBudget(budget: Int) = _uiState.update { it.copy(draftBudget = budget) }
    fun updateDraftDuration(dur: StayDuration) = _uiState.update { it.copy(draftDuration = dur) }
    fun updateDraftRoomType(room: RoomType) = _uiState.update { it.copy(draftRoomType = room) }
    fun updateDraftNote(note: String) = _uiState.update { it.copy(draftNote = note) }

    fun publishRequest() {
        val state = _uiState.value
        val me = profileRepository.currentProfile.value
        if (state.draftArea.isBlank()) return

        val newReq = FlatmateRequestItem(
            id = "req-${UUID.randomUUID()}",
            requesterName = me.fullName.ifBlank { "You" },
            requesterAge = me.age,
            requesterGender = me.gender,
            avatarResId = me.avatarResId,
            isVerified = true,
            occupation = me.occupation.ifBlank { "Member" },
            city = me.city,
            preferredArea = state.draftArea.trim(),
            budget = state.draftBudget,
            stayDuration = state.draftDuration,
            roomRequirement = state.draftRoomType,
            foodPreference = me.lifestyle.food ?: FoodPreference.VEGETARIAN,
            note = state.draftNote.ifBlank { "Looking for a compatible same-gender flatmate." }
        )

        _uiState.update {
            it.copy(
                requests = listOf(newReq) + it.requests,
                isCreateSheetOpen = false,
                draftNote = ""
            )
        }
    }

    private fun toRequestItem(p: DiscoverProfile): FlatmateRequestItem {
        return FlatmateRequestItem(
            id = "req-${p.id}",
            requesterName = p.fullName,
            requesterAge = p.age,
            requesterGender = p.gender,
            avatarResId = p.avatarResId,
            isVerified = p.isVerified,
            occupation = "${p.occupation} • ${p.collegeOrWorkplace}",
            city = p.city,
            preferredArea = p.area,
            budget = p.flatDetails?.rentShare ?: p.monthlyBudget,
            stayDuration = p.stayDuration,
            roomRequirement = p.flatDetails?.roomType ?: RoomType.PRIVATE,
            foodPreference = p.foodPreference,
            note = p.shortBio,
            profileId = p.id
        )
    }
}
