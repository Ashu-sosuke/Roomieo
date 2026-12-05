from typing import Any
from uuid import UUID

from fastapi import status

from app.core.errors import AppError
from app.models.schemas import VerificationStatus
from app.repositories.base import RoomieoRepository


class AdminService:
    def __init__(self, repo: RoomieoRepository) -> None:
        self.repo = repo

    async def get_dashboard_data(self) -> dict[str, list[dict[str, Any]]]:
        verifications = await self.repo.list_pending_verifications()
        reports = await self.repo.list_open_reports()
        return {"verifications": verifications, "reports": reports}

    async def review_verification(
        self,
        verification_id: UUID,
        admin_id: UUID,
        *,
        approve: bool,
        reason: str | None = None,
    ) -> dict[str, Any]:
        target_status = (
            VerificationStatus.APPROVED.value if approve else VerificationStatus.REJECTED.value
        )
        if not approve and (not reason or not reason.strip()):
            raise AppError(
                code="REASON_REQUIRED",
                message="A rejection reason is required.",
                status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            )
        row = await self.repo.review_verification(
            verification_id=verification_id,
            admin_id=admin_id,
            status=target_status,
            reason=reason.strip() if reason else None,
        )
        if not row:
            raise AppError(
                code="VERIFICATION_NOT_FOUND",
                message="Verification request not found.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        return row

    async def resolve_report(
        self,
        report_id: UUID,
        admin_id: UUID,
        *,
        action_status: str = "resolved",
        note: str | None = None,
    ) -> dict[str, Any]:
        if action_status not in ("resolved", "dismissed"):
            raise AppError(
                code="INVALID_STATUS",
                message="Report status must be 'resolved' or 'dismissed'.",
                status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            )
        row = await self.repo.resolve_report(
            report_id=report_id,
            admin_id=admin_id,
            status=action_status,
            note=note,
        )
        if not row:
            raise AppError(
                code="REPORT_NOT_FOUND",
                message="Report not found.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        return row
