package com.roomieo.app.feature.auth

import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.model.AuthSessionState
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.feature.onboarding.AgeConfirmationUiState
import com.roomieo.app.feature.onboarding.RoleSelectionUiState
import com.roomieo.app.feature.onboarding.onboardingSlides
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class AuthOnboardingTest {

    private lateinit var authRepository: MockAuthRepository

    @Before
    fun setup() {
        authRepository = MockAuthRepository()
    }

    // ==========================================
    // 1. Phone Number Validation Tests
    // ==========================================
    @Test
    fun phoneValidation_acceptsTenDigitsOnly() {
        val validState = LoginUiState(phoneNumber = "9876543210")
        assertTrue("Valid 10-digit number should pass validation", validState.isPhoneValid)
        assertTrue("Submit should be enabled when valid and consent checked", validState.canSubmit)

        val shortState = LoginUiState(phoneNumber = "98765")
        assertFalse("Number shorter than 10 digits should fail", shortState.isPhoneValid)
        assertFalse("Submit should be disabled for short number", shortState.canSubmit)

        val noConsentState = LoginUiState(phoneNumber = "9876543210", isConsentChecked = false)
        assertTrue(noConsentState.isPhoneValid)
        assertFalse("Submit should be disabled if consent is unchecked", noConsentState.canSubmit)
    }

    @Test
    fun authRepository_sendOtp_succeedsForTenDigits() = runBlocking {
        val result = authRepository.sendOtp("9876543210")
        assertTrue(result.isSuccess)
        assertTrue(authRepository.sessionState.value is AuthSessionState.OtpSent)

        val invalidResult = authRepository.sendOtp("123")
        assertTrue(invalidResult.isFailure)
    }

    // ==========================================
    // 2. OTP Validation Tests
    // ==========================================
    @Test
    fun otpValidation_checksSixDigits() {
        val completeState = OtpUiState(otp = "123456")
        assertTrue("6-digit code should be recognized as complete", completeState.isOtpComplete)

        val incompleteState = OtpUiState(otp = "1234")
        assertFalse("4-digit code should be incomplete", incompleteState.isOtpComplete)
    }

    @Test
    fun authRepository_verifyOtp_acceptsDemoOtp() = runBlocking {
        authRepository.sendOtp("9876543210")

        // Valid Demo OTP
        val validResult = authRepository.verifyOtp("9876543210", MockAuthRepository.DEMO_OTP)
        assertTrue("Demo OTP 123456 must succeed", validResult.isSuccess)
        assertTrue(authRepository.sessionState.value is AuthSessionState.AgeRequired)

        // Invalid OTP
        val invalidResult = authRepository.verifyOtp("9876543210", "000000")
        assertTrue("Wrong OTP must fail", invalidResult.isFailure)
    }

    // ==========================================
    // 3. Age Validation (18+) Tests
    // ==========================================
    @Test
    fun ageValidation_allowsEighteenAndOlder() = runBlocking {
        val dobAdult = LocalDate.now().minusYears(21)
        val adultResult = authRepository.confirmAge(dobAdult)
        assertTrue("User age 21 must be eligible", adultResult.isSuccess)
        assertTrue(authRepository.sessionState.value is AuthSessionState.RoleRequired)
    }

    @Test
    fun ageValidation_blocksUnderEighteen() = runBlocking {
        val dobMinor = LocalDate.now().minusYears(16)
        val minorResult = authRepository.confirmAge(dobMinor)
        assertTrue("User age 16 must be blocked", minorResult.isFailure)
    }

    @Test
    fun ageConfirmationUiState_handlesUnder18State() {
        val minorState = AgeConfirmationUiState(
            day = "01",
            month = "01",
            year = "${LocalDate.now().year - 16}",
            calculatedAge = 16,
            isUnder18 = true,
            isEligible = false
        )
        assertTrue("Should indicate under 18", minorState.isUnder18)
        assertFalse("Under 18 user must not be eligible", minorState.isEligible)

        val adultState = AgeConfirmationUiState(
            day = "01",
            month = "01",
            year = "${LocalDate.now().year - 20}",
            calculatedAge = 20,
            isUnder18 = false,
            isEligible = true
        )
        assertFalse(adultState.isUnder18)
        assertTrue(adultState.isEligible)
    }

    // ==========================================
    // 4. Role Selection Tests
    // ==========================================
    @Test
    fun roleSelection_supportsHostAndSeeker() = runBlocking {
        val hostState = RoleSelectionUiState(selectedRole = UserRole.HOST)
        assertTrue(hostState.canProceed)
        assertEquals(UserRole.HOST, hostState.selectedRole)

        val seekerState = RoleSelectionUiState(selectedRole = UserRole.SEEKER)
        assertTrue(seekerState.canProceed)
        assertEquals(UserRole.SEEKER, seekerState.selectedRole)

        val unselectedState = RoleSelectionUiState(selectedRole = null)
        assertFalse("Cannot proceed without selecting a role", unselectedState.canProceed)

        // Select Host in Repository
        authRepository.selectRole(UserRole.HOST)
        val session = authRepository.sessionState.value
        assertTrue(session is AuthSessionState.Authenticated)
        assertEquals(UserRole.HOST, (session as AuthSessionState.Authenticated).role)
    }

    // ==========================================
    // 5. Demo Mode Bypass Tests
    // ==========================================
    @Test
    fun demoMode_authenticatesDirectly() = runBlocking {
        authRepository.enterDemoMode()
        val session = authRepository.sessionState.value
        assertTrue(session is AuthSessionState.Authenticated)
        val authenticated = session as AuthSessionState.Authenticated
        assertTrue("Demo user should be flagged as demo", authenticated.isDemoUser)
        assertTrue("Demo user should be verified", authenticated.isVerified)
        assertEquals(MockAuthRepository.DEMO_PHONE, authenticated.phoneNumber)
    }

    // ==========================================
    // 6. Onboarding Carousel Page Content
    // ==========================================
    @Test
    fun onboardingSlides_containsFourCoreSlides() {
        assertEquals("Onboarding must have exactly 4 slides", 4, onboardingSlides.size)
        assertEquals("Meet your kind of people", onboardingSlides[0].title)
        assertEquals("Your vibe matters", onboardingSlides[1].title)
        assertEquals("Find a space together", onboardingSlides[2].title)
        assertEquals("Safer connections", onboardingSlides[3].title)
    }
}
