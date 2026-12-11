package com.roomieo.app.core.data.repository

import com.roomieo.app.core.mock.MockDiscoverData
import com.roomieo.app.core.model.CookingRuleFilter
import com.roomieo.app.core.model.DiscoverFilters
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.FoodPreference
import com.roomieo.app.core.model.Gender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface DiscoverRepository {
    val filters: StateFlow<DiscoverFilters>
    val blockedUserIds: StateFlow<Set<String>>

    suspend fun getProfiles(filters: DiscoverFilters): Result<List<DiscoverProfile>>
    fun updateFilters(newFilters: DiscoverFilters)
    fun resetFilters()
    fun blockOrReportUser(userId: String)
    fun unblockUser(userId: String)
    fun getProfileById(profileId: String): DiscoverProfile?
}

class MockDiscoverRepository(
    private val allProfiles: List<DiscoverProfile> = MockDiscoverData.profiles,
    private val profileRepository: ProfileRepository = MockProfileRepository.instance
) : DiscoverRepository {

    private val _filters = MutableStateFlow(DiscoverFilters())
    override val filters: StateFlow<DiscoverFilters> = _filters.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    override val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

    companion object {
        val instance: MockDiscoverRepository by lazy { MockDiscoverRepository() }
    }

    override suspend fun getProfiles(filters: DiscoverFilters): Result<List<DiscoverProfile>> {
        val blocked = _blockedUserIds.value
        val myGender = profileRepository.currentProfile.value.gender
        if (myGender != Gender.MALE && myGender != Gender.FEMALE) {
            return Result.success(emptyList())
        }

        val filtered = allProfiles.filter { profile ->
            if (blocked.contains(profile.id)) return@filter false

            // Strict same-gender matching (D-032)
            if (profile.gender != myGender) {
                return@filter false
            }

            // Girls-only mode: show only female/girlsOnly profiles
            if (filters.girlsOnlyMode && profile.gender != Gender.FEMALE && !profile.girlsOnly) {
                return@filter false
            }

            // City
            if (filters.city.isNotBlank() && !profile.city.equals(filters.city, ignoreCase = true)) {
                return@filter false
            }

            // Areas
            if (filters.selectedAreas.isNotEmpty() && profile.area !in filters.selectedAreas) {
                return@filter false
            }

            // Budget
            val effectiveBudget = profile.flatDetails?.rentShare ?: profile.monthlyBudget
            if (effectiveBudget < filters.minBudget || effectiveBudget > filters.maxBudget) {
                return@filter false
            }

            // Preferred Gender
            if (filters.preferredGenders.isNotEmpty() && profile.gender !in filters.preferredGenders) {
                return@filter false
            }

            // Food
            if (filters.foodPreferences.isNotEmpty() && profile.foodPreference !in filters.foodPreferences) {
                return@filter false
            }

            // Cooking rule
            when (filters.cookingRule) {
                CookingRuleFilter.ANY -> Unit
                CookingRuleFilter.NON_VEG_ALLOWED -> {
                    val allowed = profile.flatDetails?.nonVegCookingAllowed
                        ?: (profile.foodPreference == FoodPreference.NON_VEGETARIAN || profile.foodPreference == FoodPreference.EGGETARIAN)
                    if (!allowed) return@filter false
                }
                CookingRuleFilter.VEG_ONLY -> {
                    val isVegOnly = profile.flatDetails?.let { !it.nonVegCookingAllowed }
                        ?: (profile.foodPreference == FoodPreference.VEGETARIAN || profile.foodPreference == FoodPreference.JAIN || profile.foodPreference == FoodPreference.VEGAN)
                    if (!isVegOnly) return@filter false
                }
            }

            // Lifestyle
            if (filters.smokingPreferences.isNotEmpty() && profile.smoking !in filters.smokingPreferences) {
                return@filter false
            }
            if (filters.drinkingPreferences.isNotEmpty() && profile.drinking !in filters.drinkingPreferences) {
                return@filter false
            }
            if (filters.sleepSchedules.isNotEmpty() && profile.sleepSchedule !in filters.sleepSchedules) {
                return@filter false
            }
            if (filters.petPreferences.isNotEmpty() && profile.pets !in filters.petPreferences) {
                return@filter false
            }
            if (filters.guestPolicies.isNotEmpty() && profile.guests !in filters.guestPolicies) {
                return@filter false
            }

            // Stay duration / type
            if (filters.stayTypes.isNotEmpty() && profile.stayType !in filters.stayTypes) {
                return@filter false
            }

            // Flat rules (if flat exists)
            if (filters.bachelorsAllowedOnly && profile.flatDetails?.bachelorsAllowed == false) {
                return@filter false
            }
            if (filters.noStrictLandlordRules && profile.flatDetails != null) {
                val rulesLower = profile.flatDetails.landlordRules.lowercase()
                if (rulesLower.contains("no ") && !rulesLower.contains("no landlord interference") && !rulesLower.contains("no curfew")) {
                    return@filter false
                }
            }
            if (filters.noSocietyRestrictions && profile.flatDetails != null) {
                val socLower = profile.flatDetails.societyRestrictions.lowercase()
                if (socLower.contains("closes") || socLower.contains("no late")) {
                    return@filter false
                }
            }

            true
        }
        return Result.success(filtered)
    }

    override fun updateFilters(newFilters: DiscoverFilters) {
        _filters.value = newFilters
    }

    override fun resetFilters() {
        _filters.value = DiscoverFilters()
    }

    override fun blockOrReportUser(userId: String) {
        _blockedUserIds.value = _blockedUserIds.value + userId
    }

    override fun unblockUser(userId: String) {
        _blockedUserIds.value = _blockedUserIds.value - userId
    }

    override fun getProfileById(profileId: String): DiscoverProfile? {
        return allProfiles.firstOrNull { it.id == profileId && it.id !in _blockedUserIds.value }
    }
}
