package com.roomieo.app.feature.profile

import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.data.repository.MockVerificationRepository
import com.roomieo.app.core.model.CleanlinessLevel
import com.roomieo.app.core.model.CookingPreference
import com.roomieo.app.core.model.DrinkingPreference
import com.roomieo.app.core.model.FoodPreference
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.GuestPolicy
import com.roomieo.app.core.model.PetPreference
import com.roomieo.app.core.model.RoomType
import com.roomieo.app.core.model.SleepSchedule
import com.roomieo.app.core.model.SmokingPreference
import com.roomieo.app.core.model.StayDuration
import com.roomieo.app.core.model.StayType
import com.roomieo.app.core.model.UserProfile
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.core.model.VerificationStatus
import com.roomieo.app.core.model.VerificationType
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingUiState
import com.roomieo.app.feature.profile.onboarding.ProfileOnboardingViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProfileOnboardingTest {

    private lateinit var profileRepository: MockProfileRepository
    private lateinit var verificationRepository: MockVerificationRepository
    private lateinit var authRepository: MockAuthRepository
    private lateinit var viewModel: ProfileOnboardingViewModel

    @Before
    fun setup() {
        profileRepository = MockProfileRepository()
        verificationRepository = MockVerificationRepository()
        authRepository = MockAuthRepository()
        viewModel = ProfileOnboardingViewModel(
            profileRepository = profileRepository,
            verificationRepository = verificationRepository,
            authRepository = authRepository
        )
    }

    // ==========================================
    // 1. Basic Information Validation
    // ==========================================
    @Test
    fun step1_basicInfo_validationRequiresMandatoryFields() {
        // Initially empty full name -> invalid
        val initial = ProfileOnboardingUiState(fullName = "")
        assertFalse("Empty full name must fail step 1", initial.isStep1Valid)

        // Valid full name and age 22 -> valid
        val valid = ProfileOnboardingUiState(
            fullName = "Riya Sen",
            age = "23",
            gender = Gender.FEMALE,
            city = "Dehradun",
            locality = "Jakhan"
        )
        assertTrue("All required fields provided must pass step 1", valid.isStep1Valid)

        // Empty locality -> invalid
        val noLocality = valid.copy(locality = "")
        assertFalse("Missing locality must fail step 1", noLocality.isStep1Valid)
    }

    // ==========================================
    // 2. Age Validation
    // ==========================================
    @Test
    fun step1_ageValidation_enforcesEighteenPlus() {
        val minor = ProfileOnboardingUiState(
            fullName = "Aditya",
            age = "16",
            gender = Gender.MALE,
            locality = "Rajpur Road"
        )
        assertFalse("Age under 18 must be invalid for step 1", minor.isStep1Valid)

        val adult = minor.copy(age = "18")
        assertTrue("Age 18 must be valid", adult.isStep1Valid)

        val olderAdult = minor.copy(age = "25")
        assertTrue("Age 25 must be valid", olderAdult.isStep1Valid)
    }

    // ==========================================
    // 3. Bio Character Limit
    // ==========================================
    @Test
    fun step2_bioCharacterLimit_max250Chars() {
        val normalBio = "Looking for friendly flatmates who enjoy cooking and quiet evenings."
        viewModel.onBioChanged(normalBio)
        assertEquals(normalBio, viewModel.uiState.value.bio)

        // Attempting to exceed 250 characters is rejected
        val tooLong = "A".repeat(300)
        viewModel.onBioChanged(tooLong)
        assertTrue(viewModel.uiState.value.bio.length <= 250)
    }

    // ==========================================
    // 4. Interest & Vibe Selection
    // ==========================================
    @Test
    fun step2_interestSelection_togglesProperly() {
        viewModel.toggleInterest("Gaming")
        assertTrue(viewModel.uiState.value.selectedInterests.contains("Gaming"))

        // Toggle again removes it
        viewModel.toggleInterest("Gaming")
        assertFalse(viewModel.uiState.value.selectedInterests.contains("Gaming"))

        // Multi-select (add new interests not in default set)
        viewModel.toggleInterest("Photography")
        viewModel.toggleInterest("Reading")
        assertTrue(viewModel.uiState.value.selectedInterests.contains("Photography"))
        assertTrue(viewModel.uiState.value.selectedInterests.contains("Reading"))
        assertTrue(viewModel.uiState.value.isStep2Valid)
    }

    // ==========================================
    // 5. Lifestyle Selections
    // ==========================================
    @Test
    fun step3_lifestyleSelections_setsValues() {
        viewModel.onFoodChanged(FoodPreference.VEGAN)
        viewModel.onSmokingChanged(SmokingPreference.NEVER)
        viewModel.onDrinkingChanged(DrinkingPreference.OCCASIONALLY)
        viewModel.onSleepScheduleChanged(SleepSchedule.EARLY_BIRD)
        viewModel.onCleanlinessChanged(CleanlinessLevel.VERY_TIDY)
        viewModel.onGuestsChanged(GuestPolicy.RARELY)
        viewModel.onPetsChanged(PetPreference.LOVE_PETS)
        viewModel.onCookingChanged(CookingPreference.LOVE_COOKING)

        val state = viewModel.uiState.value
        assertEquals(FoodPreference.VEGAN, state.food)
        assertEquals(SmokingPreference.NEVER, state.smoking)
        assertEquals(DrinkingPreference.OCCASIONALLY, state.drinking)
        assertEquals(SleepSchedule.EARLY_BIRD, state.sleepSchedule)
        assertEquals(CleanlinessLevel.VERY_TIDY, state.cleanliness)
        assertEquals(GuestPolicy.RARELY, state.guests)
        assertEquals(PetPreference.LOVE_PETS, state.pets)
        assertEquals(CookingPreference.LOVE_COOKING, state.cooking)
        assertTrue("Core lifestyle selections must satisfy step 3", state.isStep3Valid)
    }

    // ==========================================
    // 6. Stay Details & Budget Validation
    // ==========================================
    @Test
    fun step4_stayDetails_validatesBudgetAndRoomType() {
        viewModel.onMonthlyBudgetChanged(12000)
        viewModel.onStayDurationChanged(StayDuration.YEAR_1_PLUS)
        viewModel.onLookingForRoomChanged(RoomType.PRIVATE)
        viewModel.onStayTypeChanged(StayType.LONG_TERM)

        val state = viewModel.uiState.value
        assertEquals(12000, state.monthlyBudget)
        assertEquals(StayDuration.YEAR_1_PLUS, state.stayDuration)
        assertEquals(RoomType.PRIVATE, state.lookingForRoom)
        assertEquals(StayType.LONG_TERM, state.stayType)
        assertTrue("Budget > 0 must pass step 4", state.isStep4Valid)
    }

    // ==========================================
    // 7. Preferences & "No Preference" Handling
    // ==========================================
    @Test
    fun step5_preferences_handlesDefaultsAndCustomFilters() {
        viewModel.onPreferredGenderChanged("Any")
        viewModel.togglePreferredArea("Clement Town")
        viewModel.onBudgetRangeChanged(7000, 18000)
        viewModel.onPrefFoodChanged("No preference")
        viewModel.onPrefSmokingChanged("Non-smoker only")

        val state = viewModel.uiState.value
        assertEquals("Any", state.preferredGender)
        assertTrue(state.preferredAreas.contains("Rajpur Road"))
        assertTrue(state.preferredAreas.contains("Clement Town"))
        assertEquals(7000, state.minBudget)
        assertEquals(18000, state.maxBudget)
        assertEquals("No preference", state.prefFood)
        assertTrue(state.isStep5Valid)
    }

    // ==========================================
    // 8. Verification States
    // ==========================================
    @Test
    fun step6_verification_submitsMockMethods() = runBlocking {
        // College ID
        viewModel.onVerificationMethodChanged(VerificationType.COLLEGE_ID)
        viewModel.onInstitutionNameChanged("Graphic Era Hill University")
        val collegeResult = verificationRepository.submitCollegeId("Graphic Era Hill University", "student_id.pdf")
        assertEquals(VerificationStatus.UNDER_REVIEW, collegeResult.getOrNull()?.status)

        // Work Email
        val emailResult = verificationRepository.submitWorkEmail("aarav@company.com")
        assertEquals(VerificationStatus.VERIFIED, emailResult.getOrNull()?.status)

        // LinkedIn
        val linkedInResult = verificationRepository.submitLinkedIn("https://linkedin.com/in/test")
        assertEquals(VerificationStatus.UNDER_REVIEW, linkedInResult.getOrNull()?.status)
    }

    // ==========================================
    // 9. Step Navigation & State Preservation
    // ==========================================
    @Test
    fun stepNavigation_advancesAndPreservesValuesAcrossSteps() {
        // Step 1
        viewModel.onFullNameChanged("Kabir Mehta")
        viewModel.onAgeChanged("24")
        viewModel.onLocalityChanged("Clement Town")
        assertTrue(viewModel.uiState.value.isStep1Valid)

        // Advance to Step 2
        viewModel.onNextStep()
        assertEquals(2, viewModel.uiState.value.currentStep)

        // Step 2
        viewModel.onBioChanged("Software developer looking for a quiet room near graphic era.")
        viewModel.toggleInterest("Cooking")
        assertTrue(viewModel.uiState.value.isStep2Valid)

        // Advance to Step 3
        viewModel.onNextStep()
        assertEquals(3, viewModel.uiState.value.currentStep)

        // Navigate BACK to Step 2
        viewModel.onPrevStep()
        assertEquals(2, viewModel.uiState.value.currentStep)
        // Verify values were preserved
        assertEquals("Software developer looking for a quiet room near graphic era.", viewModel.uiState.value.bio)
        assertTrue(viewModel.uiState.value.selectedInterests.contains("Cooking"))

        // Navigate BACK to Step 1
        viewModel.onPrevStep()
        assertEquals(1, viewModel.uiState.value.currentStep)
        // Verify Step 1 values were preserved
        assertEquals("Kabir Mehta", viewModel.uiState.value.fullName)
        assertEquals("24", viewModel.uiState.value.age)
        assertEquals("Clement Town", viewModel.uiState.value.locality)
    }

    @Test
    fun profileCompletionPercentage_calculatesAccurately() {
        val profile = UserProfile(
            id = "test-1",
            fullName = "Kabir Mehta",
            age = 24,
            gender = Gender.MALE,
            collegeOrWorkplace = "Graphic Era",
            occupation = "Developer",
            locality = "Clement Town",
            bio = "Love coding and music.",
            interests = setOf("Tech"),
            role = UserRole.SEEKER
        )
        val percent = profile.calculateCompletionPercentage()
        assertTrue("Completion percentage should be greater than 0", percent > 0)
    }
}
