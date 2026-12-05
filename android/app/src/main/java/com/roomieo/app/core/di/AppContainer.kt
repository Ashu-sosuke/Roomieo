package com.roomieo.app.core.di

import android.content.Context
import com.roomieo.app.core.data.remote.RemoteAuthRepository
import com.roomieo.app.core.data.remote.RemoteDiscoverRepository
import com.roomieo.app.core.data.remote.RemoteListingRepository
import com.roomieo.app.core.data.remote.RemoteMatchRepository
import com.roomieo.app.core.data.remote.RemoteProfileRepository
import com.roomieo.app.core.data.remote.RemoteSwipeRepository
import com.roomieo.app.core.data.remote.RemoteVerificationRepository
import com.roomieo.app.core.data.repository.AuthRepository
import com.roomieo.app.core.data.repository.DiscoverRepository
import com.roomieo.app.core.data.repository.ListingRepository
import com.roomieo.app.core.data.repository.MatchRepository
import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.data.repository.MockDiscoverRepository
import com.roomieo.app.core.data.repository.MockListingRepository
import com.roomieo.app.core.data.repository.MockMatchRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.data.repository.MockSwipeRepository
import com.roomieo.app.core.data.repository.MockVerificationRepository
import com.roomieo.app.core.data.repository.ProfileRepository
import com.roomieo.app.core.data.repository.SwipeRepository
import com.roomieo.app.core.data.repository.VerificationRepository
import com.roomieo.app.core.network.HttpUrlConnectionApiClient
import com.roomieo.app.core.network.InMemoryTokenStore
import com.roomieo.app.core.network.RoomieoApiClient
import com.roomieo.app.core.network.RoomieoApiConfig
import com.roomieo.app.core.network.SharedPreferencesTokenStore
import com.roomieo.app.core.network.TokenStore

object AppContainer {

    val config: RoomieoApiConfig = RoomieoApiConfig()

    var tokenStore: TokenStore = InMemoryTokenStore()
        private set

    var apiClient: RoomieoApiClient = HttpUrlConnectionApiClient(config, tokenStore)
        private set

    private var remoteAuth: RemoteAuthRepository? = null
    private var remoteProfile: RemoteProfileRepository? = null
    private var remoteDiscover: RemoteDiscoverRepository? = null
    private var remoteSwipe: RemoteSwipeRepository? = null
    private var remoteMatch: RemoteMatchRepository? = null
    private var remoteListing: RemoteListingRepository? = null
    private var remoteVerification: RemoteVerificationRepository? = null

    fun init(context: Context) {
        tokenStore = SharedPreferencesTokenStore(context.applicationContext)
        apiClient = HttpUrlConnectionApiClient(config, tokenStore)
        remoteAuth = RemoteAuthRepository(apiClient, config, tokenStore)
        remoteProfile = RemoteProfileRepository(apiClient)
        remoteDiscover = RemoteDiscoverRepository(apiClient)
        remoteSwipe = RemoteSwipeRepository(apiClient)
        remoteMatch = RemoteMatchRepository(apiClient)
        remoteListing = RemoteListingRepository(apiClient)
        remoteVerification = RemoteVerificationRepository(apiClient)
    }

    val isLiveBackendActive: Boolean
        get() = !tokenStore.isDemoMode && tokenStore.accessToken != null

    val authRepository: AuthRepository
        get() = if (isLiveBackendActive) remoteAuth ?: MockAuthRepository.instance else MockAuthRepository.instance

    val profileRepository: ProfileRepository
        get() = if (isLiveBackendActive) remoteProfile ?: MockProfileRepository.instance else MockProfileRepository.instance

    val discoverRepository: DiscoverRepository
        get() = if (isLiveBackendActive) remoteDiscover ?: MockDiscoverRepository.instance else MockDiscoverRepository.instance

    val swipeRepository: SwipeRepository
        get() = if (isLiveBackendActive) remoteSwipe ?: MockSwipeRepository.instance else MockSwipeRepository.instance

    val matchRepository: MatchRepository
        get() = if (isLiveBackendActive) remoteMatch ?: MockMatchRepository.instance else MockMatchRepository.instance

    val listingRepository: ListingRepository
        get() = if (isLiveBackendActive) remoteListing ?: MockListingRepository.instance else MockListingRepository.instance

    val verificationRepository: VerificationRepository
        get() = if (isLiveBackendActive) remoteVerification ?: MockVerificationRepository.instance else MockVerificationRepository.instance
}
