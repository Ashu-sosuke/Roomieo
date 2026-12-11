from uuid import UUID

from fastapi import status

from app.core.errors import AppError
from app.models.schemas import (
    Gender,
    MatchesListResponse,
    MatchResponse,
    MatchStatus,
    SwipeRequest,
    SwipeResponse,
    VerificationStatus,
)
from app.repositories.base import RoomieoRepository
from app.services.profile_service import to_public_profile


class SwipeMatchService:
    def __init__(self, repo: RoomieoRepository) -> None:
        self.repo = repo

    async def record_swipe(self, user_id: UUID, data: SwipeRequest) -> SwipeResponse:
        if user_id == data.to_user:
            raise AppError(
                code="SELF_SWIPE",
                message="You cannot swipe on your own profile.",
                status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            )

        me = await self.repo.get_profile(user_id)
        if not me:
            raise AppError(
                code="PROFILE_NOT_FOUND",
                message="Create a profile before swiping.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        if me["verification_status"] != VerificationStatus.APPROVED.value:
            raise AppError(
                code="VERIFICATION_REQUIRED",
                message="Your profile must be verified before swiping.",
                status_code=status.HTTP_403_FORBIDDEN,
            )

        target = await self.repo.get_profile(data.to_user)
        if not target:
            raise AppError(
                code="TARGET_NOT_FOUND",
                message="Target user not found.",
                status_code=status.HTTP_404_NOT_FOUND,
            )

        # D-032: Enforce strict same-gender matching
        if me["gender"] not in (Gender.MALE.value, Gender.FEMALE.value) or target["gender"] != me["gender"]:
            raise AppError(
                code="SAME_GENDER_REQUIRED",
                message="Roomieo supports same-gender flatmate matching only.",
                status_code=status.HTTP_403_FORBIDDEN,
            )

        blocked_ids = await self.repo.get_blocked_user_ids(user_id)
        if data.to_user in blocked_ids:
            raise AppError(
                code="USER_BLOCKED",
                message="Action not allowed between blocked users.",
                status_code=status.HTTP_403_FORBIDDEN,
            )

        res = await self.repo.record_swipe(user_id, data.to_user, data.listing_id, data.direction)
        return SwipeResponse(
            matched=bool(res.get("matched", False)),
            match_id=res.get("match_id"),
        )

    async def get_matches(
        self,
        user_id: UUID,
        cursor: str | None = None,
        limit: int = 20,
    ) -> MatchesListResponse:
        blocked_ids = await self.repo.get_blocked_user_ids(user_id)
        rows = await self.repo.get_matches(user_id)

        items: list[MatchResponse] = []
        for row in rows:
            other_id = UUID(str(row["user_b"])) if str(row["user_a"]) == str(user_id) else UUID(str(row["user_a"]))
            if other_id in blocked_ids:
                continue
            other_profile = await self.repo.get_profile(other_id)
            if not other_profile:
                continue
            items.append(
                MatchResponse(
                    id=row["id"],
                    other_user=to_public_profile(other_profile),
                    listing_id=row.get("listing_id"),
                    status=MatchStatus(row["status"]),
                    created_at=row["created_at"],
                )
            )

        offset = int(cursor) if cursor and cursor.isdigit() else 0
        page = items[offset : offset + limit]
        next_cursor = str(offset + limit) if offset + limit < len(items) else None
        return MatchesListResponse(items=page, next_cursor=next_cursor)

    async def unmatch(self, user_id: UUID, match_id: UUID) -> None:
        match = await self.repo.get_match_by_id(match_id)
        if not match:
            raise AppError(
                code="MATCH_NOT_FOUND",
                message="Match not found.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        if str(match["user_a"]) != str(user_id) and str(match["user_b"]) != str(user_id):
            raise AppError(
                code="FORBIDDEN",
                message="You are not a participant in this match.",
                status_code=status.HTTP_403_FORBIDDEN,
            )
        await self.repo.update_match_status(match_id, MatchStatus.UNMATCHED.value)
