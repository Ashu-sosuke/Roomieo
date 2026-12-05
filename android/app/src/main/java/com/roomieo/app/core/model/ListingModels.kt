package com.roomieo.app.core.model

enum class FlatType(val displayName: String) {
    STUDIO("Studio / 1 RK"),
    ONE_BHK("1 BHK"),
    TWO_BHK("2 BHK"),
    THREE_BHK("3 BHK"),
    FOUR_PLUS_BHK("4+ BHK")
}

enum class FurnishedStatus(val displayName: String) {
    FULLY_FURNISHED("Fully Furnished"),
    SEMI_FURNISHED("Semi-Furnished"),
    UNFURNISHED("Unfurnished")
}

enum class BathroomType(val displayName: String) {
    ATTACHED("Attached Bathroom"),
    SHARED("Shared Bathroom")
}

data class HostListing(
    val id: String = "listing-1",
    val propertyPhotos: List<PhotoSlide> = listOf(
        PhotoSlide("Living Room", "Bright sunlit hall with balcony", "🛋️", PhotoSlideTheme.PURPLE_VIBE),
        PhotoSlide("Private Bedroom", "Spacious room with wardrobe", "🛏️", PhotoSlideTheme.CORAL_WARM),
        PhotoSlide("Kitchen & Dining", "Modular kitchen with fridge", "🍳", PhotoSlideTheme.TEAL_FRESH)
    ),
    val city: String = "Dehradun",
    val area: String = "Rajpur Road",
    val addressApproximation: String = "Near Pacific Mall, Rajpur Road",
    val totalRent: Int = 20000,
    val rentShare: Int = 10000,
    val deposit: Int = 20000,
    val availableDate: String = "1st Next Month",
    val stayDuration: StayDuration = StayDuration.MONTHS_6_12,
    val roomType: RoomType = RoomType.PRIVATE,
    val flatType: FlatType = FlatType.TWO_BHK,
    val numberOfFlatmates: Int = 2,
    val furnishedStatus: FurnishedStatus = FurnishedStatus.SEMI_FURNISHED,
    val bathrooms: BathroomType = BathroomType.ATTACHED,
    val landlordRules: String = "No loud music after 11 PM. Keep common areas tidy.",
    val societyRestrictions: String = "Gated society with 24/7 security. Bachelors allowed.",
    val bachelorsAllowed: Boolean = true,
    val mixedGenderAllowed: Boolean = false,
    val nonVegAllowed: Boolean = true,
    val nonVegCookingAllowed: Boolean = false,
    val petsAllowed: Boolean = false,
    val isPublished: Boolean = true
)
