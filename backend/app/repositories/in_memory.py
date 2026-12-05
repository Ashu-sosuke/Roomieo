from datetime import UTC, date, datetime, timedelta
from typing import Any
from uuid import UUID, uuid4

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
    VerificationStatus,
)


class InMemoryRepository:
    """In-memory repository for unit and API tests without a live Postgres instance."""

    def __init__(self) -> None:
        self.profiles: dict[UUID, dict[str, Any]] = {}
        self.preferences: dict[UUID, dict[str, Any]] = {}
        self.consents: dict[UUID, list[dict[str, Any]]] = {}
        self.listings: dict[UUID, dict[str, Any]] = {}
        self.swipes: dict[tuple[UUID, UUID], dict[str, Any]] = {}
        self.matches: dict[UUID, dict[str, Any]] = {}
        self.verifications: dict[UUID, list[dict[str, Any]]] = {}
        self.reports: list[dict[str, Any]] = []
        self.blocks: set[tuple[UUID, UUID]] = set()
        self.device_tokens: dict[tuple[UUID, str], str] = {}
        self.admin_actions: list[dict[str, Any]] = []

    async def get_profile(self, user_id: UUID) -> dict[str, Any] | None:
        return self.profiles.get(user_id)

    async def create_profile(self, user_id: UUID, data: ProfileCreate) -> dict[str, Any]:
        now = datetime.now(UTC)
        row = {
            "id": user_id,
            **data.model_dump(),
            "verification_status": VerificationStatus.UNVERIFIED.value,
            "is_active": True,
            "last_active_at": now,
            "created_at": now,
            "updated_at": now,
        }
        self.profiles[user_id] = row
        return row

    async def update_profile(self, user_id: UUID, data: ProfileUpdate) -> dict[str, Any] | None:
        existing = self.profiles.get(user_id)
        if not existing:
            return None
        updates = data.model_dump(exclude_unset=True)
        existing.update(updates)
        existing["updated_at"] = datetime.now(UTC)
        return existing

    async def delete_account(self, user_id: UUID) -> None:
        self.profiles.pop(user_id, None)
        self.preferences.pop(user_id, None)
        self.consents.pop(user_id, None)
        self.verifications.pop(user_id, None)
        self.listings = {k: v for k, v in self.listings.items() if v["host_id"] != user_id}
        self.swipes = {k: v for k, v in self.swipes.items() if user_id not in k}
        self.matches = {
            k: v for k, v in self.matches.items() if v["user_a"] != user_id and v["user_b"] != user_id
        }
        self.blocks = {pair for pair in self.blocks if user_id not in pair}

    async def get_preferences(self, user_id: UUID) -> dict[str, Any] | None:
        return self.preferences.get(user_id)

    async def upsert_preferences(self, user_id: UUID, data: PreferencesUpdate) -> dict[str, Any]:
        now = datetime.now(UTC)
        row = {"user_id": user_id, **data.model_dump(), "created_at": now, "updated_at": now}
        self.preferences[user_id] = row
        return row

    async def record_consent(self, user_id: UUID, data: ConsentCreate) -> dict[str, Any]:
        now = datetime.now(UTC)
        user_consents = self.consents.setdefault(user_id, [])
        for existing in user_consents:
            if existing["type"] == data.type.value and existing["version"] == data.version:
                return existing
        row = {
            "id": uuid4(),
            "user_id": user_id,
            "type": data.type.value,
            "version": data.version,
            "accepted_at": now,
        }
        user_consents.append(row)
        return row

    async def get_consents(self, user_id: UUID) -> list[dict[str, Any]]:
        return list(self.consents.get(user_id, []))

    async def get_my_listings(self, host_id: UUID) -> list[dict[str, Any]]:
        return [v for v in self.listings.values() if v["host_id"] == host_id]

    async def get_listing_by_id(self, listing_id: UUID) -> dict[str, Any] | None:
        return self.listings.get(listing_id)

    async def create_listing(self, host_id: UUID, data: ListingCreate) -> dict[str, Any]:
        now = datetime.now(UTC)
        listing_id = uuid4()
        payload = data.model_dump()
        if payload.get("available_from") is None:
            payload["available_from"] = date.today()
        row = {
            "id": listing_id,
            "host_id": host_id,
            **payload,
            "is_active": True,
            "created_at": now,
            "updated_at": now,
        }
        self.listings[listing_id] = row
        return row

    async def update_listing(self, listing_id: UUID, data: ListingUpdate) -> dict[str, Any] | None:
        existing = self.listings.get(listing_id)
        if not existing:
            return None
        existing.update(data.model_dump(exclude_unset=True))
        existing["updated_at"] = datetime.now(UTC)
        return existing

    async def delete_listing(self, listing_id: UUID) -> bool:
        return self.listings.pop(listing_id, None) is not None

    async def list_discover_profiles(self) -> list[dict[str, Any]]:
        return sorted(
            self.profiles.values(),
            key=lambda p: p["last_active_at"],
            reverse=True,
        )

    async def get_active_listing_for_host(self, host_id: UUID) -> dict[str, Any] | None:
        for listing in self.listings.values():
            if listing["host_id"] == host_id and listing["is_active"]:
                return listing
        return None

    async def get_swiped_user_ids(self, from_user: UUID) -> set[UUID]:
        return {to_u for (f_u, to_u) in self.swipes if f_u == from_user}

    async def get_blocked_user_ids(self, user_id: UUID) -> set[UUID]:
        blocked: set[UUID] = set()
        for blocker, target in self.blocks:
            if blocker == user_id:
                blocked.add(target)
            elif target == user_id:
                blocked.add(blocker)
        return blocked

    async def record_swipe(
        self,
        from_user: UUID,
        to_user: UUID,
        listing_id: UUID | None,
        direction: SwipeDirection,
    ) -> dict[str, Any]:
        now = datetime.now(UTC)
        self.swipes[(from_user, to_user)] = {
            "id": uuid4(),
            "from_user": from_user,
            "to_user": to_user,
            "listing_id": listing_id,
            "direction": direction.value,
            "created_at": now,
        }

        if direction == SwipeDirection.SKIP:
            return {"matched": False, "match_id": None}

        reverse = self.swipes.get((to_user, from_user))
        if reverse and reverse["direction"] == SwipeDirection.LIKE.value:
            user_a, user_b = (from_user, to_user) if str(from_user) < str(to_user) else (to_user, from_user)
            for m in self.matches.values():
                if m["user_a"] == user_a and m["user_b"] == user_b:
                    m["status"] = "active"
                    m["updated_at"] = now
                    return {"matched": True, "match_id": m["id"]}

            match_id = uuid4()
            self.matches[match_id] = {
                "id": match_id,
                "user_a": user_a,
                "user_b": user_b,
                "listing_id": listing_id,
                "status": "active",
                "created_at": now,
                "updated_at": now,
            }
            return {"matched": True, "match_id": match_id}

        return {"matched": False, "match_id": None}

    async def get_matches(self, user_id: UUID) -> list[dict[str, Any]]:
        results = [
            m
            for m in self.matches.values()
            if (m["user_a"] == user_id or m["user_b"] == user_id) and m["status"] == "active"
        ]
        return sorted(results, key=lambda m: m["created_at"], reverse=True)

    async def get_match_by_id(self, match_id: UUID) -> dict[str, Any] | None:
        return self.matches.get(match_id)

    async def update_match_status(self, match_id: UUID, status: str) -> dict[str, Any] | None:
        match = self.matches.get(match_id)
        if not match:
            return None
        match["status"] = status
        match["updated_at"] = datetime.now(UTC)
        return match

    async def create_verification(self, user_id: UUID, data: VerificationCreate) -> dict[str, Any]:
        now = datetime.now(UTC)
        row = {
            "id": uuid4(),
            "user_id": user_id,
            "type": data.type.value,
            "document_path": data.document_path,
            "value": data.value,
            "status": VerificationStatus.PENDING.value,
            "reason": None,
            "created_at": now,
            "updated_at": now,
        }
        self.verifications.setdefault(user_id, []).append(row)
        if user_id in self.profiles:
            self.profiles[user_id]["verification_status"] = VerificationStatus.PENDING.value
        return row

    async def get_verifications(self, user_id: UUID) -> list[dict[str, Any]]:
        return list(self.verifications.get(user_id, []))

    async def create_report(self, reporter_id: UUID, data: ReportCreate) -> dict[str, Any]:
        now = datetime.now(UTC)
        row = {
            "id": uuid4(),
            "reporter_id": reporter_id,
            "target_id": data.target_id,
            "match_id": data.match_id,
            "reason": data.reason.value,
            "details": data.details,
            "status": "open",
            "created_at": now,
        }
        self.reports.append(row)
        return row

    async def create_block(self, blocker_id: UUID, blocked_id: UUID) -> None:
        self.blocks.add((blocker_id, blocked_id))

    async def delete_block(self, blocker_id: UUID, blocked_id: UUID) -> None:
        self.blocks.discard((blocker_id, blocked_id))

    async def upsert_device_token(self, user_id: UUID, token: str, platform: str) -> None:
        self.device_tokens[(user_id, token)] = platform

    async def list_pending_verifications(self) -> list[dict[str, Any]]:
        pending: list[dict[str, Any]] = []
        for rows in self.verifications.values():
            for row in rows:
                if row["status"] == VerificationStatus.PENDING.value:
                    pending.append(row)
        return sorted(pending, key=lambda r: r["created_at"])

    async def review_verification(
        self, verification_id: UUID, admin_id: UUID, status: str, reason: str | None
    ) -> dict[str, Any] | None:
        now = datetime.now(UTC)
        for uid, rows in self.verifications.items():
            for row in rows:
                if row["id"] == verification_id:
                    row["status"] = status
                    row["reason"] = reason
                    row["reviewed_by"] = admin_id
                    row["reviewed_at"] = now
                    row["delete_after"] = now + timedelta(days=30)
                    row["updated_at"] = now
                    if uid in self.profiles:
                        self.profiles[uid]["verification_status"] = status
                    self.admin_actions.append(
                        {
                            "id": uuid4(),
                            "admin_id": admin_id,
                            "action": f"verification_{status}",
                            "target_id": verification_id,
                            "meta": {"user_id": str(uid), "reason": reason},
                            "created_at": now,
                        }
                    )
                    return row
        return None

    async def list_open_reports(self) -> list[dict[str, Any]]:
        return [r for r in self.reports if r["status"] in ("open", "reviewing")]

    async def resolve_report(
        self, report_id: UUID, admin_id: UUID, status: str, note: str | None
    ) -> dict[str, Any] | None:
        now = datetime.now(UTC)
        for row in self.reports:
            if row["id"] == report_id:
                row["status"] = status
                self.admin_actions.append(
                    {
                        "id": uuid4(),
                        "admin_id": admin_id,
                        "action": f"report_{status}",
                        "target_id": report_id,
                        "meta": {"note": note},
                        "created_at": now,
                    }
                )
                return row
        return None
