package com.roomieo.app.feature.discover

import com.roomieo.app.core.data.repository.MockDiscoverRepository
import com.roomieo.app.core.data.repository.MockProfileRepository
import com.roomieo.app.core.data.repository.MockSwipeRepository
import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.CookingRuleFilter
import com.roomieo.app.core.model.DiscoverFilters
import com.roomieo.app.core.model.FoodPreference
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.SmokingPreference
import com.roomieo.app.core.model.SwipeDirection
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DiscoverTest {

    private lateinit var profileRepository: MockProfileRepository
    private lateinit var discoverRepository: MockDiscoverRepository
    private lateinit var swipeRepository: MockSwipeRepository

    @Before
    fun setup() {
        profileRepository = MockProfileRepository()
        discoverRepository = MockDiscoverRepository(profileRepository = profileRepository)
        swipeRepository = MockSwipeRepository()
    }

    @Test
    fun mockDiscoverData_hasAtLeastTwentyDiverseProfiles() {
        val profiles = MockDiscoverData.profiles
        assertTrue("Mock data must contain at least 20 profiles", profiles.size >= 20)
        assertTrue("Should contain verified profiles", profiles.any { it.isVerified })
        assertTrue("Should contain both Hosts and Seekers", profiles.map { it.role }.distinct().size == 2)
        assertTrue("Should contain multiple food preferences", profiles.map { it.foodPreference }.distinct().size >= 4)
        assertTrue("Should contain girls-only profiles", profiles.any { it.girlsOnly })
    }

    @Test
    fun sameGender_maleUserOnlySeesMaleProfiles() = runBlocking {
        profileRepository.updateProfile { it.copy(gender = Gender.MALE) }
        val result = discoverRepository.getProfiles(DiscoverFilters()).getOrThrow()

        assertTrue(result.isNotEmpty())
        assertTrue("Male user must only discover male profiles", result.all { it.gender == Gender.MALE })
    }

    @Test
    fun filters_girlsOnlyMode_forFemaleUser_excludesNonFemaleProfiles() = runBlocking {
        profileRepository.updateProfile { it.copy(gender = Gender.FEMALE) }
        val filters = DiscoverFilters(girlsOnlyMode = true)
        val result = discoverRepository.getProfiles(filters).getOrThrow()

        assertTrue("Girls-only mode should return female profiles", result.isNotEmpty())
        assertTrue(
            "Every returned profile must be Female",
            result.all { it.gender == Gender.FEMALE }
        )
    }

    @Test
    fun filters_areaAndBudget_filtersAccurately() = runBlocking {
        val filters = DiscoverFilters(
            selectedAreas = setOf("Jakhan"),
            minBudget = 10000,
            maxBudget = 13000
        )
        val result = discoverRepository.getProfiles(filters).getOrThrow()

        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.area == "Jakhan" })
        assertTrue(result.all {
            val budget = it.flatDetails?.rentShare ?: it.monthlyBudget
            budget in 10000..13000
        })
    }

    @Test
    fun filters_foodAndSmoking_filtersAccurately() = runBlocking {
        val filters = DiscoverFilters(
            foodPreferences = setOf(FoodPreference.VEGETARIAN, FoodPreference.JAIN),
            smokingPreferences = setOf(SmokingPreference.NEVER),
            cookingRule = CookingRuleFilter.VEG_ONLY
        )
        val result = discoverRepository.getProfiles(filters).getOrThrow()

        assertTrue(result.isNotEmpty())
        assertTrue(result.all {
            it.foodPreference == FoodPreference.VEGETARIAN || it.foodPreference == FoodPreference.JAIN
        })
        assertTrue(result.all { it.smoking == SmokingPreference.NEVER })
    }

    @Test
    fun filters_activeFilterCount_andReset_workProperly() {
        val defaultFilters = DiscoverFilters()
        assertEquals(0, defaultFilters.activeFilterCount())

        val customFilters = DiscoverFilters(
            selectedAreas = setOf("Jakhan"),
            girlsOnlyMode = true,
            bachelorsAllowedOnly = true,
            minBudget = 6000
        )
        assertEquals(4, customFilters.activeFilterCount())

        discoverRepository.updateFilters(customFilters)
        assertEquals(4, discoverRepository.filters.value.activeFilterCount())

        discoverRepository.resetFilters()
        assertEquals(0, discoverRepository.filters.value.activeFilterCount())
    }

    @Test
    fun swipe_likeOnMutualProfile_createsMatch() = runBlocking {
        val mutualCandidate = MockDiscoverData.profiles.first { it.likesCurrentUser }
        val nonMutualCandidate = MockDiscoverData.profiles.first { !it.likesCurrentUser }

        val matchResult = swipeRepository.recordSwipe(mutualCandidate, SwipeDirection.LIKE).getOrThrow()
        assertTrue("Swiping LIKE on mutual candidate must create a match", matchResult.isMatch)
        assertNotNull(matchResult.matchedProfile)
        assertTrue(swipeRepository.matchedProfiles.value.any { it.id == mutualCandidate.id })

        val skipResult = swipeRepository.recordSwipe(nonMutualCandidate, SwipeDirection.SKIP).getOrThrow()
        assertFalse("Swiping SKIP must never create a match", skipResult.isMatch)
        assertTrue(swipeRepository.swipedProfileIds.value.contains(mutualCandidate.id))
        assertTrue(swipeRepository.swipedProfileIds.value.contains(nonMutualCandidate.id))
    }

    @Test
    fun swipe_resetSwipes_restoresDeck() = runBlocking {
        val candidate = MockDiscoverData.profiles.first()
        swipeRepository.recordSwipe(candidate, SwipeDirection.SKIP)
        assertTrue(swipeRepository.swipedProfileIds.value.isNotEmpty())

        swipeRepository.resetSwipes()
        assertTrue(swipeRepository.swipedProfileIds.value.isEmpty())
    }

    @Test
    fun blockOrReportUser_removesUserFromDiscover() = runBlocking {
        val target = MockDiscoverData.profiles.first()
        discoverRepository.blockOrReportUser(target.id)

        val results = discoverRepository.getProfiles(DiscoverFilters()).getOrThrow()
        assertFalse("Blocked/reported user must not appear in Discover", results.any { it.id == target.id })
    }
}
