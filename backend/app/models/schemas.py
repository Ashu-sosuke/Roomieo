from datetime import date, datetime
from enum import StrEnum
from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field, model_validator


# ==========================================
# ENUMS (matching Supabase Postgres types)
# ==========================================
class Gender(StrEnum):
    FEMALE = "female"
    MALE = "male"
    NON_BINARY = "non_binary"
    PREFER_NOT_TO_SAY = "prefer_not_to_say"


class FoodPref(StrEnum):
    VEG = "veg"
    NON_VEG = "non_veg"
    JAIN = "jain"
    EGGETARIAN = "eggetarian"


class SmokingDrinking(StrEnum):
    NO = "no"
    OCCASIONALLY = "occasionally"
    YES = "yes"


class SleepType(StrEnum):
    EARLY_BIRD = "early_bird"
    NIGHT_OWL = "night_owl"
    FLEXIBLE = "flexible"


class GuestPolicy(StrEnum):
    NEVER = "never"
    SOMETIMES = "sometimes"
    OFTEN = "often"


class PetsPref(StrEnum):
    NO = "no"
    OK = "ok"
    HAVE = "have"


class CookingPref(StrEnum):
    RARELY = "rarely"
    SOMETIMES = "sometimes"
    OFTEN = "often"


class ActiveRole(StrEnum):
    HOST = "host"
    SEEKER = "seeker"


class DurationType(StrEnum):
    LONG_TERM = "long_term"
    TIME_LIMITED = "time_limited"


class VerificationType(StrEnum):
    COLLEGE_ID = "college_id"
    OFFICE_EMAIL = "office_email"
    LINKEDIN = "linkedin"


class VerificationStatus(StrEnum):
    UNVERIFIED = "unverified"
    PENDING = "pending"
    APPROVED = "approved"
    REJECTED = "rejected"


class SwipeDirection(StrEnum):
    LIKE = "like"
    SKIP = "skip"


class MatchStatus(StrEnum):
    ACTIVE = "active"
    UNMATCHED = "unmatched"
    BLOCKED = "blocked"


class ReportReason(StrEnum):
    FAKE_PROFILE = "fake_profile"
    BROKER = "broker"
    HARASSMENT = "harassment"
    SPAM = "spam"
    INAPPROPRIATE = "inappropriate"
    OTHER = "other"


class ConsentType(StrEnum):
    TERMS = "terms"
    PRIVACY = "privacy"
    AGE_18 = "age_18"


# ==========================================
# PROFILE & PREFERENCES SCHEMAS
# ==========================================
class ProfileCreate(BaseModel):
    display_name: str = Field(min_length=1, max_length=80)
    photo_path: str | None = None
    gender: Gender
    birth_date: date
    occupation_type: str = Field(pattern="^(student|working)$")
    college_or_company: str | None = Field(default=None, max_length=120)
    bio: str | None = Field(default=None, max_length=300)
    budget_min: int = Field(ge=0)
    budget_max: int = Field(ge=0)
    food_pref: FoodPref
    smoking: SmokingDrinking = SmokingDrinking.NO
    drinking: SmokingDrinking = SmokingDrinking.NO
    sleep_type: SleepType = SleepType.FLEXIBLE
    cleanliness: int = Field(default=3, ge=1, le=5)
    guests: GuestPolicy = GuestPolicy.SOMETIMES
    pets: PetsPref = PetsPref.OK
    cooking: CookingPref = CookingPref.SOMETIMES
    active_role: ActiveRole = ActiveRole.SEEKER
    girls_only: bool = False

    @model_validator(mode="after")
    def validate_budget_range(self) -> "ProfileCreate":
        if self.budget_max < self.budget_min:
            raise ValueError("budget_max must be greater than or equal to budget_min")
        return self


