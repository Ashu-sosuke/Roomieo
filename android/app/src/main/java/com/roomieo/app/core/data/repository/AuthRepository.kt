package com.roomieo.app.core.data.repository

import com.roomieo.app.core.model.AuthSessionState
import com.roomieo.app.core.model.UserRole
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

interface AuthRepository {
    val sessionState: StateFlow<AuthSessionState>

    suspend fun sendOtp(phoneNumber: String): Result<Unit>

    suspend fun verifyOtp(phoneNumber: String, otp: String): Result<Boolean>

    suspend fun confirmAge(birthDate: LocalDate): Result<Boolean>

    suspend fun selectRole(role: UserRole): Result<Unit>

    suspend fun enterDemoMode(): Result<Unit>

    suspend fun signOut()
}
