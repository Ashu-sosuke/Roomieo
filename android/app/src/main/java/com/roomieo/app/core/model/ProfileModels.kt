package com.roomieo.app.core.model

import androidx.annotation.DrawableRes
import java.time.LocalDate

enum class Gender(val displayName: String) {
    FEMALE("Female"),
    MALE("Male"),
    NON_BINARY("Non-binary"),
    PREFER_NOT_TO_SAY("Prefer not to say")
}

enum class FoodPreference(val displayName: String, val emoji: String) {
    VEGETARIAN("Vegetarian", "🥦"),
    NON_VEGETARIAN("Non-vegetarian", "🍗"),
    JAIN("Jain", "🥗"),
    VEGAN("Vegan", "🌱"),
    EGGETARIAN("Eggetarian", "🥚")
}

enum class SmokingPreference(val displayName: String, val emoji: String) {
    NEVER("Never", "🚭"),
    OCCASIONALLY("Occasionally", "💨"),
    REGULARLY("Regularly", "🚬")
}

enum class DrinkingPreference(val displayName: String, val emoji: String) {
    NEVER("Never", "🚫"),
    OCCASIONALLY("Occasionally", "🍷"),
    SOCIALLY("Socially", "🥂"),
    REGULARLY("Regularly", "🍺")
}

enum class SleepSchedule(val displayName: String, val emoji: String) {
    EARLY_BIRD("Early Bird", "🌅"),
    NIGHT_OWL("Night Owl", "🦉"),
    FLEXIBLE("Flexible", "⏰")
}

enum class CleanlinessLevel(val displayName: String, val emoji: String) {
    VERY_TIDY("Very Tidy", "✨"),
    GENERALLY_TIDY("Generally Tidy", "🧹"),
    RELAXED("Relaxed", "🛋️")
}

enum class GuestPolicy(val displayName: String, val emoji: String) {
    RARELY("Rarely", "🚪"),
    OCCASIONALLY("Occasionally", "👥"),
    FREQUENTLY("Frequently", "🎉")
}

enum class PetPreference(val displayName: String, val emoji: String) {
    LOVE_PETS("Love Pets", "🐾"),
    OKAY_WITH_PETS("Okay with Pets", "🐕"),
    PREFER_NO_PETS("Prefer No Pets", "🚫")
}

enum class CookingPreference(val displayName: String, val emoji: String) {
    LOVE_COOKING("Love Cooking", "👨‍🍳"),
    CAN_COOK("Can Cook", "🍳"),
    ORDER_FOOD("Order Food", "🛵"),
    SHARED_COOKING("Shared Cooking", "🍲")
}

enum class RoomType(val displayName: String) {
    PRIVATE("Private Room"),
    SHARED("Shared Room"),
    EITHER("Either")
}

enum class StayType(val displayName: String) {
    TEMPORARY("Temporary"),
    LONG_TERM("Long-term"),
    FLEXIBLE("Flexible")
}

enum class StayDuration(val displayName: String) {
    MONTHS_1_3("1–3 months"),
    MONTHS_3_6("3–6 months"),
    MONTHS_6_12("6–12 months"),
    YEAR_1_PLUS("1 year+"),
    FLEXIBLE("Flexible")
}

enum class VerificationType(val displayName: String) {
    COLLEGE_ID("College ID"),
    WORK_EMAIL("Work Email"),
    LINKEDIN("LinkedIn Profile")
}

enum class VerificationStatus(val displayName: String) {
    NOT_VERIFIED("Not Verified"),
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    VERIFIED("Verified")
}

data class VerificationInfo(
    val method: VerificationType? = null,
    val status: VerificationStatus = VerificationStatus.NOT_VERIFIED,
    val institutionName: String = "",
    val documentPlaceholder: String = "",
    val workEmail: String = "",
    val linkedInUrl: String = "",
    val lastUpdated: LocalDate = LocalDate.now()
)

data class LifestylePreferences(
    val food: FoodPreference? = null,
    val smoking: SmokingPreference? = null,
    val drinking: DrinkingPreference? = null,
    val sleepSchedule: SleepSchedule? = null,
    val cleanliness: CleanlinessLevel? = null,
    val guests: GuestPolicy? = null,
    val pets: PetPreference? = null,
    val cooking: CookingPreference? = null
)

data class StayDetails(
    val moveInDate: String = "Immediate",
    val stayDuration: StayDuration = StayDuration.MONTHS_6_12,
    val monthlyBudget: Int = 10000,
    val lookingForRoom: RoomType = RoomType.PRIVATE,
    val stayType: StayType = StayType.LONG_TERM
)

data class FlatmateFilterPreferences(
    val preferredGender: String = "Any", // Any, Female Only, Male Only
    val preferredAreas: Set<String> = emptySet(),
    val minBudget: Int = 5000,
    val maxBudget: Int = 20000,
    val foodPreference: String = "No preference",
    val smokingPreference: String = "No preference",
    val petPreference: String = "No preference",
    val sleepSchedulePreference: String = "No preference"
)

data class UserProfile(
    val id: String,
    val fullName: String,
    val age: Int,
    val gender: Gender,
    val collegeOrWorkplace: String,
    val occupation: String,
    val city: String = "Dehradun",
    val locality: String,
    val avatarUrl: String = "",
    val avatarEmoji: String = "👤",
    @DrawableRes val avatarResId: Int? = null,
    val bio: String = "",
    val interests: Set<String> = emptySet(),
    val lookingForVibe: Set<String> = emptySet(),
    val lifestyle: LifestylePreferences = LifestylePreferences(),
    val stayDetails: StayDetails = StayDetails(),
    val preferences: FlatmateFilterPreferences = FlatmateFilterPreferences(),
    val verification: VerificationInfo = VerificationInfo(),
    val role: UserRole = UserRole.SEEKER
) {
    fun calculateCompletionPercentage(): Int {
        var completedFields = 0
        val totalMilestones = 6

        // 1. Basic Info
        if (fullName.isNotBlank() && age >= 18 && locality.isNotBlank()) completedFields++
        // 2. About Me
        if (bio.isNotBlank() && interests.isNotEmpty()) completedFields++
        // 3. Lifestyle
        if (lifestyle.food != null && lifestyle.smoking != null && lifestyle.sleepSchedule != null) completedFields++
        // 4. Stay Details
        if (stayDetails.monthlyBudget > 0) completedFields++
        // 5. Preferences
        if (preferences.preferredGender.isNotBlank()) completedFields++
        // 6. Verification
        if (verification.status != VerificationStatus.NOT_VERIFIED) completedFields++

        return (completedFields * 100) / totalMilestones
    }
}