class ProfileUpdate(BaseModel):
    display_name: str | None = Field(default=None, min_length=1, max_length=80)
    photo_path: str | None = None
    occupation_type: str | None = Field(default=None, pattern="^(student|working)$")
    college_or_company: str | None = Field(default=None, max_length=120)
    bio: str | None = Field(default=None, max_length=300)
    budget_min: int | None = Field(default=None, ge=0)
    budget_max: int | None = Field(default=None, ge=0)
    food_pref: FoodPref | None = None
    smoking: SmokingDrinking | None = None
    drinking: SmokingDrinking | None = None
    sleep_type: SleepType | None = None
    cleanliness: int | None = Field(default=None, ge=1, le=5)
    guests: GuestPolicy | None = None
    pets: PetsPref | None = None
    cooking: CookingPref | None = None
    active_role: ActiveRole | None = None
    girls_only: bool | None = None


class ProfilePublic(BaseModel):
    """Public profile returned in Discover & Matches. Never contains phone/email/birth_date."""

    model_config = ConfigDict(from_attributes=True)

    id: UUID
    display_name: str
    photo_path: str | None = None
    gender: Gender
    age: int
    occupation_type: str
    college_or_company: str | None = None
    bio: str | None = None
    budget_min: int
    budget_max: int
    food_pref: FoodPref
    smoking: SmokingDrinking
    drinking: SmokingDrinking
    sleep_type: SleepType
    cleanliness: int
    guests: GuestPolicy
    pets: PetsPref
    cooking: CookingPref
    active_role: ActiveRole
    girls_only: bool
    verification_status: VerificationStatus


class ProfileMe(ProfilePublic):
    birth_date: date
    is_active: bool
    created_at: datetime
    updated_at: datetime


class PreferencesUpdate(BaseModel):
    city: str = Field(min_length=1, max_length=80)
    areas: list[str] = Field(default_factory=list)
    pref_gender: str = Field(default="any", pattern="^(any|female|male)$")
    budget_min: int | None = Field(default=None, ge=0)
    budget_max: int | None = Field(default=None, ge=0)
    duration_type: DurationType | None = None
    food_dealbreaker: bool = False
    smoking_dealbreaker: bool = False
    drinking_dealbreaker: bool = False
    girls_only: bool = False

    @model_validator(mode="after")
    def validate_budget_range(self) -> "PreferencesUpdate":
        if self.budget_min is not None and self.budget_max is not None and self.budget_max < self.budget_min:
            raise ValueError("budget_max must be >= budget_min")
        return self


class PreferencesResponse(PreferencesUpdate):
    user_id: UUID
    updated_at: datetime


class ConsentCreate(BaseModel):
    type: ConsentType
    version: str = Field(min_length=1, max_length=32)


class ConsentResponse(BaseModel):
    id: UUID
    user_id: UUID
    type: ConsentType
    version: str
    accepted_at: datetime


# ==========================================
# LISTING SCHEMAS
# ==========================================
class ListingCreate(BaseModel):
    city: str = Field(min_length=1, max_length=80)
    area: str = Field(min_length=1, max_length=120)
    rent_total: int = Field(gt=0)
    rent_share: int = Field(gt=0)
    deposit: int = Field(default=0, ge=0)
    available_from: date | None = None
    duration_type: DurationType = DurationType.LONG_TERM
    duration_months: int | None = Field(default=None)
    amenities: list[str] = Field(default_factory=list)
    bachelors_allowed: bool = True
    mixed_gender_allowed: bool = False
    nonveg_cooking_allowed: bool = True
    guest_policy: GuestPolicy = GuestPolicy.SOMETIMES
    preferred_flatmate_gender: str = Field(default="any", pattern="^(any|female|male)$")
    photo_paths: list[str] = Field(default_factory=list, max_length=6)
    description: str | None = Field(default=None, max_length=1000)

    @model_validator(mode="after")
    def validate_listing(self) -> "ListingCreate":
        if self.rent_share > self.rent_total:
            raise ValueError("rent_share cannot exceed rent_total")
        if self.duration_months is not None and self.duration_months not in (3, 6, 12):
            raise ValueError("duration_months must be 3, 6, or 12")
        return self


