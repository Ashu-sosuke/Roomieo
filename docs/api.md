# Roomieo API Documentation

## Overview
All API endpoints are versioned under `/v1` (except system `/health` and admin `/admin/*`).
Supabase HS256 JWT (`Authorization: Bearer <token>`) is required for all `/v1/*` and `/admin/*` endpoints unless explicitly marked public.

Error shape:
```json
{
  "error": {
    "code": "ERROR_CODE",
    "message": "Human-readable description"
  }
}
```

---

## System

### `GET /health`
- **Auth:** None
- **Response (`200 OK`):**
  ```json
  {
    "status": "ok",
    "environment": "local"
  }
  ```

---

## Profile, Preferences, Consents & Account (`/v1`)

### `POST /v1/profile`
- **Auth:** Bearer JWT
- **Rules:** Enforces `18+` (`AGE_UNDER_18` -> `422`), `budget_max >= budget_min`.
- **Response (`201 Created`):** `ProfileMe`

### `GET /v1/profile/me`
- **Auth:** Bearer JWT
- **Response (`200 OK`):** `ProfileMe` (or `404 PROFILE_NOT_FOUND`)

### `PUT /v1/profile/me`
- **Auth:** Bearer JWT
- **Body:** `ProfileUpdate` (partial update; supports switching `active_role` between `host` and `seeker`)
- **Response (`200 OK`):** `ProfileMe`

### `PUT /v1/preferences`
- **Auth:** Bearer JWT
- **Body:** `PreferencesUpdate` (`city`, `areas`, `pref_gender`, `budget_min`, `budget_max`, `duration_type`, dealbreakers, `girls_only`)
- **Response (`200 OK`):** `PreferencesResponse`

### `POST /v1/consents`
- **Auth:** Bearer JWT
- **Body:** `{"type": "terms|privacy|age_18", "version": "1.0"}`
- **Response (`201 Created`):** `ConsentResponse`

### `GET /v1/account/export`
- **Auth:** Bearer JWT
- **Response (`200 OK`):** `AccountExportResponse` (profile, preferences, listings, consents, verifications)

### `DELETE /v1/account`
- **Auth:** Bearer JWT
- **Response (`204 No Content`):** Cascades profile and auth user deletion.

---

## Host Listings (`/v1/listings`)

### `POST /v1/listings`
- **Auth:** Bearer JWT
- **Rules:** One active listing per host in Phase 1 (`409 LISTING_ALREADY_ACTIVE`); `rent_share <= rent_total`.
- **Response (`201 Created`):** `ListingResponse`

### `GET /v1/listings/mine`
- **Auth:** Bearer JWT
- **Response (`200 OK`):** `list[ListingResponse]`

### `PUT /v1/listings/{listing_id}`
- **Auth:** Bearer JWT (owner only -> `403 FORBIDDEN`)
- **Response (`200 OK`):** `ListingResponse`

### `DELETE /v1/listings/{listing_id}`
- **Auth:** Bearer JWT (owner only -> `403 FORBIDDEN`)
- **Response (`204 No Content`)**

---

## Discover, Swipes & Matches (`/v1`)

### `GET /v1/discover`
- **Auth:** Bearer JWT
- **Rules:**
  - Requires `verification_status == 'approved'` (`403 VERIFICATION_REQUIRED`, D-008).
  - `girls_only=true` restricted to verified female users (`403 GIRLS_ONLY_RESTRICTED`, D-013).
  - Excludes blocked users, already-swiped users, and self. Never returns phone, email, or `birth_date`.
- **Query Params:** `city`, `area`, `budget_max`, `food_pref`, `smoking`, `girls_only`, `cursor`, `limit` (1–50, default 20).
- **Response (`200 OK`):** `{"items": [{"profile": ProfilePublic, "listing": ListingResponse | null}], "next_cursor": string | null}`

### `POST /v1/swipes`
- **Auth:** Bearer JWT (must be verified; cannot swipe self -> `422 SELF_SWIPE` or blocked user -> `403 USER_BLOCKED`)
- **Body:** `{"to_user": "uuid", "listing_id": "uuid | null", "direction": "like|skip"}`
- **Response (`200 OK`):** `{"matched": boolean, "match_id": "uuid | null"}`

### `GET /v1/matches`
- **Auth:** Bearer JWT
- **Query Params:** `cursor`, `limit` (1–50, default 20)
- **Response (`200 OK`):** `{"items": [MatchResponse], "next_cursor": string | null}`

### `POST /v1/matches/{match_id}/unmatch`
- **Auth:** Bearer JWT (participant only -> `403 FORBIDDEN`)
- **Response (`204 No Content`)**

---

## Verification, Safety & Devices (`/v1`)

### `POST /v1/verification`
- **Auth:** Bearer JWT
- **Body:** `{"type": "college_id|office_email|linkedin", "document_path": "...", "value": "..."}`
- **Rules:** Rejects Aadhaar references (`422`). Sets status to `pending`.
- **Response (`201 Created`):** `VerificationResponse`

### `GET /v1/verification/status`
- **Auth:** Bearer JWT
- **Response (`200 OK`):** `list[VerificationResponse]`

### `POST /v1/report`
- **Auth:** Bearer JWT (`422 SELF_REPORT` if targeting self)
- **Body:** `{"target_id": "uuid", "match_id": "uuid | null", "reason": "fake_profile|broker|harassment|spam|inappropriate|other", "details": "..."}`
- **Response (`201 Created`):** `ReportResponse`

### `POST /v1/block`
- **Auth:** Bearer JWT (`422 SELF_BLOCK` if targeting self)
- **Body:** `{"blocked_id": "uuid"}`
- **Response (`204 No Content`)**

### `DELETE /v1/block/{blocked_id}`
- **Auth:** Bearer JWT
- **Response (`204 No Content`)**

### `POST /v1/devices`
- **Auth:** Bearer JWT
- **Body:** `{"token": "fcm-token", "platform": "android|ios|web"}`
- **Response (`204 No Content`)**

---

## Admin Panel (`/admin`) — HTMX Server-Rendered HTML
All `/admin/*` endpoints require a Bearer JWT with `app_metadata.role == "admin"` (`403 FORBIDDEN` otherwise, D-020).

- `GET /admin` — HTML dashboard listing pending verifications and open reports.
- `POST /admin/verifications/{verification_id}/approve` — Approves verification, updates `profiles.verification_status`, sets 30-day `delete_after` (D-011), logs `admin_actions`.
- `POST /admin/verifications/{verification_id}/reject` — Rejects verification with `reason`, logs `admin_actions`.
- `POST /admin/reports/{report_id}/resolve` — Marks report `resolved` or `dismissed`, logs `admin_actions`.
