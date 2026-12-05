from datetime import date, timedelta
from uuid import UUID, uuid4

import jwt
import pytest
from fastapi.testclient import TestClient

from app.config import settings
from app.main import app
from app.repositories.in_memory import InMemoryRepository
from app.repositories.supabase_repo import set_repository_override

client = TestClient(app)


def make_jwt(user_id: UUID, *, is_admin: bool = False) -> dict[str, str]:
    payload: dict[str, object] = {"sub": str(user_id)}
    if is_admin:
        payload["app_metadata"] = {"role": "admin"}
    token = jwt.encode(payload, settings.SUPABASE_JWT_SECRET, algorithm="HS256")
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture(autouse=True)
def reset_repo() -> InMemoryRepository:
    repo = InMemoryRepository()
    set_repository_override(repo)
    return repo


def test_admin_requires_admin_role() -> None:
    # Unauthenticated -> 401
    assert client.get("/admin").status_code == 401

    # Regular user JWT -> 403 Forbidden
    user_id = uuid4()
    res = client.get("/admin", headers=make_jwt(user_id, is_admin=False))
    assert res.status_code == 403
    assert res.json()["error"]["code"] == "FORBIDDEN"


def test_admin_dashboard_and_verification_review(reset_repo: InMemoryRepository) -> None:
    user_id = uuid4()
    admin_id = uuid4()
    dob = (date.today() - timedelta(days=365 * 22)).isoformat()

    # Create user profile & submit verification
    client.post(
        "/v1/profile",
        json={
            "display_name": "Riya",
            "gender": "female",
            "birth_date": dob,
            "occupation_type": "student",
            "budget_min": 8000,
            "budget_max": 12000,
            "food_pref": "veg",
        },
        headers=make_jwt(user_id),
    )
    ver_res = client.post(
        "/v1/verification",
        json={"type": "college_id", "document_path": "verification-docs/riya.jpg"},
        headers=make_jwt(user_id),
    )
    assert ver_res.status_code == 201
    ver_id = ver_res.json()["id"]

    # Admin loads dashboard HTML
    dash_res = client.get("/admin", headers=make_jwt(admin_id, is_admin=True))
    assert dash_res.status_code == 200
    assert "Roomieo Admin" in dash_res.text
    assert "college_id" in dash_res.text

    # Admin approves verification
    approve_res = client.post(
        f"/admin/verifications/{ver_id}/approve",
        headers=make_jwt(admin_id, is_admin=True),
    )
    assert approve_res.status_code == 200
    assert "approved" in approve_res.text
    assert reset_repo.profiles[user_id]["verification_status"] == "approved"
    assert reset_repo.verifications[user_id][0]["delete_after"] is not None
    assert len(reset_repo.admin_actions) == 1
    assert reset_repo.admin_actions[0]["action"] == "verification_approved"


def test_admin_reject_verification_and_resolve_report(reset_repo: InMemoryRepository) -> None:
    u1 = uuid4()
    u2 = uuid4()
    admin_id = uuid4()
    dob = (date.today() - timedelta(days=365 * 23)).isoformat()

    client.post(
        "/v1/profile",
        json={
            "display_name": "Kabir",
            "gender": "male",
            "birth_date": dob,
            "occupation_type": "working",
            "budget_min": 8000,
            "budget_max": 15000,
            "food_pref": "eggetarian",
        },
        headers=make_jwt(u1),
    )
    ver_id = client.post(
        "/v1/verification",
        json={"type": "linkedin", "value": "https://linkedin.com/in/kabir"},
        headers=make_jwt(u1),
    ).json()["id"]

    rej_res = client.post(
        f"/admin/verifications/{ver_id}/reject",
        data={"reason": "Profile name mismatch"},
        headers=make_jwt(admin_id, is_admin=True),
    )
    assert rej_res.status_code == 200
    assert "rejected" in rej_res.text
    assert reset_repo.profiles[u1]["verification_status"] == "rejected"

    # Submit report and resolve as admin
    rep_id = client.post(
        "/v1/report",
        json={"target_id": str(u2), "reason": "broker", "details": "Asking brokerage fee"},
        headers=make_jwt(u1),
    ).json()["id"]

    res_report = client.post(
        f"/admin/reports/{rep_id}/resolve",
        data={"action_status": "resolved", "note": "Account suspended"},
        headers=make_jwt(admin_id, is_admin=True),
    )
    assert res_report.status_code == 200
    assert "resolved" in res_report.text
    assert reset_repo.reports[0]["status"] == "resolved"
