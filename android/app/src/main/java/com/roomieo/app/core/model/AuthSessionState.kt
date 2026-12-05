package com.roomieo.app.core.model

import java.time.LocalDate

sealed interface AuthSessionState {
    data object Unauthenticated : AuthSessionState
    data class OtpSent(val phoneNumber: String) : AuthSessionState
    data class AgeRequired(val phoneNumber: String) : AuthSessionState
    data class RoleRequired(val phoneNumber: String, val birthDate: LocalDate) : AuthSessionState
    data class Authenticated(
        val userId: String,
        val phoneNumber: String,
        val role: UserRole,
        val isVerified: Boolean = false,
        val isDemoUser: Boolean = false
    ) : AuthSessionState
}