class ListingUpdate(BaseModel):
    city: str | None = Field(default=None, min_length=1, max_length=80)
    area: str | None = Field(default=None, min_length=1, max_length=120)
    rent_total: int | None = Field(default=None, gt=0)
    rent_share: int | None = Field(default=None, gt=0)
    deposit: int | None = Field(default=None, ge=0)
    available_from: date | None = None
    duration_type: DurationType | None = None
    duration_months: int | None = None
    amenities: list[str] | None = None
    bachelors_allowed: bool | None = None
    mixed_gender_allowed: bool | None = None
    nonveg_cooking_allowed: bool | None = None
    guest_policy: GuestPolicy | None = None
    preferred_flatmate_gender: str | None = Field(default=None, pattern="^(any|female|male)$")
    photo_paths: list[str] | None = Field(default=None, max_length=6)
    description: str | None = Field(default=None, max_length=1000)
    is_active: bool | None = None


class ListingResponse(BaseModel):
    id: UUID
    host_id: UUID
    city: str
    area: str
    rent_total: int
    rent_share: int
    deposit: int
    available_from: date
    duration_type: DurationType
    duration_months: int | None = None
    amenities: list[str]
    bachelors_allowed: bool
    mixed_gender_allowed: bool
    nonveg_cooking_allowed: bool
    guest_policy: GuestPolicy
    preferred_flatmate_gender: str
    photo_paths: list[str]
    description: str | None = None
    is_active: bool
    created_at: datetime
    updated_at: datetime


# ==========================================
# DISCOVER, SWIPE & MATCH SCHEMAS
# ==========================================
class DiscoverCandidate(BaseModel):
    profile: ProfilePublic
    listing: ListingResponse | None = None


class DiscoverResponse(BaseModel):
    items: list[DiscoverCandidate]
    next_cursor: str | None = None


class SwipeRequest(BaseModel):
    to_user: UUID
    listing_id: UUID | None = None
    direction: SwipeDirection


class SwipeResponse(BaseModel):
    matched: bool
    match_id: UUID | None = None


class MatchResponse(BaseModel):
    id: UUID
    other_user: ProfilePublic
    listing_id: UUID | None = None
    status: MatchStatus
    created_at: datetime


class MatchesListResponse(BaseModel):
    items: list[MatchResponse]
    next_cursor: str | None = None


# ==========================================
# VERIFICATION, SAFETY & DEVICES SCHEMAS
# ==========================================
class VerificationCreate(BaseModel):
    type: VerificationType
    document_path: str | None = Field(default=None, max_length=255)
    value: str | None = Field(default=None, max_length=255)

    @model_validator(mode="after")
    def validate_no_aadhaar(self) -> "VerificationCreate":
        if self.value and "aadhaar" in self.value.lower():
            raise ValueError("Aadhaar numbers must not be submitted or stored")
        if not self.document_path and not self.value:
            raise ValueError("Either document_path or value is required")
        return self


class VerificationResponse(BaseModel):
    id: UUID
    user_id: UUID
    type: VerificationType
    status: VerificationStatus
    reason: str | None = None
    created_at: datetime
    updated_at: datetime


class ReportCreate(BaseModel):
    target_id: UUID
    match_id: UUID | None = None
    reason: ReportReason
    details: str | None = Field(default=None, max_length=1000)


class ReportResponse(BaseModel):
    id: UUID
    status: str
    created_at: datetime


class BlockCreate(BaseModel):
    blocked_id: UUID


class DeviceTokenCreate(BaseModel):
    token: str = Field(min_length=1, max_length=512)
    platform: str = Field(default="android", pattern="^(android|ios|web)$")


class AccountExportResponse(BaseModel):
    profile: ProfileMe
    preferences: PreferencesResponse | None = None
    listings: list[ListingResponse]
    consents: list[ConsentResponse]
    verifications: list[VerificationResponse]
