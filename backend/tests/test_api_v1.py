from datetime import date, timedelta
from typing import Any
from uuid import UUID, uuid4

import jwt
import pytest
from fastapi.testclient import TestClient

from app.config import settings
from app.main import app
from app.models.schemas import VerificationStatus
from app.repositories.in_memory import InMemoryRepository
from app.repositories.supabase_repo import set_repository_override

client = TestClient(app)


def make_jwt(user_id: UUID) -> dict[str, str]:
    token = jwt.encode({"sub": str(user_id)}, settings.SUPABASE_JWT_SECRET, algorithm="HS256")
    return {"Authorization": f"Bearer {token}"}


def sample_profile_payload(
    *,
    display_name: str = "Aarav",
    gender: str = "male",
    birth_date: str | None = None,
    girls_only: bool = False,
) -> dict[str, Any]:
    if birth_date is None:
        birth_date = (date.today() - timedelta(days=365 * 22)).isoformat()
    return {
        "display_name": display_name,
        "gender": gender,
        "birth_date": birth_date,
        "occupation_type": "student",
        "college_or_company": "Graphic Era University",
        "bio": "Chill CS student in Dehradun",
        "budget_min": 6000,
        "budget_max": 12000,
        "food_pref": "veg",
        "smoking": "no",
        "drinking": "no",
        "sleep_type": "night_owl",
        "cleanliness": 4,
        "guests": "sometimes",
        "pets": "ok",
        "cooking": "sometimes",
        "active_role": "seeker",
        "girls_only": girls_only,
    }


@pytest.fixture(autouse=True)
def reset_repo() -> InMemoryRepository:
    repo = InMemoryRepository()
    set_repository_override(repo)
    return repo


def test_auth_required_on_protected_routes() -> None:
    res = client.get("/v1/profile/me")
    assert res.status_code == 401
    assert res.json()["error"]["code"] == "UNAUTHORIZED"

    bad_res = client.get("/v1/profile/me", headers={"Authorization": "Bearer not-a-jwt"})
    assert bad_res.status_code == 401
    assert bad_res.json()["error"]["code"] == "INVALID_TOKEN"


def test_profile_create_enforces_18_plus_and_returns_profile(reset_repo: InMemoryRepository) -> None:
    minor_id = uuid4()
    minor_dob = (date.today() - timedelta(days=365 * 16)).isoformat()
    minor_res = client.post(
        "/v1/profile",
        json=sample_profile_payload(birth_date=minor_dob),
        headers=make_jwt(minor_id),
    )
    assert minor_res.status_code == 422
    assert minor_res.json()["error"]["code"] == "AGE_UNDER_18"

    adult_id = uuid4()
    adult_res = client.post(
        "/v1/profile",
        json=sample_profile_payload(display_name="Aarav"),
        headers=make_jwt(adult_id),
    )
    assert adult_res.status_code == 201
    assert adult_res.json()["display_name"] == "Aarav"
    assert adult_res.json()["age"] >= 21


def test_preferences_consents_and_account_export_delete() -> None:
    uid = uuid4()
    headers = make_jwt(uid)
    assert client.post("/v1/profile", json=sample_profile_payload(), headers=headers).status_code == 201

    pref_res = client.put(
        "/v1/preferences",
        json={"city": "Dehradun", "areas": ["Rajpur Road"], "pref_gender": "any", "budget_min": 6000, "budget_max": 12000},
        headers=headers,
    )
    assert pref_res.status_code == 200
    assert pref_res.json()["city"] == "Dehradun"

    consent_res = client.post("/v1/consents", json={"type": "age_18", "version": "1.0"}, headers=headers)
    assert consent_res.status_code == 201

    export_res = client.get("/v1/account/export", headers=headers)
    assert export_res.status_code == 200
    assert export_res.json()["profile"]["id"] == str(uid)
    assert len(export_res.json()["consents"]) == 1

    del_res = client.delete("/v1/account", headers=headers)
    assert del_res.status_code == 204
    assert client.get("/v1/profile/me", headers=headers).status_code == 404


def test_listings_crud_and_ownership() -> None:
    host_id = uuid4()
    other_id = uuid4()
    client.post("/v1/profile", json=sample_profile_payload(), headers=make_jwt(host_id))
    client.post("/v1/profile", json=sample_profile_payload(display_name="Other"), headers=make_jwt(other_id))

    # Invalid rent_share > rent_total
    bad = client.post(
        "/v1/listings",
        json={"city": "Dehradun", "area": "Jakhan", "rent_total": 10000, "rent_share": 15000},
        headers=make_jwt(host_id),
    )
    assert bad.status_code == 422

    # Valid listing
    created = client.post(
        "/v1/listings",
        json={"city": "Dehradun", "area": "Jakhan", "rent_total": 20000, "rent_share": 10000},
        headers=make_jwt(host_id),
    )
    assert created.status_code == 201
    listing_id = created.json()["id"]

    # Non-owner forbidden
    forbidden = client.put(
        f"/v1/listings/{listing_id}",
        json={"rent_share": 9000},
        headers=make_jwt(other_id),
    )
    assert forbidden.status_code == 403

    # Owner update succeeds
    updated = client.put(
        f"/v1/listings/{listing_id}",
        json={"rent_share": 9500},
        headers=make_jwt(host_id),
    )
    assert updated.status_code == 200
    assert updated.json()["rent_share"] == 9500


