from typing import Annotated
from uuid import UUID

from fastapi import APIRouter, Depends, status

from app.core.auth import CurrentUserId
from app.models.schemas import (
    BlockCreate,
    DeviceTokenCreate,
    ReportCreate,
    ReportResponse,
    VerificationCreate,
    VerificationResponse,
)
from app.repositories.base import RoomieoRepository
from app.repositories.supabase_repo import get_repository
from app.services.safety_verification_service import SafetyVerificationService

router = APIRouter(prefix="/v1", tags=["Verification, Safety & Devices"])

RepoDep = Annotated[RoomieoRepository, Depends(get_repository)]


def get_safety_service(repo: RepoDep) -> SafetyVerificationService:
    return SafetyVerificationService(repo)


SafetyServiceDep = Annotated[SafetyVerificationService, Depends(get_safety_service)]


@router.post("/verification", response_model=VerificationResponse, status_code=status.HTTP_201_CREATED)
async def submit_verification(
    body: VerificationCreate,
    user_id: CurrentUserId,
    service: SafetyServiceDep,
) -> VerificationResponse:
    return await service.submit_verification(user_id, body)


@router.get("/verification/status", response_model=list[VerificationResponse])
async def get_verification_status(
    user_id: CurrentUserId,
    service: SafetyServiceDep,
) -> list[VerificationResponse]:
    return await service.get_verification_status(user_id)


@router.post("/report", response_model=ReportResponse, status_code=status.HTTP_201_CREATED)
async def submit_report(
    body: ReportCreate,
    user_id: CurrentUserId,
    service: SafetyServiceDep,
) -> ReportResponse:
    return await service.submit_report(user_id, body)


@router.post("/block", status_code=status.HTTP_204_NO_CONTENT)
async def block_user(
    body: BlockCreate,
    user_id: CurrentUserId,
    service: SafetyServiceDep,
) -> None:
    await service.block_user(user_id, body.blocked_id)


@router.delete("/block/{blocked_id}", status_code=status.HTTP_204_NO_CONTENT)
async def unblock_user(
    blocked_id: UUID,
    user_id: CurrentUserId,
    service: SafetyServiceDep,
) -> None:
    await service.unblock_user(user_id, blocked_id)


@router.post("/devices", status_code=status.HTTP_204_NO_CONTENT)
async def register_device(
    body: DeviceTokenCreate,
    user_id: CurrentUserId,
    service: SafetyServiceDep,
) -> None:
    await service.register_device(user_id, body)
