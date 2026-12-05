from typing import Annotated
from uuid import UUID

from fastapi import APIRouter, Depends, status

from app.core.auth import CurrentUserId
from app.models.schemas import ListingCreate, ListingResponse, ListingUpdate
from app.repositories.base import RoomieoRepository
from app.repositories.supabase_repo import get_repository
from app.services.listing_service import ListingService

router = APIRouter(prefix="/v1/listings", tags=["Listings"])

RepoDep = Annotated[RoomieoRepository, Depends(get_repository)]


def get_listing_service(repo: RepoDep) -> ListingService:
    return ListingService(repo)


ListingServiceDep = Annotated[ListingService, Depends(get_listing_service)]


@router.post("", response_model=ListingResponse, status_code=status.HTTP_201_CREATED)
async def create_listing(
    body: ListingCreate,
    user_id: CurrentUserId,
    service: ListingServiceDep,
) -> ListingResponse:
    return await service.create_listing(user_id, body)


@router.get("/mine", response_model=list[ListingResponse])
async def get_my_listings(
    user_id: CurrentUserId,
    service: ListingServiceDep,
) -> list[ListingResponse]:
    return await service.get_my_listings(user_id)


@router.put("/{listing_id}", response_model=ListingResponse)
async def update_listing(
    listing_id: UUID,
    body: ListingUpdate,
    user_id: CurrentUserId,
    service: ListingServiceDep,
) -> ListingResponse:
    return await service.update_listing(user_id, listing_id, body)


@router.delete("/{listing_id}", status_code=status.HTTP_204_NO_CONTENT)
async def delete_listing(
    listing_id: UUID,
    user_id: CurrentUserId,
    service: ListingServiceDep,
) -> None:
    await service.delete_listing(user_id, listing_id)
