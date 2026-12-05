package com.roomieo.app.core.network

import com.roomieo.app.core.model.BathroomType
import com.roomieo.app.core.model.CleanlinessLevel
import com.roomieo.app.core.model.CookingPreference
import com.roomieo.app.core.model.DiscoverProfile
import com.roomieo.app.core.model.DrinkingPreference
import com.roomieo.app.core.model.FlatListingSummary
import com.roomieo.app.core.model.FlatType
import com.roomieo.app.core.model.FoodPreference
import com.roomieo.app.core.model.FurnishedStatus
import com.roomieo.app.core.model.Gender
import com.roomieo.app.core.model.GuestPolicy
import com.roomieo.app.core.model.HostListing
import com.roomieo.app.core.model.MatchItem
import com.roomieo.app.core.model.PetPreference
import com.roomieo.app.core.model.PhotoSlide
import com.roomieo.app.core.model.PhotoSlideTheme
import com.roomieo.app.core.model.RoomType
import com.roomieo.app.core.model.SleepSchedule
import com.roomieo.app.core.model.SmokingPreference
import com.roomieo.app.core.model.StayDuration
import com.roomieo.app.core.model.StayType
import com.roomieo.app.core.model.UserProfile
import com.roomieo.app.core.model.UserRole
import com.roomieo.app.core.model.VerificationInfo
import com.roomieo.app.core.model.VerificationStatus
import com.roomieo.app.core.model.VerificationType
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

object ApiMappers {

    fun toProfileCreateJson(profile: UserProfile, birthDate: LocalDate? = null): JSONObject {
        val dob = birthDate ?: LocalDate.now().minusYears(profile.age.toLong().coerceAtLeast(18L))
        return JSONObject().apply {
            put("display_name", profile.fullName)
            put("gender", genderToApi(profile.gender))
            put("birth_date", dob.toString())
            put("occupation_type", if (profile.occupation.contains("student", ignoreCase = true)) "student" else "working")
            put("college_or_company", profile.collegeOrWorkplace.ifBlank { JSONObject.NULL })
            put("bio", profile.bio.ifBlank { JSONObject.NULL })
            put("budget_min", profile.preferences.minBudget)
            put("budget_max", profile.preferences.maxBudget.coerceAtLeast(profile.preferences.minBudget))
            put("food_pref", foodToApi(profile.lifestyle.food ?: FoodPreference.VEGETARIAN))
            put("smoking", smokingToApi(profile.lifestyle.smoking ?: SmokingPreference.NEVER))
            put("drinking", drinkingToApi(profile.lifestyle.drinking ?: DrinkingPreference.NEVER))
            put("sleep_type", sleepToApi(profile.lifestyle.sleepSchedule ?: SleepSchedule.FLEXIBLE))
            put("cleanliness", cleanlinessToApi(profile.lifestyle.cleanliness ?: CleanlinessLevel.GENERALLY_TIDY))
            put("guests", guestsToApi(profile.lifestyle.guests ?: GuestPolicy.OCCASIONALLY))
            put("pets", petsToApi(profile.lifestyle.pets ?: PetPreference.OKAY_WITH_PETS))
            put("cooking", cookingToApi(profile.lifestyle.cooking ?: CookingPreference.CAN_COOK))
            put("active_role", if (profile.role == UserRole.HOST) "host" else "seeker")
            put("girls_only", profile.preferences.preferredGender.equals("Female only", ignoreCase = true))
        }
    }

    fun toListingCreateJson(listing: HostListing): JSONObject {
        return JSONObject().apply {
            put("city", listing.city)
            put("area", listing.area)
            put("rent_total", listing.totalRent.coerceAtLeast(listing.rentShare))
            put("rent_share", listing.rentShare)
            put("deposit", listing.deposit)
            put("duration_type", if (listing.stayDuration == StayDuration.MONTHS_1_3) "time_limited" else "long_term")
            put("bachelors_allowed", listing.bachelorsAllowed)
            put("mixed_gender_allowed", listing.mixedGenderAllowed)
            put("nonveg_cooking_allowed", listing.nonVegCookingAllowed)
            put("description", listing.landlordRules)
        }
    }

