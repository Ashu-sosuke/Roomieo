from uuid import UUID

from fastapi import status

from app.core.errors import AppError
from app.models.schemas import ListingCreate, ListingResponse, ListingUpdate
from app.repositories.base import RoomieoRepository


class ListingService:
    def __init__(self, repo: RoomieoRepository) -> None:
        self.repo = repo

    async def create_listing(self, host_id: UUID, data: ListingCreate) -> ListingResponse:
        profile = await self.repo.get_profile(host_id)
        if not profile:
            raise AppError(
                code="PROFILE_NOT_FOUND",
                message="Create a profile before posting a listing.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        existing_active = await self.repo.get_active_listing_for_host(host_id)
        if existing_active:
            raise AppError(
                code="LISTING_ALREADY_ACTIVE",
                message="Only one active listing per host is allowed in Phase 1.",
                status_code=status.HTTP_409_CONFLICT,
            )
        row = await self.repo.create_listing(host_id, data)
        return ListingResponse(**row)

    async def get_my_listings(self, host_id: UUID) -> list[ListingResponse]:
        rows = await self.repo.get_my_listings(host_id)
        return [ListingResponse(**row) for row in rows]

    async def update_listing(self, host_id: UUID, listing_id: UUID, data: ListingUpdate) -> ListingResponse:
        existing = await self.repo.get_listing_by_id(listing_id)
        if not existing:
            raise AppError(
                code="LISTING_NOT_FOUND",
                message="Listing not found.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        if str(existing["host_id"]) != str(host_id):
            raise AppError(
                code="FORBIDDEN",
                message="You can only edit your own listing.",
                status_code=status.HTTP_403_FORBIDDEN,
            )

        new_total = data.rent_total if data.rent_total is not None else existing["rent_total"]
        new_share = data.rent_share if data.rent_share is not None else existing["rent_share"]
        if new_share > new_total:
            raise AppError(
                code="INVALID_RENT",
                message="rent_share cannot exceed rent_total.",
                status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            )

        updated = await self.repo.update_listing(listing_id, data)
        assert updated is not None
        return ListingResponse(**updated)

    async def delete_listing(self, host_id: UUID, listing_id: UUID) -> None:
        existing = await self.repo.get_listing_by_id(listing_id)
        if not existing:
            raise AppError(
                code="LISTING_NOT_FOUND",
                message="Listing not found.",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        if str(existing["host_id"]) != str(host_id):
            raise AppError(
                code="FORBIDDEN",
                message="You can only delete your own listing.",
                status_code=status.HTTP_403_FORBIDDEN,
            )
        await self.repo.delete_listing(listing_id)
