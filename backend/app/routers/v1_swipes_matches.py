from typing import Annotated
from uuid import UUID

from fastapi import APIRouter, Depends, Query, status

from app.core.auth import CurrentUserId
from app.models.schemas import MatchesListResponse, SwipeRequest, SwipeResponse
from app.repositories.base import RoomieoRepository
from app.repositories.supabase_repo import get_repository
from app.services.swipe_match_service import SwipeMatchService

router = APIRouter(prefix="/v1", tags=["Swipes & Matches"])

RepoDep = Annotated[RoomieoRepository, Depends(get_repository)]


def get_swipe_match_service(repo: RepoDep) -> SwipeMatchService:
    return SwipeMatchService(repo)


SwipeMatchServiceDep = Annotated[SwipeMatchService, Depends(get_swipe_match_service)]


@router.post("/swipes", response_model=SwipeResponse)
async def record_swipe(
    body: SwipeRequest,
    user_id: CurrentUserId,
    service: SwipeMatchServiceDep,
) -> SwipeResponse:
    return await service.record_swipe(user_id, body)


@router.get("/matches", response_model=MatchesListResponse)
async def get_matches(
    user_id: CurrentUserId,
    service: SwipeMatchServiceDep,
    cursor: str | None = None,
    limit: int = Query(default=20, ge=1, le=50),
) -> MatchesListResponse:
    return await service.get_matches(user_id, cursor=cursor, limit=limit)


@router.post("/matches/{match_id}/unmatch", status_code=status.HTTP_204_NO_CONTENT)
async def unmatch(
    match_id: UUID,
    user_id: CurrentUserId,
    service: SwipeMatchServiceDep,
) -> None:
    await service.unmatch(user_id, match_id)
