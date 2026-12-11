from uuid import UUID

from fastapi import status

from app.core.errors import AppError
from app.models.schemas import (
    DiscoverCandidate,
    DiscoverResponse,
    FoodPref,
    Gender,
    ListingResponse,
    SmokingDrinking,
    VerificationStatus,
)
from app.repositories.base import RoomieoRepository
from app.services.profile_service import to_public_profile


class DiscoverService:
    def __init__(self, repo: RoomieoRepository) -> None:
        self.repo = repo

    async def get_discover(
        self,
        user_id: UUID,
        *,
        city: str | None = None,
        area: str | None = None,
        budget_max: int | None = None,
        food_pref: FoodPref | None = None,
        smoking: SmokingDrinking | None = None,
        girls_only: bool | None = None,
        cursor: str | None = None,
        limit: int = 20,
    ) -> DiscoverResponse:
        me = await self.repo.get_profile(user_id)
        if not me:
            raise AppError(
                code="PROFILE_NOT_FOUND",
                message="Create a profile before browsing Discover.",
                status_code=status.HTTP_404_NOT_FOUND,
            )

        # D-008: Unverified users cannot browse Discover
        if me["verification_status"] != VerificationStatus.APPROVED.value:
            raise AppError(
                code="VERIFICATION_REQUIRED",
                message="Your profile must be verified before browsing Discover.",
                status_code=status.HTTP_403_FORBIDDEN,
            )

        # D-032: Strict same-gender matching (male -> male, female -> female)
        my_gender = me["gender"]
        if my_gender not in (Gender.MALE.value, Gender.FEMALE.value):
            return DiscoverResponse(items=[], next_cursor=None)

        # D-013: Only verified female users can use girls_only mode
        effective_girls_only = bool(girls_only) if girls_only is not None else bool(me["girls_only"])
        if effective_girls_only and my_gender != Gender.FEMALE.value:
            raise AppError(
                code="GIRLS_ONLY_RESTRICTED",
                message="Girls-only mode is restricted to verified female users.",
                status_code=status.HTTP_403_FORBIDDEN,
            )

        swiped_ids = await self.repo.get_swiped_user_ids(user_id)
        blocked_ids = await self.repo.get_blocked_user_ids(user_id)
        all_profiles = await self.repo.list_discover_profiles()

        candidates: list[DiscoverCandidate] = []
        for row in all_profiles:
            cand_id = UUID(str(row["id"]))
            if cand_id == user_id or cand_id in swiped_ids or cand_id in blocked_ids:
                continue
            if not row["is_active"] or row["verification_status"] != VerificationStatus.APPROVED.value:
                continue

            # D-032: Same-gender only
            if row["gender"] != my_gender:
                continue

            # D-013: Girls-only visibility enforcement
            if row["girls_only"] and my_gender != Gender.FEMALE.value:
                continue
            if effective_girls_only and row["gender"] != Gender.FEMALE.value:
                continue

            if food_pref and row["food_pref"] != food_pref.value:
                continue
            if smoking and row["smoking"] != smoking.value:
                continue
            if budget_max is not None and row["budget_min"] > budget_max:
                continue

            listing_row = await self.repo.get_active_listing_for_host(cand_id)
            if city and listing_row and listing_row["city"].lower() != city.lower():
                continue
            if area and listing_row and listing_row["area"].lower() != area.lower():
                continue

            candidates.append(
                DiscoverCandidate(
                    profile=to_public_profile(row),
                    listing=ListingResponse(**listing_row) if listing_row else None,
                )
            )

        offset = int(cursor) if cursor and cursor.isdigit() else 0
        page = candidates[offset : offset + limit]
        next_cursor = str(offset + limit) if offset + limit < len(candidates) else None
        return DiscoverResponse(items=page, next_cursor=next_cursor)
