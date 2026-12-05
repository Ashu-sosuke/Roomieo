from typing import Annotated

from fastapi import APIRouter, Depends, status

from app.core.auth import CurrentUserId
from app.models.schemas import (
    AccountExportResponse,
    ConsentCreate,
    ConsentResponse,
    PreferencesResponse,
    PreferencesUpdate,
    ProfileCreate,
    ProfileMe,
    ProfileUpdate,
)
from app.repositories.base import RoomieoRepository
from app.repositories.supabase_repo import get_repository
from app.services.profile_service import ProfileService

router = APIRouter(prefix="/v1", tags=["Profile & Account"])

RepoDep = Annotated[RoomieoRepository, Depends(get_repository)]


def get_profile_service(repo: RepoDep) -> ProfileService:
    return ProfileService(repo)


ProfileServiceDep = Annotated[ProfileService, Depends(get_profile_service)]


@router.post("/profile", response_model=ProfileMe, status_code=status.HTTP_201_CREATED)
async def create_profile(
    body: ProfileCreate,
    user_id: CurrentUserId,
    service: ProfileServiceDep,
) -> ProfileMe:
    return await service.create_profile(user_id, body)


@router.get("/profile/me", response_model=ProfileMe)
async def get_my_profile(
    user_id: CurrentUserId,
    service: ProfileServiceDep,
) -> ProfileMe:
    return await service.get_my_profile(user_id)


@router.put("/profile/me", response_model=ProfileMe)
async def update_my_profile(
    body: ProfileUpdate,
    user_id: CurrentUserId,
    service: ProfileServiceDep,
) -> ProfileMe:
    return await service.update_my_profile(user_id, body)


@router.put("/preferences", response_model=PreferencesResponse)
async def update_preferences(
    body: PreferencesUpdate,
    user_id: CurrentUserId,
    service: ProfileServiceDep,
) -> PreferencesResponse:
    return await service.update_preferences(user_id, body)


@router.post("/consents", response_model=ConsentResponse, status_code=status.HTTP_201_CREATED)
async def record_consent(
    body: ConsentCreate,
    user_id: CurrentUserId,
    service: ProfileServiceDep,
) -> ConsentResponse:
    return await service.record_consent(user_id, body)


@router.get("/account/export", response_model=AccountExportResponse)
async def export_account(
    user_id: CurrentUserId,
    service: ProfileServiceDep,
) -> AccountExportResponse:
    return await service.export_account(user_id)


@router.delete("/account", status_code=status.HTTP_204_NO_CONTENT)
async def delete_account(
    user_id: CurrentUserId,
    service: ProfileServiceDep,
) -> None:
    await service.delete_account(user_id)
