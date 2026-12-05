from datetime import date
from typing import Any
from uuid import UUID

from fastapi import status

from app.core.errors import AppError
from app.models.schemas import (
    AccountExportResponse,
    ConsentCreate,
    ConsentResponse,
    ListingResponse,
    PreferencesResponse,
    PreferencesUpdate,
    ProfileCreate,
    ProfileMe,
    ProfilePublic,
    ProfileUpdate,
    VerificationResponse,
)
from app.repositories.base import RoomieoRepository


def calculate_age(birth_date: date, today: date | None = None) -> int:
    ref = today or date.today()
    years = ref.year - birth_date.year
    if (ref.month, ref.day) < (birth_date.month, birth_date.day):
        years -= 1
    return years


def to_public_profile(row: dict[str, Any]) -> ProfilePublic:
    bdate = row["birth_date"]
    if isinstance(bdate, str):
        bdate = date.fromisoformat(bdate)
    return ProfilePublic(
        id=row["id"],
        display_name=row["display_name"],
        photo_path=row.get("photo_path"),
        gender=row["gender"],
        age=calculate_age(bdate),
        occupation_type=row["occupation_type"],
        college_or_company=row.get("college_or_company"),
        bio=row.get("bio"),
        budget_min=row["budget_min"],
        budget_max=row["budget_max"],
        food_pref=row["food_pref"],
        smoking=row["smoking"],
        drinking=row["drinking"],
        sleep_type=row["sleep_type"],
        cleanliness=row["cleanliness"],
        guests=row["guests"],
        pets=row["pets"],
        cooking=row["cooking"],
        active_role=row["active_role"],
        girls_only=row["girls_only"],
        verification_status=row["verification_status"],
    )


def to_me_profile(row: dict[str, Any]) -> ProfileMe:
    pub = to_public_profile(row)
    bdate = row["birth_date"]
    if isinstance(bdate, str):
        bdate = date.fromisoformat(bdate)
    return ProfileMe(
        **pub.model_dump(),
        birth_date=bdate,
        is_active=row["is_active"],
        created_at=row["created_at"],
        updated_at=row["updated_at"],
    )


class ProfileService:
    def __init__(self, repo: RoomieoRepository) -> None:
        self.repo = repo

    async def create_profile(self, user_id: UUID, data: ProfileCreate) -> ProfileMe:
        if calculate_age(data.birth_date) < 18:
            raise AppError(
                code="AGE_UNDER_18",
                message="You must be 18 or older to join Roomieo.",
                status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            )
        existing = await self.repo.get_profile(user_id)
        if existing:
            raise AppError(
                code="PROFILE_EXISTS",
                message="Profile already exists for this user.",
                status_code=status.HTTP_409_CONFLICT,
            )
        row = await self.repo.create_profile(user_id, data)
        return to_me_profile(row)

    async def get_my_profile(self, user_id: UUID) -> ProfileMe:
        row = await self.repo.get_profile(user_id)
        if not row:
            raise AppError(
                code="PROFILE_NOT_FOUND",
                message="Profile not found.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        return to_me_profile(row)

    async def update_my_profile(self, user_id: UUID, data: ProfileUpdate) -> ProfileMe:
        existing = await self.repo.get_profile(user_id)
        if not existing:
            raise AppError(
                code="PROFILE_NOT_FOUND",
                message="Profile not found.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        new_min = data.budget_min if data.budget_min is not None else existing["budget_min"]
        new_max = data.budget_max if data.budget_max is not None else existing["budget_max"]
        if new_max < new_min:
            raise AppError(
                code="INVALID_BUDGET",
                message="budget_max must be greater than or equal to budget_min.",
                status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            )
        updated = await self.repo.update_profile(user_id, data)
        assert updated is not None
        return to_me_profile(updated)

    async def update_preferences(self, user_id: UUID, data: PreferencesUpdate) -> PreferencesResponse:
        profile = await self.repo.get_profile(user_id)
        if not profile:
            raise AppError(
                code="PROFILE_NOT_FOUND",
                message="Create a profile before setting preferences.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        row = await self.repo.upsert_preferences(user_id, data)
        return PreferencesResponse(**row)

    async def record_consent(self, user_id: UUID, data: ConsentCreate) -> ConsentResponse:
        profile = await self.repo.get_profile(user_id)
        if not profile:
            raise AppError(
                code="PROFILE_NOT_FOUND",
                message="Create a profile before recording consents.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        row = await self.repo.record_consent(user_id, data)
        return ConsentResponse(**row)

    async def export_account(self, user_id: UUID) -> AccountExportResponse:
        profile = await self.get_my_profile(user_id)
        prefs_row = await self.repo.get_preferences(user_id)
        listings_rows = await self.repo.get_my_listings(user_id)
        consents_rows = await self.repo.get_consents(user_id)
        verifications_rows = await self.repo.get_verifications(user_id)
        return AccountExportResponse(
            profile=profile,
            preferences=PreferencesResponse(**prefs_row) if prefs_row else None,
            listings=[ListingResponse(**row) for row in listings_rows],
            consents=[ConsentResponse(**row) for row in consents_rows],
            verifications=[VerificationResponse(**row) for row in verifications_rows],
        )

    async def delete_account(self, user_id: UUID) -> None:
        await self.repo.delete_account(user_id)
