from datetime import UTC, datetime, timedelta
from functools import lru_cache
from typing import Any, cast
from uuid import UUID

from supabase import Client, create_client

from app.config import settings
from app.models.schemas import (
    ConsentCreate,
    ListingCreate,
    ListingUpdate,
    PreferencesUpdate,
    ProfileCreate,
    ProfileUpdate,
    ReportCreate,
    SwipeDirection,
    VerificationCreate,
)
from app.repositories.base import RoomieoRepository


@lru_cache(maxsize=1)
def get_supabase_admin_client() -> Client:
    return create_client(settings.SUPABASE_URL, settings.SUPABASE_SERVICE_ROLE_KEY)


def _maybe_dict(res: Any) -> dict[str, Any] | None:
    if res is None or getattr(res, "data", None) is None:
        return None
    return cast(dict[str, Any], res.data)


def _first_dict(res: Any) -> dict[str, Any]:
    rows = cast(list[dict[str, Any]], res.data)
    return rows[0]


def _dict_list(res: Any) -> list[dict[str, Any]]:
    data = getattr(res, "data", None)
    if not data:
        return []
    return cast(list[dict[str, Any]], data)


class SupabaseRepository:
    """Production Supabase Postgres repository using the service-role client."""

    def __init__(self, client: Client | None = None) -> None:
        self.client = client or get_supabase_admin_client()

    async def get_profile(self, user_id: UUID) -> dict[str, Any] | None:
        res = self.client.table("profiles").select("*").eq("id", str(user_id)).maybe_single().execute()
        return _maybe_dict(res)

    async def create_profile(self, user_id: UUID, data: ProfileCreate) -> dict[str, Any]:
        payload = {"id": str(user_id), **data.model_dump(mode="json")}
        res = self.client.table("profiles").insert(payload).execute()
        return _first_dict(res)

    async def update_profile(self, user_id: UUID, data: ProfileUpdate) -> dict[str, Any] | None:
        updates = data.model_dump(exclude_unset=True, mode="json")
        if not updates:
            return await self.get_profile(user_id)
        res = self.client.table("profiles").update(updates).eq("id", str(user_id)).execute()
        rows = _dict_list(res)
        return rows[0] if rows else None

    async def delete_account(self, user_id: UUID) -> None:
        self.client.rpc("delete_account", {"p_user_id": str(user_id)}).execute()

    async def get_preferences(self, user_id: UUID) -> dict[str, Any] | None:
        res = self.client.table("preferences").select("*").eq("user_id", str(user_id)).maybe_single().execute()
        return _maybe_dict(res)

    async def upsert_preferences(self, user_id: UUID, data: PreferencesUpdate) -> dict[str, Any]:
        payload = {"user_id": str(user_id), **data.model_dump(mode="json")}
        res = self.client.table("preferences").upsert(payload).execute()
        return _first_dict(res)

    async def record_consent(self, user_id: UUID, data: ConsentCreate) -> dict[str, Any]:
        payload = {"user_id": str(user_id), **data.model_dump(mode="json")}
        res = self.client.table("consents").upsert(payload, on_conflict="user_id,type,version").execute()
        return _first_dict(res)

    async def get_consents(self, user_id: UUID) -> list[dict[str, Any]]:
        res = self.client.table("consents").select("*").eq("user_id", str(user_id)).execute()
        return _dict_list(res)

    async def get_my_listings(self, host_id: UUID) -> list[dict[str, Any]]:
        res = self.client.table("listings").select("*").eq("host_id", str(host_id)).execute()
        return _dict_list(res)

    async def get_listing_by_id(self, listing_id: UUID) -> dict[str, Any] | None:
        res = self.client.table("listings").select("*").eq("id", str(listing_id)).maybe_single().execute()
        return _maybe_dict(res)

    async def create_listing(self, host_id: UUID, data: ListingCreate) -> dict[str, Any]:
        payload = {"host_id": str(host_id), **data.model_dump(mode="json", exclude_none=True)}
        res = self.client.table("listings").insert(payload).execute()
        return _first_dict(res)

    async def update_listing(self, listing_id: UUID, data: ListingUpdate) -> dict[str, Any] | None:
        updates = data.model_dump(exclude_unset=True, mode="json")
        res = self.client.table("listings").update(updates).eq("id", str(listing_id)).execute()
        rows = _dict_list(res)
        return rows[0] if rows else None

    async def delete_listing(self, listing_id: UUID) -> bool:
        res = self.client.table("listings").delete().eq("id", str(listing_id)).execute()
        return bool(_dict_list(res))

    async def list_discover_profiles(self) -> list[dict[str, Any]]:
        res = (
            self.client.table("profiles")
            .select("*")
            .eq("is_active", True)
            .eq("verification_status", "approved")
            .order("last_active_at", desc=True)
            .execute()
        )
        return _dict_list(res)

    async def get_active_listing_for_host(self, host_id: UUID) -> dict[str, Any] | None:
        res = (
            self.client.table("listings")
            .select("*")
            .eq("host_id", str(host_id))
            .eq("is_active", True)
            .maybe_single()
            .execute()
        )
        return _maybe_dict(res)

    async def get_swiped_user_ids(self, from_user: UUID) -> set[UUID]:
        res = self.client.table("swipes").select("to_user").eq("from_user", str(from_user)).execute()
        return {UUID(str(row["to_user"])) for row in _dict_list(res)}

    async def get_blocked_user_ids(self, user_id: UUID) -> set[UUID]:
        uid = str(user_id)
        res = (
            self.client.table("blocks")
            .select("blocker_id,blocked_id")
            .or_(f"blocker_id.eq.{uid},blocked_id.eq.{uid}")
            .execute()
        )
        blocked: set[UUID] = set()
        for row in _dict_list(res):
            b_id = UUID(str(row["blocker_id"]))
            t_id = UUID(str(row["blocked_id"]))
            blocked.add(t_id if b_id == user_id else b_id)
        return blocked

    async def record_swipe(
        self,
        from_user: UUID,
        to_user: UUID,
        listing_id: UUID | None,
        direction: SwipeDirection,
    ) -> dict[str, Any]:
        res = self.client.rpc(
            "record_swipe",
            {
                "p_from_user": str(from_user),
                "p_to_user": str(to_user),
                "p_listing_id": str(listing_id) if listing_id else None,
                "p_direction": direction.value,
            },
        ).execute()
        return cast(dict[str, Any], res.data)

    async def get_matches(self, user_id: UUID) -> list[dict[str, Any]]:
        uid = str(user_id)
        res = (
            self.client.table("matches")
            .select("*")
            .eq("status", "active")
            .or_(f"user_a.eq.{uid},user_b.eq.{uid}")
            .order("created_at", desc=True)
            .execute()
        )
        return _dict_list(res)

    async def get_match_by_id(self, match_id: UUID) -> dict[str, Any] | None:
        res = self.client.table("matches").select("*").eq("id", str(match_id)).maybe_single().execute()
        return _maybe_dict(res)

    async def update_match_status(self, match_id: UUID, status: str) -> dict[str, Any] | None:
        res = self.client.table("matches").update({"status": status}).eq("id", str(match_id)).execute()
        rows = _dict_list(res)
        return rows[0] if rows else None

    async def create_verification(self, user_id: UUID, data: VerificationCreate) -> dict[str, Any]:
        payload = {"user_id": str(user_id), **data.model_dump(mode="json", exclude_none=True)}
        res = self.client.table("verifications").insert(payload).execute()
        return _first_dict(res)

    async def get_verifications(self, user_id: UUID) -> list[dict[str, Any]]:
        res = (
            self.client.table("verifications")
            .select("*")
            .eq("user_id", str(user_id))
            .order("created_at", desc=True)
            .execute()
        )
        return _dict_list(res)

    async def create_report(self, reporter_id: UUID, data: ReportCreate) -> dict[str, Any]:
        payload = {"reporter_id": str(reporter_id), **data.model_dump(mode="json", exclude_none=True)}
        res = self.client.table("reports").insert(payload).execute()
        return _first_dict(res)

    async def create_block(self, blocker_id: UUID, blocked_id: UUID) -> None:
        self.client.table("blocks").upsert({"blocker_id": str(blocker_id), "blocked_id": str(blocked_id)}).execute()

    async def delete_block(self, blocker_id: UUID, blocked_id: UUID) -> None:
        self.client.table("blocks").delete().eq("blocker_id", str(blocker_id)).eq("blocked_id", str(blocked_id)).execute()

    async def upsert_device_token(self, user_id: UUID, token: str, platform: str) -> None:
        self.client.table("device_tokens").upsert(
            {"user_id": str(user_id), "token": token, "platform": platform},
            on_conflict="user_id,token",
        ).execute()

    async def list_pending_verifications(self) -> list[dict[str, Any]]:
        res = (
            self.client.table("verifications")
            .select("*")
            .eq("status", "pending")
            .order("created_at")
            .execute()
        )
        return _dict_list(res)

    async def review_verification(
        self, verification_id: UUID, admin_id: UUID, status: str, reason: str | None
    ) -> dict[str, Any] | None:
        now = datetime.now(UTC)
        delete_after = (now + timedelta(days=30)).isoformat()
        res = (
            self.client.table("verifications")
            .update(
                {
                    "status": status,
                    "reason": reason,
                    "reviewed_by": str(admin_id),
                    "reviewed_at": now.isoformat(),
                    "delete_after": delete_after,
                }
            )
            .eq("id", str(verification_id))
            .execute()
        )
        rows = _dict_list(res)
        if not rows:
            return None
        row = rows[0]
        user_id = str(row["user_id"])
        self.client.table("profiles").update({"verification_status": status}).eq("id", user_id).execute()
        self.client.table("admin_actions").insert(
            {
                "admin_id": str(admin_id),
                "action": f"verification_{status}",
                "target_id": str(verification_id),
                "meta": {"user_id": user_id, "reason": reason},
            }
        ).execute()
        return row

    async def list_open_reports(self) -> list[dict[str, Any]]:
        res = (
            self.client.table("reports")
            .select("*")
            .in_("status", ["open", "reviewing"])
            .order("created_at")
            .execute()
        )
        return _dict_list(res)

    async def resolve_report(
        self, report_id: UUID, admin_id: UUID, status: str, note: str | None
    ) -> dict[str, Any] | None:
        res = self.client.table("reports").update({"status": status}).eq("id", str(report_id)).execute()
        rows = _dict_list(res)
        if not rows:
            return None
        self.client.table("admin_actions").insert(
            {
                "admin_id": str(admin_id),
                "action": f"report_{status}",
                "target_id": str(report_id),
                "meta": {"note": note},
            }
        ).execute()
        return rows[0]


_repo_override: RoomieoRepository | None = None


def set_repository_override(repo: RoomieoRepository | None) -> None:
    global _repo_override
    _repo_override = repo


def get_repository() -> RoomieoRepository:
    if _repo_override is not None:
        return _repo_override
    return SupabaseRepository()
