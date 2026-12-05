from uuid import UUID

from fastapi import status

from app.core.errors import AppError
from app.models.schemas import (
    DeviceTokenCreate,
    ReportCreate,
    ReportResponse,
    VerificationCreate,
    VerificationResponse,
)
from app.repositories.base import RoomieoRepository


class SafetyVerificationService:
    def __init__(self, repo: RoomieoRepository) -> None:
        self.repo = repo

    async def submit_verification(self, user_id: UUID, data: VerificationCreate) -> VerificationResponse:
        profile = await self.repo.get_profile(user_id)
        if not profile:
            raise AppError(
                code="PROFILE_NOT_FOUND",
                message="Create a profile before submitting verification.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        row = await self.repo.create_verification(user_id, data)
        return VerificationResponse(**row)

    async def get_verification_status(self, user_id: UUID) -> list[VerificationResponse]:
        rows = await self.repo.get_verifications(user_id)
        return [VerificationResponse(**row) for row in rows]

    async def submit_report(self, reporter_id: UUID, data: ReportCreate) -> ReportResponse:
        if reporter_id == data.target_id:
            raise AppError(
                code="SELF_REPORT",
                message="You cannot report yourself.",
                status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            )
        row = await self.repo.create_report(reporter_id, data)
        return ReportResponse(id=row["id"], status=row["status"], created_at=row["created_at"])

    async def block_user(self, blocker_id: UUID, blocked_id: UUID) -> None:
        if blocker_id == blocked_id:
            raise AppError(
                code="SELF_BLOCK",
                message="You cannot block yourself.",
                status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            )
        await self.repo.create_block(blocker_id, blocked_id)

    async def unblock_user(self, blocker_id: UUID, blocked_id: UUID) -> None:
        await self.repo.delete_block(blocker_id, blocked_id)

    async def register_device(self, user_id: UUID, data: DeviceTokenCreate) -> None:
        await self.repo.upsert_device_token(user_id, data.token, data.platform)
