package com.roomieo.app.feature.profile.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.data.repository.MockVerificationRepository
import com.roomieo.app.core.data.repository.ProfileRepository
import com.roomieo.app.core.data.repository.VerificationRepository
import com.roomieo.app.core.model.AuthSessionState
import com.roomieo.app.core.model.CleanlinessLevel
import com.roomieo.app.core.model.CookingPreference
import com.roomieo.app.core.model.DrinkingPreference
import com.roomieo.app.core.model.FlatmateFilterPreferences
import com.roomieo.app.core.model.FoodPreference
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.GuestPolicy
import com.roomieo.app.core.model.LifestylePreferences
import com.roomieo.app.core.model.PetPreference
import com.roomieo.app.core.model.RoomType
import com.roomieo.app.core.model.SleepSchedule
import com.roomieo.app.core.model.SmokingPreference
import com.roomieo.app.core.model.StayDetails
import com.roomieo.app.core.model.StayDuration
import com.roomieo.app.core.model.StayType
import com.roomieo.app.core.model.UserProfile
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.core.model.VerificationInfo
import com.roomieo.app.core.model.VerificationStatus
import com.roomieo.app.core.model.VerificationType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ProfileOnboardingUiState(
    val currentStep: Int = 1,
    val totalSteps: Int = 6,
    val role: UserRole = UserRole.SEEKER,

    // Step 1: Basic Info
    val avatarEmoji: String = "👨‍💻",
    val fullName: String = "",
    val age: String = "22",
    val gender: Gender? = Gender.MALE,
    val collegeOrWorkplace: String = "Graphic Era University",
    val occupation: String = "Software Engineering Student",
    val city: String = "Dehradun",
    val locality: String = "Rajpur Road",

    // Step 2: About Me
    val bio: String = "Friendly and clean. Looking for a peaceful flatmate to share rent and occasional weekend cooking.",
    val selectedInterests: Set<String> = setOf("Fitness", "Tech", "Travel", "Music"),
    val selectedLookingForVibe: Set<String> = setOf("Friendly flatmate", "Peaceful environment"),

    // Step 3: Lifestyle
    val food: FoodPreference? = FoodPreference.VEGETARIAN,
    val smoking: SmokingPreference? = SmokingPreference.NEVER,
    val drinking: DrinkingPreference? = DrinkingPreference.NEVER,
    val sleepSchedule: SleepSchedule? = SleepSchedule.NIGHT_OWL,
    val cleanliness: CleanlinessLevel? = CleanlinessLevel.VERY_TIDY,
    val guests: GuestPolicy? = GuestPolicy.OCCASIONALLY,
    val pets: PetPreference? = PetPreference.OKAY_WITH_PETS,
    val cooking: CookingPreference? = CookingPreference.CAN_COOK,

    // Step 4: Stay Details
    val moveInDate: String = "Immediate",
    val stayDuration: StayDuration = StayDuration.MONTHS_6_12,
    val monthlyBudget: Int = 10000,
    val lookingForRoom: RoomType = RoomType.PRIVATE,
    val stayType: StayType = StayType.LONG_TERM,

    // Step 5: Preferences
    val preferredGender: String = "Any",
    val preferredAreas: Set<String> = setOf("Rajpur Road", "Jakhan"),
    val minBudget: Int = 6000,
    val maxBudget: Int = 15000,
    val prefFood: String = "No preference",
    val prefSmoking: String = "Non-smoker only",
    val prefPets: String = "No preference",
    val prefSleep: String = "No preference",

    // Step 6: Verification
    val verificationMethod: VerificationType = VerificationType.COLLEGE_ID,
    val institutionName: String = "Graphic Era Hill University",
    val collegeDocPlaceholder: String = "mock_student_id.pdf",
    val workEmail: String = "aarav@techstartup.in",
    val linkedInUrl: String = "https://linkedin.com/in/aarav-sharma-demo",
    val verificationStatus: VerificationStatus = VerificationStatus.NOT_VERIFIED,

    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isStep1Valid: Boolean
        get() = fullName.isNotBlank() &&
                (age.toIntOrNull() ?: 0) >= 18 &&
                gender != null &&
                city.isNotBlank() &&
                locality.isNotBlank()

    val isStep2Valid: Boolean
        get() = bio.isNotBlank() && bio.length <= 250 && selectedInterests.isNotEmpty()

    val isStep3Valid: Boolean
        get() = food != null && smoking != null && sleepSchedule != null

    val isStep4Valid: Boolean
        get() = monthlyBudget > 0

    val isStep5Valid: Boolean
        get() = true // Preferences are optional / defaulted

    val isStep6Valid: Boolean
        get() = true // Can complete or submit verification

    val canProceedCurrentStep: Boolean
        get() = when (currentStep) {
            1 -> isStep1Valid
            2 -> isStep2Valid
            3 -> isStep3Valid
            4 -> isStep4Valid
            5 -> isStep5Valid
            6 -> isStep6Valid
            else -> false
        }
}