def test_discover_verification_and_girls_only_rules(reset_repo: InMemoryRepository) -> None:
    u_male = uuid4()
    u_female = uuid4()
    u_female_2 = uuid4()

    client.post("/v1/profile", json=sample_profile_payload(display_name="Aarav", gender="male"), headers=make_jwt(u_male))
    client.post("/v1/profile", json=sample_profile_payload(display_name="Riya", gender="female", girls_only=True), headers=make_jwt(u_female))
    client.post("/v1/profile", json=sample_profile_payload(display_name="Tanya", gender="female", girls_only=True), headers=make_jwt(u_female_2))

    # Unverified user blocked from Discover (D-008)
    unverified_res = client.get("/v1/discover", headers=make_jwt(u_male))
    assert unverified_res.status_code == 403
    assert unverified_res.json()["error"]["code"] == "VERIFICATION_REQUIRED"

    # Approve all users
    for uid in (u_male, u_female, u_female_2):
        reset_repo.profiles[uid]["verification_status"] = VerificationStatus.APPROVED.value

    # Male cannot use girls_only=true (D-013)
    male_girls_only = client.get("/v1/discover?girls_only=true", headers=make_jwt(u_male))
    assert male_girls_only.status_code == 403

    # Male browsing normally does NOT see female profiles (same-gender only D-032)
    male_discover = client.get("/v1/discover", headers=make_jwt(u_male))
    assert male_discover.status_code == 200
    assert male_discover.json()["items"] == []

    # Cross-gender swipe is forbidden (D-032)
    cross_swipe = client.post(
        "/v1/swipes",
        json={"to_user": str(u_female), "direction": "like"},
        headers=make_jwt(u_male),
    )
    assert cross_swipe.status_code == 403
    assert cross_swipe.json()["error"]["code"] == "SAME_GENDER_REQUIRED"

    # Verified female with girls_only sees other verified female
    female_discover = client.get("/v1/discover?girls_only=true", headers=make_jwt(u_female))
    assert female_discover.status_code == 200
    items = female_discover.json()["items"]
    assert len(items) == 1
    assert items[0]["profile"]["display_name"] == "Tanya"
    assert "birth_date" not in items[0]["profile"]


def test_swipe_mutual_match_unmatch_and_block(reset_repo: InMemoryRepository) -> None:
    u1 = uuid4()
    u2 = uuid4()
    client.post("/v1/profile", json=sample_profile_payload(display_name="Aarav"), headers=make_jwt(u1))
    client.post("/v1/profile", json=sample_profile_payload(display_name="Kabir"), headers=make_jwt(u2))
    reset_repo.profiles[u1]["verification_status"] = VerificationStatus.APPROVED.value
    reset_repo.profiles[u2]["verification_status"] = VerificationStatus.APPROVED.value

    # Self-swipe rejected
    self_res = client.post("/v1/swipes", json={"to_user": str(u1), "direction": "like"}, headers=make_jwt(u1))
    assert self_res.status_code == 422

    # First like -> not matched yet
    s1 = client.post("/v1/swipes", json={"to_user": str(u2), "direction": "like"}, headers=make_jwt(u1))
    assert s1.status_code == 200
    assert s1.json()["matched"] is False

    # Mutual like -> match created
    s2 = client.post("/v1/swipes", json={"to_user": str(u1), "direction": "like"}, headers=make_jwt(u2))
    assert s2.status_code == 200
    assert s2.json()["matched"] is True
    match_id = s2.json()["match_id"]
    assert match_id is not None

    # Matches list
    matches = client.get("/v1/matches", headers=make_jwt(u1))
    assert matches.status_code == 200
    assert len(matches.json()["items"]) == 1
    assert matches.json()["items"][0]["other_user"]["display_name"] == "Kabir"

    # Unmatch
    unmatch = client.post(f"/v1/matches/{match_id}/unmatch", headers=make_jwt(u1))
    assert unmatch.status_code == 204
    assert client.get("/v1/matches", headers=make_jwt(u1)).json()["items"] == []

    # Block prevents further swiping
    assert client.post("/v1/block", json={"blocked_id": str(u2)}, headers=make_jwt(u1)).status_code == 204
    blocked_swipe = client.post("/v1/swipes", json={"to_user": str(u2), "direction": "like"}, headers=make_jwt(u1))
    assert blocked_swipe.status_code == 403


def test_verification_blocks_aadhaar_and_accepts_college_id() -> None:
    uid = uuid4()
    headers = make_jwt(uid)
    client.post("/v1/profile", json=sample_profile_payload(), headers=headers)

    bad = client.post(
        "/v1/verification",
        json={"type": "college_id", "value": "aadhaar-1234"},
        headers=headers,
    )
    assert bad.status_code == 422

    ok = client.post(
        "/v1/verification",
        json={"type": "college_id", "document_path": "verification-docs/id.jpg"},
        headers=headers,
    )
    assert ok.status_code == 201
    assert ok.json()["status"] == "pending"

    status_res = client.get("/v1/verification/status", headers=headers)
    assert status_res.status_code == 200
    assert len(status_res.json()) == 1
