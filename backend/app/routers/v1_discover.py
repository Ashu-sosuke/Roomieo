from typing import Annotated

from fastapi import APIRouter, Depends, Query

from app.core.auth import CurrentUserId
from app.models.schemas import DiscoverResponse, FoodPref, SmokingDrinking
from app.repositories.base import RoomieoRepository
from app.repositories.supabase_repo import get_repository
from app.services.discover_service import DiscoverService

router = APIRouter(prefix="/v1", tags=["Discover"])

RepoDep = Annotated[RoomieoRepository, Depends(get_repository)]


def get_discover_service(repo: RepoDep) -> DiscoverService:
    return DiscoverService(repo)


DiscoverServiceDep = Annotated[DiscoverService, Depends(get_discover_service)]


@router.get("/discover", response_model=DiscoverResponse)
async def get_discover(
    user_id: CurrentUserId,
    service: DiscoverServiceDep,
    city: str | None = None,
    area: str | None = None,
    budget_max: int | None = Query(default=None, ge=0),
    food_pref: FoodPref | None = None,
    smoking: SmokingDrinking | None = None,
    girls_only: bool | None = None,
    cursor: str | None = None,
    limit: int = Query(default=20, ge=1, le=50),
) -> DiscoverResponse:
    return await service.get_discover(
        user_id,
        city=city,
        area=area,
        budget_max=budget_max,
        food_pref=food_pref,
        smoking=smoking,
        girls_only=girls_only,
        cursor=cursor,
        limit=limit,
    )