sealed interface ProfileOnboardingNavigationEvent {
    data object NavigateBackToRoleSelection : ProfileOnboardingNavigationEvent
    data class NavigateToCompletionSuccess(val profile: UserProfile) : ProfileOnboardingNavigationEvent
}

class ProfileOnboardingViewModel(
    private val profileRepository: ProfileRepository = MockProfileRepository.instance,
    private val verificationRepository: VerificationRepository = MockVerificationRepository.instance,
    private val authRepository: AuthRepository = MockAuthRepository.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileOnboardingUiState())
    val uiState: StateFlow<ProfileOnboardingUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<ProfileOnboardingNavigationEvent>()
    val navigationEvent: SharedFlow<ProfileOnboardingNavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        // Sync role from auth session
        val currentSession = authRepository.sessionState.value
        if (currentSession is AuthSessionState.Authenticated) {
            _uiState.update { it.copy(role = currentSession.role) }
        }
    }

    // ==========================================
    // STEP 1 UPDATES
    // ==========================================
    fun onAvatarChanged(emoji: String) = _uiState.update { it.copy(avatarEmoji = emoji) }
    fun onFullNameChanged(name: String) = _uiState.update { it.copy(fullName = name, errorMessage = null) }
    fun onAgeChanged(age: String) = _uiState.update { it.copy(age = age.filter { it.isDigit() }.take(2), errorMessage = null) }
    fun onGenderChanged(gender: Gender) = _uiState.update { it.copy(gender = gender) }
    fun onCollegeOrWorkplaceChanged(org: String) = _uiState.update { it.copy(collegeOrWorkplace = org) }
    fun onOccupationChanged(occ: String) = _uiState.update { it.copy(occupation = occ) }
    fun onCityChanged(city: String) = _uiState.update { it.copy(city = city) }
    fun onLocalityChanged(loc: String) = _uiState.update { it.copy(locality = loc) }

    // ==========================================
    // STEP 2 UPDATES
    // ==========================================
    fun onBioChanged(bio: String) {
        if (bio.length <= 250) {
            _uiState.update { it.copy(bio = bio) }
        }
    }

    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val set = state.selectedInterests.toMutableSet()
            if (set.contains(interest)) set.remove(interest) else set.add(interest)
            state.copy(selectedInterests = set)
        }
    }

    fun toggleLookingForVibe(vibe: String) {
        _uiState.update { state ->
            val set = state.selectedLookingForVibe.toMutableSet()
            if (set.contains(vibe)) set.remove(vibe) else set.add(vibe)
            state.copy(selectedLookingForVibe = set)
        }
    }

    // ==========================================
    // STEP 3 UPDATES
    // ==========================================
    fun onFoodChanged(food: FoodPreference) = _uiState.update { it.copy(food = food) }
    fun onSmokingChanged(smoking: SmokingPreference) = _uiState.update { it.copy(smoking = smoking) }
    fun onDrinkingChanged(drinking: DrinkingPreference) = _uiState.update { it.copy(drinking = drinking) }
    fun onSleepScheduleChanged(sleep: SleepSchedule) = _uiState.update { it.copy(sleepSchedule = sleep) }
    fun onCleanlinessChanged(clean: CleanlinessLevel) = _uiState.update { it.copy(cleanliness = clean) }
    fun onGuestsChanged(guests: GuestPolicy) = _uiState.update { it.copy(guests = guests) }
    fun onPetsChanged(pets: PetPreference) = _uiState.update { it.copy(pets = pets) }
    fun onCookingChanged(cooking: CookingPreference) = _uiState.update { it.copy(cooking = cooking) }

    // ==========================================
    // STEP 4 UPDATES
    // ==========================================
    fun onMoveInDateChanged(date: String) = _uiState.update { it.copy(moveInDate = date) }
    fun onStayDurationChanged(duration: StayDuration) = _uiState.update { it.copy(stayDuration = duration) }
    fun onMonthlyBudgetChanged(budget: Int) = _uiState.update { it.copy(monthlyBudget = budget) }
    fun onLookingForRoomChanged(room: RoomType) = _uiState.update { it.copy(lookingForRoom = room) }
    fun onStayTypeChanged(type: StayType) = _uiState.update { it.copy(stayType = type) }

    // ==========================================
    // STEP 5 UPDATES
    // ==========================================
    fun onPreferredGenderChanged(gender: String) = _uiState.update { it.copy(preferredGender = gender) }
    fun togglePreferredArea(area: String) {
        _uiState.update { state ->
            val set = state.preferredAreas.toMutableSet()
            if (set.contains(area)) set.remove(area) else set.add(area)
            state.copy(preferredAreas = set)
        }
    }
    fun onBudgetRangeChanged(min: Int, max: Int) = _uiState.update { it.copy(minBudget = min, maxBudget = max) }
    fun onPrefFoodChanged(food: String) = _uiState.update { it.copy(prefFood = food) }
    fun onPrefSmokingChanged(smoking: String) = _uiState.update { it.copy(prefSmoking = smoking) }
    fun onPrefPetsChanged(pets: String) = _uiState.update { it.copy(prefPets = pets) }
    fun onPrefSleepChanged(sleep: String) = _uiState.update { it.copy(prefSleep = sleep) }

    // ==========================================
    // STEP 6 UPDATES
    // ==========================================
    fun onVerificationMethodChanged(method: VerificationType) = _uiState.update { it.copy(verificationMethod = method) }
    fun onInstitutionNameChanged(name: String) = _uiState.update { it.copy(institutionName = name) }
    fun onWorkEmailChanged(email: String) = _uiState.update { it.copy(workEmail = email) }
    fun onLinkedInUrlChanged(url: String) = _uiState.update { it.copy(linkedInUrl = url) }

    fun submitMockVerification() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            val result = when (state.verificationMethod) {
                VerificationType.COLLEGE_ID -> verificationRepository.submitCollegeId(state.institutionName, state.collegeDocPlaceholder)
                VerificationType.WORK_EMAIL -> verificationRepository.submitWorkEmail(state.workEmail)
                VerificationType.LINKEDIN -> verificationRepository.submitLinkedIn(state.linkedInUrl)
            }
            result.onSuccess { info ->
                _uiState.update { it.copy(isLoading = false, verificationStatus = info.status) }
            }
        }
    }

    // ==========================================
    // NAVIGATION
    // ==========================================
    fun onNextStep() {
        val state = _uiState.value
        if (!state.canProceedCurrentStep) return

        if (state.currentStep < state.totalSteps) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1) }
        } else {
            // Completed all steps
            saveAndCompleteProfile()
        }
    }

    fun onPrevStep() {
        val state = _uiState.value
        if (state.currentStep > 1) {
            _uiState.update { it.copy(currentStep = it.currentStep - 1) }
        } else {
            viewModelScope.launch {
                _navigationEvent.emit(ProfileOnboardingNavigationEvent.NavigateBackToRoleSelection)
            }
        }
    }

    fun onSaveAndContinueLater() {
        saveAndCompleteProfile()
    }

    private fun saveAndCompleteProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            val profile = buildProfileFromState(state)
            profileRepository.saveProfile(profile)
            _uiState.update { it.copy(isLoading = false) }
            _navigationEvent.emit(ProfileOnboardingNavigationEvent.NavigateToCompletionSuccess(profile))
        }
    }

    private fun buildProfileFromState(state: ProfileOnboardingUiState): UserProfile {
        return UserProfile(
            id = UUID.randomUUID().toString(),
            fullName = state.fullName.ifBlank { "Aarav Sharma" },
            age = state.age.toIntOrNull() ?: 22,
            gender = state.gender ?: Gender.MALE,
            collegeOrWorkplace = state.collegeOrWorkplace,
            occupation = state.occupation,
            city = state.city,
            locality = state.locality.ifBlank { "Rajpur Road" },
            avatarEmoji = state.avatarEmoji,
            bio = state.bio,
            interests = state.selectedInterests,
            lookingForVibe = state.selectedLookingForVibe,
            lifestyle = LifestylePreferences(
                food = state.food,
                smoking = state.smoking,
                drinking = state.drinking,
                sleepSchedule = state.sleepSchedule,
                cleanliness = state.cleanliness,
                guests = state.guests,
                pets = state.pets,
                cooking = state.cooking
            ),
            stayDetails = StayDetails(
                moveInDate = state.moveInDate,
                stayDuration = state.stayDuration,
                monthlyBudget = state.monthlyBudget,
                lookingForRoom = state.lookingForRoom,
                stayType = state.stayType
            ),
            preferences = FlatmateFilterPreferences(
                preferredGender = state.preferredGender,
                preferredAreas = state.preferredAreas,
                minBudget = state.minBudget,
                maxBudget = state.maxBudget,
                foodPreference = state.prefFood,
                smokingPreference = state.prefSmoking,
                petPreference = state.prefPets,
                sleepSchedulePreference = state.prefSleep
            ),
            verification = VerificationInfo(
                method = state.verificationMethod,
                status = state.verificationStatus,
                institutionName = state.institutionName,
                workEmail = state.workEmail,
                linkedInUrl = state.linkedInUrl
            ),
            role = state.role
        )
    }
}