    fun parseDiscoverProfile(profileJson: JSONObject, listingJson: JSONObject? = null): DiscoverProfile {
        val id = profileJson.getString("id")
        val name = profileJson.getString("display_name")
        val age = profileJson.optInt("age", 22)
        val gender = genderFromApi(profileJson.optString("gender"))
        val role = if (profileJson.optString("active_role") == "host") UserRole.HOST else UserRole.SEEKER
        val org = profileJson.optString("college_or_company", "").ifEmpty { "Dehradun" }
        val occ = if (profileJson.optString("occupation_type") == "student") "Student" else "Working Professional"
        val bio = profileJson.optString("bio", "").ifEmpty { "Looking for a compatible flatmate." }
        val food = foodFromApi(profileJson.optString("food_pref"))
        val sleep = sleepFromApi(profileJson.optString("sleep_type"))
        val area = listingJson?.optString("area") ?: "Dehradun"
        val city = listingJson?.optString("city") ?: "Dehradun"

        val flatSummary = listingJson?.let {
            FlatListingSummary(
                flatType = "2 BHK",
                roomType = RoomType.PRIVATE,
                rentShare = it.optInt("rent_share", 10000),
                deposit = it.optInt("deposit", 10000),
                furnishedStatus = "Semi-Furnished",
                bathrooms = "Attached Bathroom",
                availableFrom = it.optString("available_from", "Immediate"),
                landlordRules = it.optString("description", "Standard house rules apply"),
                societyRestrictions = "Verified residents",
                bachelorsAllowed = it.optBoolean("bachelors_allowed", true),
                mixedGenderAllowed = it.optBoolean("mixed_gender_allowed", false),
                nonVegAllowed = true,
                nonVegCookingAllowed = it.optBoolean("nonveg_cooking_allowed", true),
                petsAllowed = false
            )
        }

        val emoji = when (gender) {
            Gender.FEMALE -> "👩‍💻"
            Gender.MALE -> "👨‍💻"
            else -> "👤"
        }

        return DiscoverProfile(
            id = id,
            fullName = name,
            age = age,
            gender = gender,
            role = role,
            collegeOrWorkplace = org,
            occupation = occ,
            city = city,
            area = area,
            distanceKm = 2.0,
            isVerified = profileJson.optString("verification_status") == "approved",
            avatarEmoji = emoji,
            shortBio = bio,
            aboutMe = bio,
            interests = listOf("Music", "Travel", "Tech"),
            lookingFor = listOf("Friendly flatmate"),
            foodPreference = food,
            smoking = smokingFromApi(profileJson.optString("smoking")),
            drinking = drinkingFromApi(profileJson.optString("drinking")),
            sleepSchedule = sleep,
            cleanliness = CleanlinessLevel.GENERALLY_TIDY,
            guests = GuestPolicy.OCCASIONALLY,
            pets = petsFromApi(profileJson.optString("pets")),
            cooking = CookingPreference.CAN_COOK,
            stayDuration = StayDuration.MONTHS_6_12,
            stayType = StayType.LONG_TERM,
            monthlyBudget = profileJson.optInt("budget_max", 10000),
            moveInDate = "Immediate",
            girlsOnly = profileJson.optBoolean("girls_only", false),
            likesCurrentUser = false,
            photoSlides = listOf(
                PhotoSlide("$name • $age", "$occ • $org", emoji, PhotoSlideTheme.PURPLE_VIBE)
            ),
            flatDetails = flatSummary
        )
    }

    fun parseListing(json: JSONObject): HostListing {
        return HostListing(
            id = json.getString("id"),
            city = json.optString("city", "Dehradun"),
            area = json.optString("area", "Rajpur Road"),
            addressApproximation = json.optString("area", "Rajpur Road"),
            totalRent = json.optInt("rent_total", 20000),
            rentShare = json.optInt("rent_share", 10000),
            deposit = json.optInt("deposit", 10000),
            availableDate = json.optString("available_from", "Immediate"),
            stayDuration = if (json.optString("duration_type") == "time_limited") StayDuration.MONTHS_3_6 else StayDuration.MONTHS_6_12,
            roomType = RoomType.PRIVATE,
            flatType = FlatType.TWO_BHK,
            furnishedStatus = FurnishedStatus.SEMI_FURNISHED,
            bathrooms = BathroomType.ATTACHED,
            landlordRules = json.optString("description", "Standard rules"),
            bachelorsAllowed = json.optBoolean("bachelors_allowed", true),
            mixedGenderAllowed = json.optBoolean("mixed_gender_allowed", false),
            nonVegCookingAllowed = json.optBoolean("nonveg_cooking_allowed", true),
            isPublished = json.optBoolean("is_active", true)
        )
    }

    fun parseMatchItem(json: JSONObject): MatchItem {
        val otherUser = parseDiscoverProfile(json.getJSONObject("other_user"))
        return MatchItem(
            id = json.getString("id"),
            profile = otherUser,
            matchedAtLabel = "Matched"
        )
    }

