package com.roomieo.app.core.data.repository

import com.roomieo.app.core.model.AuthSessionState
import com.roomieo.app.core.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.Period
import java.util.UUID

class MockAuthRepository : AuthRepository {

    private val _sessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Unauthenticated)
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    private var currentPhone: String = ""
    private var currentBirthDate: LocalDate? = null

    companion object {
        const val DEMO_OTP = "123456"
        const val DEMO_PHONE = "9876543210"

        // Singleton instance for in-memory session sharing across ViewModels
        val instance: MockAuthRepository by lazy { MockAuthRepository() }
    }

    override suspend fun sendOtp(phoneNumber: String): Result<Unit> {
        val clean = phoneNumber.filter { it.isDigit() }
        return if (clean.length == 10) {
            currentPhone = clean
            _sessionState.value = AuthSessionState.OtpSent(clean)
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Phone number must be exactly 10 digits"))
        }
    }

    override suspend fun verifyOtp(phoneNumber: String, otp: String): Result<Boolean> {
        return if (otp == DEMO_OTP) {
            _sessionState.value = AuthSessionState.AgeRequired(phoneNumber)
            Result.success(true)
        } else {
            Result.failure(IllegalArgumentException("Invalid verification code. Use $DEMO_OTP for demo."))
        }
    }

    override suspend fun confirmAge(birthDate: LocalDate): Result<Boolean> {
        val age = Period.between(birthDate, LocalDate.now()).years
        return if (age >= 18) {
            currentBirthDate = birthDate
            _sessionState.value = AuthSessionState.RoleRequired(currentPhone, birthDate)
            Result.success(true)
        } else {
            Result.failure(IllegalStateException("You must be 18 or older to use Roomieo."))
        }
    }

    override suspend fun selectRole(role: UserRole): Result<Unit> {
        val phone = currentPhone.ifEmpty { DEMO_PHONE }
        _sessionState.value = AuthSessionState.Authenticated(
            userId = UUID.randomUUID().toString(),
            phoneNumber = phone,
            role = role,
            isVerified = false,
            isDemoUser = false
        )
        return Result.success(Unit)
    }

    override suspend fun enterDemoMode(): Result<Unit> {
        currentPhone = DEMO_PHONE
        currentBirthDate = LocalDate.now().minusYears(22)
        _sessionState.value = AuthSessionState.Authenticated(
            userId = "demo-user-aarav",
            phoneNumber = DEMO_PHONE,
            role = UserRole.SEEKER,
            isVerified = true,
            isDemoUser = true
        )
        return Result.success(Unit)
    }

    override suspend fun signOut() {
        currentPhone = ""
        currentBirthDate = null
        _sessionState.value = AuthSessionState.Unauthenticated
    }
}
