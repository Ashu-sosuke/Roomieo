package com.roomieo.app.core.network

import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.di.AppContainer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteIntegrationTest {

    @Test
    fun tokenStore_managesTokensAndDemoMode() {
        val store = InMemoryTokenStore()
        assertTrue(store.isDemoMode)
        assertNull(store.accessToken)

        store.accessToken = "jwt-token-123"
        store.refreshToken = "refresh-456"
        store.userId = "user-uuid-789"
        store.isDemoMode = false

        assertFalse(store.isDemoMode)
        assertEquals("jwt-token-123", store.accessToken)
        assertEquals("refresh-456", store.refreshToken)
        assertEquals("user-uuid-789", store.userId)

        store.clear()
        assertNull(store.accessToken)
        assertNull(store.refreshToken)
        assertNull(store.userId)
        assertFalse(store.isDemoMode)
    }

    @Test
    fun appContainer_defaultsToMockRepositoriesWhenInDemoMode() {
        assertFalse(AppContainer.isLiveBackendActive)
        assertTrue(AppContainer.authRepository is MockAuthRepository)
    }

    @Test
    fun apiConfig_usesBuildConfigDefaults() {
        val config = AppContainer.config
        assertTrue(config.apiBaseUrl.startsWith("http"))
        assertTrue(config.supabaseUrl.startsWith("http"))
        assertTrue(config.supabaseAnonKey.isNotBlank())
    }

    @Test
    fun apiException_preservesStatusCodeAndErrorCode() {
        val ex = ApiException(
            statusCode = 403,
            errorCode = "VERIFICATION_REQUIRED",
            message = "Profile must be verified."
        )
        assertEquals(403, ex.statusCode)
        assertEquals("VERIFICATION_REQUIRED", ex.errorCode)
        assertEquals("Profile must be verified.", ex.message)
    }
}
