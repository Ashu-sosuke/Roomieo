package com.roomieo.app.feature.profile

import com.roomieo.app.core.data.repository.MockAuthRepository
import com.roomieo.app.core.data.repository.MockDiscoverRepository
import com.roomieo.app.core.data.repository.MockListingRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.data.repository.MockSafetySettingsRepository
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.DiscoverFilters
import com.roomieo.app.core.model.HostListing
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.feature.listing.HostListingUiState
import com.roomieo.app.feature.listing.HostListingViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProfileSettingsSafetyTest {

    private lateinit var authRepository: MockAuthRepository
    private lateinit var profileRepository: MockProfileRepository
    private lateinit var listingRepository: MockListingRepository
    private lateinit var discoverRepository: MockDiscoverRepository
    private lateinit var safetySettingsRepository: MockSafetySettingsRepository

    @Before
    fun setup() {
        authRepository = MockAuthRepository()
        profileRepository = MockProfileRepository()
        listingRepository = MockListingRepository()
        discoverRepository = MockDiscoverRepository()
        safetySettingsRepository = MockSafetySettingsRepository(discoverRepository)
    }

    @Test
    fun roleSwitching_togglesBetweenSeekerAndHost() = runBlocking {
        assertEquals(UserRole.SEEKER, profileRepository.currentProfile.value.role)

        authRepository.selectRole(UserRole.HOST)
        profileRepository.updateProfile { it.copy(role = UserRole.HOST) }
        assertEquals(UserRole.HOST, profileRepository.currentProfile.value.role)

        authRepository.selectRole(UserRole.SEEKER)
        profileRepository.updateProfile { it.copy(role = UserRole.SEEKER) }
        assertEquals(UserRole.SEEKER, profileRepository.currentProfile.value.role)
    }

    @Test
    fun hostListing_validationAndPreviewToggle() {
        val validState = HostListingUiState(listing = HostListing())
        assertTrue(validState.isValid)

        val invalidState = HostListingUiState(listing = HostListing(area = "", rentShare = 0))
        assertFalse("Missing area and zero rent must fail validation", invalidState.isValid)

        val vm = HostListingViewModel(listingRepository)
        assertFalse(vm.uiState.value.isPreviewMode)
        vm.togglePreviewMode()
        assertTrue(vm.uiState.value.isPreviewMode)
    }

    @Test
    fun hostListing_saveUpdatesRepository() = runBlocking {
        val custom = HostListing(area = "Jakhan", rentShare = 11500, petsAllowed = true)
        listingRepository.saveListing(custom)

        val saved = listingRepository.myListing.value
        assertNotNull(saved)
        assertEquals("Jakhan", saved?.area)
        assertEquals(11500, saved?.rentShare)
        assertTrue(saved?.petsAllowed == true)
        assertTrue(saved?.isPublished == true)

        listingRepository.deleteListing()
        assertNull(listingRepository.myListing.value)
    }

    @Test
    fun settings_darkModeAndNotificationsToggle() {
        assertNull(safetySettingsRepository.isDarkMode.value)
        safetySettingsRepository.setDarkMode(true)
        assertEquals(true, safetySettingsRepository.isDarkMode.value)

        safetySettingsRepository.setDarkMode(false)
        assertEquals(false, safetySettingsRepository.isDarkMode.value)

        assertTrue(safetySettingsRepository.notificationsEnabled.value)
        safetySettingsRepository.setNotificationsEnabled(false)
        assertFalse(safetySettingsRepository.notificationsEnabled.value)
    }

    @Test
    fun safety_reportAndUnblockUserFlow() = runBlocking {
        val target = MockDiscoverData.profiles.first()
        discoverRepository.blockOrReportUser(target.id)
        safetySettingsRepository.addReport(target.id, target.fullName, "Fake profile")

        assertEquals(1, safetySettingsRepository.reportHistory.value.size)
        assertTrue(safetySettingsRepository.getBlockedProfiles().any { it.id == target.id })
        assertFalse(discoverRepository.getProfiles(DiscoverFilters()).getOrThrow().any { it.id == target.id })

        // Unblock restores user to Discover
        safetySettingsRepository.unblockUser(target.id)
        assertTrue(safetySettingsRepository.getBlockedProfiles().isEmpty())
        assertTrue(discoverRepository.getProfiles(DiscoverFilters()).getOrThrow().any { it.id == target.id })
    }
}