    fun parseVerification(json: JSONObject): VerificationInfo {
        val type = when (json.optString("type")) {
            "office_email" -> VerificationType.WORK_EMAIL
            "linkedin" -> VerificationType.LINKEDIN
            else -> VerificationType.COLLEGE_ID
        }
        val status = when (json.optString("status")) {
            "approved" -> VerificationStatus.VERIFIED
            "pending" -> VerificationStatus.UNDER_REVIEW
            "rejected" -> VerificationStatus.NOT_VERIFIED
            else -> VerificationStatus.NOT_VERIFIED
        }
        return VerificationInfo(method = type, status = status)
    }

    private fun genderToApi(g: Gender): String = when (g) {
        Gender.FEMALE -> "female"
        Gender.MALE -> "male"
        Gender.NON_BINARY -> "non_binary"
        Gender.PREFER_NOT_TO_SAY -> "prefer_not_to_say"
    }

    private fun genderFromApi(s: String): Gender = when (s) {
        "female" -> Gender.FEMALE
        "male" -> Gender.MALE
        "non_binary" -> Gender.NON_BINARY
        else -> Gender.PREFER_NOT_TO_SAY
    }

    private fun foodToApi(f: FoodPreference): String = when (f) {
        FoodPreference.VEGETARIAN, FoodPreference.VEGAN -> "veg"
        FoodPreference.NON_VEGETARIAN -> "non_veg"
        FoodPreference.JAIN -> "jain"
        FoodPreference.EGGETARIAN -> "eggetarian"
    }

    private fun foodFromApi(s: String): FoodPreference = when (s) {
        "non_veg" -> FoodPreference.NON_VEGETARIAN
        "jain" -> FoodPreference.JAIN
        "eggetarian" -> FoodPreference.EGGETARIAN
        else -> FoodPreference.VEGETARIAN
    }

    private fun smokingToApi(s: SmokingPreference): String = when (s) {
        SmokingPreference.NEVER -> "no"
        SmokingPreference.OCCASIONALLY -> "occasionally"
        SmokingPreference.REGULARLY -> "yes"
    }

    private fun smokingFromApi(s: String): SmokingPreference = when (s) {
        "occasionally" -> SmokingPreference.OCCASIONALLY
        "yes" -> SmokingPreference.REGULARLY
        else -> SmokingPreference.NEVER
    }

    private fun drinkingToApi(d: DrinkingPreference): String = when (d) {
        DrinkingPreference.NEVER -> "no"
        DrinkingPreference.OCCASIONALLY, DrinkingPreference.SOCIALLY -> "occasionally"
        DrinkingPreference.REGULARLY -> "yes"
    }

    private fun drinkingFromApi(s: String): DrinkingPreference = when (s) {
        "occasionally" -> DrinkingPreference.OCCASIONALLY
        "yes" -> DrinkingPreference.REGULARLY
        else -> DrinkingPreference.NEVER
    }

    private fun sleepToApi(s: SleepSchedule): String = when (s) {
        SleepSchedule.EARLY_BIRD -> "early_bird"
        SleepSchedule.NIGHT_OWL -> "night_owl"
        SleepSchedule.FLEXIBLE -> "flexible"
    }

    private fun sleepFromApi(s: String): SleepSchedule = when (s) {
        "early_bird" -> SleepSchedule.EARLY_BIRD
        "night_owl" -> SleepSchedule.NIGHT_OWL
        else -> SleepSchedule.FLEXIBLE
    }

    private fun cleanlinessToApi(c: CleanlinessLevel): Int = when (c) {
        CleanlinessLevel.VERY_TIDY -> 5
        CleanlinessLevel.GENERALLY_TIDY -> 3
        CleanlinessLevel.RELAXED -> 2
    }

    private fun guestsToApi(g: GuestPolicy): String = when (g) {
        GuestPolicy.RARELY -> "never"
        GuestPolicy.OCCASIONALLY -> "sometimes"
        GuestPolicy.FREQUENTLY -> "often"
    }

    private fun petsToApi(p: PetPreference): String = when (p) {
        PetPreference.LOVE_PETS -> "have"
        PetPreference.OKAY_WITH_PETS -> "ok"
        PetPreference.PREFER_NO_PETS -> "no"
    }

    private fun petsFromApi(s: String): PetPreference = when (s) {
        "have" -> PetPreference.LOVE_PETS
        "no" -> PetPreference.PREFER_NO_PETS
        else -> PetPreference.OKAY_WITH_PETS
    }

    private fun cookingToApi(c: CookingPreference): String = when (c) {
        CookingPreference.LOVE_COOKING -> "often"
        CookingPreference.CAN_COOK, CookingPreference.SHARED_COOKING -> "sometimes"
        CookingPreference.ORDER_FOOD -> "rarely"
    }
}
