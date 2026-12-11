package com.roomieo.app.core.model

import androidx.annotation.DrawableRes

enum class PhotoSlideTheme {
    PURPLE_VIBE,
    CORAL_WARM,
    TEAL_FRESH,
    INDIGO_NIGHT
}

data class PhotoSlide(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val theme: PhotoSlideTheme,
    @DrawableRes val imageResId: Int? = null
)

data class FlatListingSummary(
    val flatType: String, // e.g., "2 BHK", "3 BHK"
    val roomType: RoomType,
    val rentShare: Int,
    val deposit: Int,
    val furnishedStatus: String, // e.g., "Fully Furnished", "Semi-Furnished"
    val bathrooms: String, // e.g., "Attached", "Shared"
    val availableFrom: String,
    val landlordRules: String,
    val societyRestrictions: String,
    val bachelorsAllowed: Boolean = true,
    val mixedGenderAllowed: Boolean = false,
    val nonVegAllowed: Boolean = true,
    val nonVegCookingAllowed: Boolean = true,
    val petsAllowed: Boolean = false
)

data class DiscoverProfile(
    val id: String,
    val fullName: String,
    val age: Int,
    val gender: Gender,
    val role: UserRole,
    val collegeOrWorkplace: String,
    val occupation: String,
    val city: String,
    val area: String,
    val distanceKm: Double,
    val isVerified: Boolean,
    val avatarEmoji: String,
    val shortBio: String,
    val aboutMe: String,
    val interests: List<String>,
    val lookingFor: List<String>,
    val foodPreference: FoodPreference,
    val smoking: SmokingPreference,
    val drinking: DrinkingPreference,
    val sleepSchedule: SleepSchedule,
    val cleanliness: CleanlinessLevel,
    val guests: GuestPolicy,
    val pets: PetPreference,
    val cooking: CookingPreference,
    val stayDuration: StayDuration,
    val stayType: StayType,
    val monthlyBudget: Int,
    val moveInDate: String,
    val girlsOnly: Boolean = false,
    val likesCurrentUser: Boolean = false,
    @DrawableRes val avatarResId: Int? = null,
    val photoSlides: List<PhotoSlide>,
    val flatDetails: FlatListingSummary? = null
)

enum class CookingRuleFilter(val displayName: String) {
    ANY("Any"),
    NON_VEG_ALLOWED("Non-veg cooking allowed"),
    VEG_ONLY("Veg-only cooking")
}

data class DiscoverFilters(
    val city: String = "Dehradun",
    val selectedAreas: Set<String> = emptySet(),
    val minBudget: Int = 3000,
    val maxBudget: Int = 35000,
    val preferredGenders: Set<Gender> = emptySet(),
    val foodPreferences: Set<FoodPreference> = emptySet(),
    val cookingRule: CookingRuleFilter = CookingRuleFilter.ANY,
    val smokingPreferences: Set<SmokingPreference> = emptySet(),
    val drinkingPreferences: Set<DrinkingPreference> = emptySet(),
    val sleepSchedules: Set<SleepSchedule> = emptySet(),
    val petPreferences: Set<PetPreference> = emptySet(),
    val guestPolicies: Set<GuestPolicy> = emptySet(),
    val stayTypes: Set<StayType> = emptySet(),
    val bachelorsAllowedOnly: Boolean = false,
    val noStrictLandlordRules: Boolean = false,
    val noSocietyRestrictions: Boolean = false,
    val girlsOnlyMode: Boolean = false
) {
    fun activeFilterCount(): Int {
        var count = 0
        if (selectedAreas.isNotEmpty()) count++
        if (minBudget > 3000 || maxBudget < 35000) count++
        if (preferredGenders.isNotEmpty()) count++
        if (foodPreferences.isNotEmpty()) count++
        if (cookingRule != CookingRuleFilter.ANY) count++
        if (smokingPreferences.isNotEmpty()) count++
        if (drinkingPreferences.isNotEmpty()) count++
        if (sleepSchedules.isNotEmpty()) count++
        if (petPreferences.isNotEmpty()) count++
        if (guestPolicies.isNotEmpty()) count++
        if (stayTypes.isNotEmpty()) count++
        if (bachelorsAllowedOnly) count++
        if (noStrictLandlordRules) count++
        if (noSocietyRestrictions) count++
        if (girlsOnlyMode) count++
        return count
    }
}

enum class SwipeDirection {
    LIKE,
    SKIP
}

data class SwipeResult(
    val profileId: String,
    val direction: SwipeDirection,
    val isMatch: Boolean,
    val matchedProfile: DiscoverProfile? = null
)
