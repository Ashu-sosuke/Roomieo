import json
from html import escape
from typing import Annotated, Any
from urllib.parse import parse_qs
from uuid import UUID

from fastapi import APIRouter, Depends, Request
from fastapi.responses import HTMLResponse

from app.core.auth import AdminUserId
from app.repositories.base import RoomieoRepository
from app.repositories.supabase_repo import get_repository
from app.services.admin_service import AdminService

router = APIRouter(prefix="/admin", tags=["Admin"])

RepoDep = Annotated[RoomieoRepository, Depends(get_repository)]


def get_admin_service(repo: RepoDep) -> AdminService:
    return AdminService(repo)


AdminServiceDep = Annotated[AdminService, Depends(get_admin_service)]


def _render_verification_row(v: dict[str, Any]) -> str:
    vid = escape(str(v["id"]))
    vtype = escape(str(v.get("type", "")))
    val = escape(str(v.get("value") or v.get("document_path") or "—"))
    vstatus = escape(str(v.get("status", "pending")))
    return f"""
    <tr id="ver-{vid}">
        <td><code>{vid[:8]}...</code></td>
        <td>{vtype}</td>
        <td>{val}</td>
        <td><span class="badge">{vstatus}</span></td>
        <td class="actions">
            <button hx-post="/admin/verifications/{vid}/approve"
                    hx-target="#ver-{vid}"
                    hx-swap="outerHTML"
                    class="btn btn-approve">Approve</button>
            <button hx-post="/admin/verifications/{vid}/reject"
                    hx-vals='{{"reason": "Document unclear or mismatch"}}'
                    hx-target="#ver-{vid}"
                    hx-swap="outerHTML"
                    class="btn btn-reject">Reject</button>
        </td>
    </tr>
    """


def _render_report_row(r: dict[str, Any]) -> str:
    rid = escape(str(r["id"]))
    reason = escape(str(r.get("reason", "")))
    details = escape(str(r.get("details") or "—"))
    rstatus = escape(str(r.get("status", "open")))
    return f"""
    <tr id="rep-{rid}">
        <td><code>{rid[:8]}...</code></td>
        <td>{reason}</td>
        <td>{details}</td>
        <td><span class="badge">{rstatus}</span></td>
        <td class="actions">
            <button hx-post="/admin/reports/{rid}/resolve"
                    hx-vals='{{"action_status": "resolved"}}'
                    hx-target="#rep-{rid}"
                    hx-swap="outerHTML"
                    class="btn btn-approve">Resolve</button>
            <button hx-post="/admin/reports/{rid}/resolve"
                    hx-vals='{{"action_status": "dismissed"}}'
                    hx-target="#rep-{rid}"
                    hx-swap="outerHTML"
                    class="btn btn-reject">Dismiss</button>
        </td>
    </tr>
    """


@router.get("", response_class=HTMLResponse)
async def admin_dashboard(
    _admin_id: AdminUserId,
    service: AdminServiceDep,
) -> HTMLResponse:
    data = await service.get_dashboard_data()
    ver_rows = "".join(_render_verification_row(v) for v in data["verifications"])
    rep_rows = "".join(_render_report_row(r) for r in data["reports"])

    if not ver_rows:
        ver_rows = '<tr><td colspan="5" class="empty">No pending verifications.</td></tr>'
    if not rep_rows:
        rep_rows = '<tr><td colspan="5" class="empty">No open reports.</td></tr>'

    html = f"""<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Roomieo Admin — Trust &amp; Safety</title>
    <script src="https://unpkg.com/htmx.org@2.0.3"></script>
    <style>
        body {{ font-family: system-ui, -apple-system, sans-serif; background: #F8F7FF; color: #1F1B3A; margin: 0; padding: 24px; }}
        header {{ display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }}
        h1 {{ color: #5B21B6; margin: 0; }}
        .card {{ background: #FFFFFF; border-radius: 16px; padding: 20px; margin-bottom: 24px; box-shadow: 0 2px 8px rgba(31,27,58,0.06); }}
        table {{ width: 100%; border-collapse: collapse; }}
        th, td {{ text-align: left; padding: 10px 12px; border-bottom: 1px solid #E4E1EE; }}
        th {{ font-size: 12px; text-transform: uppercase; color: #6A6582; }}
        .badge {{ background: #EDE9FE; color: #5B21B6; padding: 3px 10px; border-radius: 999px; font-size: 12px; font-weight: 600; }}
        .btn {{ border: none; border-radius: 999px; padding: 6px 14px; font-weight: 600; cursor: pointer; margin-right: 6px; }}
        .btn-approve {{ background: #5B21B6; color: #FFFFFF; }}
        .btn-reject {{ background: #FF7A59; color: #FFFFFF; }}
        .empty {{ color: #6A6582; text-align: center; padding: 20px; }}
    </style>
</head>
<body>
    <header>
        <div>
            <h1>Roomieo Admin</h1>
            <p>Verification &amp; Report Review Panel (HTMX)</p>
        </div>
    </header>
    <section class="card">
        <h2>Pending Verifications ({len(data["verifications"])})</h2>
        <table>
            <thead><tr><th>ID</th><th>Method</th><th>Details</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>{ver_rows}</tbody>
        </table>
    </section>
    <section class="card">
        <h2>Open Reports ({len(data["reports"])})</h2>
        <table>
            <thead><tr><th>ID</th><th>Reason</th><th>Details</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>{rep_rows}</tbody>
        </table>
    </section>
</body>
</html>"""
    return HTMLResponse(content=html)


@router.post("/verifications/{verification_id}/approve", response_class=HTMLResponse)
async def approve_verification(
    verification_id: UUID,
    admin_id: AdminUserId,
    service: AdminServiceDep,
) -> HTMLResponse:
    row = await service.review_verification(verification_id, admin_id, approve=True)
    return HTMLResponse(content=_render_verification_row(row))


async def _extract_params(request: Request) -> dict[str, str]:
    raw = (await request.body()).decode("utf-8").strip()
    if not raw:
        return {}
    if raw.startswith("{"):
        parsed = json.loads(raw)
        return {str(k): str(v) for k, v in parsed.items() if v is not None}
    return {k: vals[0] for k, vals in parse_qs(raw).items() if vals}


@router.post("/verifications/{verification_id}/reject", response_class=HTMLResponse)
async def reject_verification(
    verification_id: UUID,
    admin_id: AdminUserId,
    service: AdminServiceDep,
    request: Request,
) -> HTMLResponse:
    params = await _extract_params(request)
    reason = params.get("reason", "Document unclear or mismatch")
    row = await service.review_verification(verification_id, admin_id, approve=False, reason=reason)
    return HTMLResponse(content=_render_verification_row(row))


@router.post("/reports/{report_id}/resolve", response_class=HTMLResponse)
async def resolve_report(
    report_id: UUID,
    admin_id: AdminUserId,
    service: AdminServiceDep,
    request: Request,
) -> HTMLResponse:
    params = await _extract_params(request)
    action_status = params.get("action_status", "resolved")
    note = params.get("note")
    row = await service.resolve_report(report_id, admin_id, action_status=action_status, note=note)
    return HTMLResponse(content=_render_report_row(row))
