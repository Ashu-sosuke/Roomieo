package com.roomieo.app.core.data.remote

import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.model.AuthSessionState
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.core.network.RoomieoApiClient
import com.roomieo.app.core.network.RoomieoApiConfig
import com.roomieo.app.core.network.TokenStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.time.LocalDate
import java.time.Period

class RemoteAuthRepository(
    private val apiClient: RoomieoApiClient,
    private val config: RoomieoApiConfig,
    private val tokenStore: TokenStore
) : AuthRepository {

    private val _sessionState = MutableStateFlow<AuthSessionState>(
        if (tokenStore.accessToken != null && tokenStore.userId != null && !tokenStore.isDemoMode) {
            AuthSessionState.Authenticated(
                userId = tokenStore.userId!!,
                phoneNumber = "",
                role = UserRole.SEEKER,
                isVerified = false,
                isDemoUser = false
            )
        } else {
            AuthSessionState.Unauthenticated
        }
    )
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    private var currentPhone: String = ""
    private var currentBirthDate: LocalDate? = null

    override suspend fun sendOtp(phoneNumber: String): Result<Unit> = runCatching {
        val clean = phoneNumber.filter { it.isDigit() }
        require(clean.length == 10) { "Phone number must be exactly 10 digits" }

        val body = JSONObject().put("phone", "+91$clean")
        apiClient.request(
            method = "POST",
            url = "${config.supabaseUrl}/auth/v1/otp",
            body = body,
            headers = mapOf("apikey" to config.supabaseAnonKey),
            useAuthToken = false
        )
        currentPhone = clean
        tokenStore.isDemoMode = false
        _sessionState.value = AuthSessionState.OtpSent(clean)
    }

    override suspend fun verifyOtp(phoneNumber: String, otp: String): Result<Boolean> = runCatching {
        val clean = phoneNumber.filter { it.isDigit() }
        val body = JSONObject().apply {
            put("phone", "+91$clean")
            put("token", otp)
            put("type", "sms")
        }
        val res = apiClient.request(
            method = "POST",
            url = "${config.supabaseUrl}/auth/v1/verify",
            body = body,
            headers = mapOf("apikey" to config.supabaseAnonKey),
            useAuthToken = false
        )
        val json = JSONObject(res.body)
        tokenStore.accessToken = json.optString("access_token").ifEmpty { null }
        tokenStore.refreshToken = json.optString("refresh_token").ifEmpty { null }
        tokenStore.userId = json.optJSONObject("user")?.optString("id")?.ifEmpty { null }
        tokenStore.isDemoMode = false

        _sessionState.value = AuthSessionState.AgeRequired(clean)
        true
    }

    override suspend fun confirmAge(birthDate: LocalDate): Result<Boolean> = runCatching {
        val age = Period.between(birthDate, LocalDate.now()).years
        check(age >= 18) { "You must be 18 or older to use Roomieo." }
        currentBirthDate = birthDate
        _sessionState.value = AuthSessionState.RoleRequired(currentPhone, birthDate)
        true
    }

    override suspend fun selectRole(role: UserRole): Result<Unit> = runCatching {
        val roleStr = if (role == UserRole.HOST) "host" else "seeker"
        // Best-effort update if profile already exists
        runCatching {
            apiClient.request(
                method = "PUT",
                url = "/v1/profile/me",
                body = JSONObject().put("active_role", roleStr)
            )
        }
        _sessionState.value = AuthSessionState.Authenticated(
            userId = tokenStore.userId ?: "remote-user",
            phoneNumber = currentPhone,
            role = role,
            isVerified = false,
            isDemoUser = false
        )
    }

    override suspend fun enterDemoMode(): Result<Unit> {
        tokenStore.clear()
        tokenStore.isDemoMode = true
        _sessionState.value = AuthSessionState.Authenticated(
            userId = "demo-user-aarav",
            phoneNumber = "9876543210",
            role = UserRole.SEEKER,
            isVerified = true,
            isDemoUser = true
        )
        return Result.success(Unit)
    }

    override suspend fun signOut() {
        tokenStore.clear()
        currentPhone = ""
        currentBirthDate = null
        _sessionState.value = AuthSessionState.Unauthenticated
    }
}
