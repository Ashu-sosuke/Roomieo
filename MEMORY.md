# MEMORY.md: Roomieo Project Memory

> **Purpose:** the single source of truth for project state. Any human or AI agent must read this file before starting work and update it before finishing.
>
> **How to update:**
> 1. Tick checklist items you completed.
> 2. Add new decisions to the Decision Log (never delete old ones; mark them `Superseded` instead).
> 3. Move resolved questions out of "Open Questions".
> 4. Append one entry to the Session Log at the bottom (newest last).
> 5. Keep this file under ~400 lines. Summarize old log entries into the Decision Log if it grows.

Last updated: 2026-11-12

---

## 1. Project snapshot

| Item | Value |
|---|---|
| Product | Roomieo, a Tinder-style flatmate finder for India |
| Tagline | Find your vibe. Share your space. |
| Secondary line | More than just a room. |
| Brand values | Friendly, Trusted, Modern |
| Core pillars | Swipe & Match, Verified Users, India-Specific Filters, Chat Only After Match |
| Android package | `com.roomieo.app` |
| Stack | Android (Kotlin, Compose), FastAPI (Python 3.12), Supabase (Postgres, Auth, Storage, Realtime), FCM |
| Launch city | Dehradun first (then Pune, Jaipur or other student cities) |
| Monetization | Free until ~1,000-2,000 active users in one city; paid features start in Phase 3 |
| Current phase | **Phase 1 (MVP)** |

### Users

- **Host:** has a flat/room, needs a flatmate to share rent.
- **Seeker:** needs a room or flatmate.
- **Admin:** reviews verifications and reports.
- One account can switch between Host and Seeker.

### Brand tokens

| Token | Hex |
|---|---|
| Primary | `#5B21B6` |
| Accent | `#FF7A59` |
| Background | `#F8F7FF` |
| Text / dark base | `#1F1B3A` |

Logo: house + two people (white and coral) on a purple rounded tile. Rounded geometric typeface (Poppins for headings, Inter/Nunito Sans for body until final choice).

---

## 2. Phase plan (summary)

| Phase | Goal | Status |
|---|---|---|
| 0 | Preparation | Not started |
| 1 | MVP, free launch, one city | **In progress / next** |
| 2 | Trust & retention (F10, F14, F15, F19, F21, F22, F24, F26, F27, F28, F29, F31, F44) | Planned |
| 3 | Growth & revenue (F23, F30, F32, F34, F35, F36, F38, F39, F40) | Planned |
| 4 | Scale (F33, F37, F41, iOS, new cities) | Planned |

### Phase 1 features

F1, F2, F3, F4, F5, F6, F7, F8, F9, F11, F12, F13, F16, F17, F18, F20, F25, F42, F43, F45.

**Out of scope for Phase 1:** compatibility score, language/hometown match, reviews, rent split, payments, groups, communities, video verification, SOS, LGBTQ+ mode, iOS.

---

## 3. Phase 1 milestone checklist

Mark `[x]` when the acceptance criteria in `PHASE1_PROMPT.md` are met **and** tests pass.

- [x] **M0** Repo scaffold, tooling, CI
- [x] **M1** Supabase schema, RLS, storage buckets, seed data, RLS tests
- [ ] **M2** Backend foundation (auth, profile, listings, discover, swipe/match APIs)
- [ ] **M3** Android foundation (theme, navigation, DI, networking, auth session)
- [ ] **M4** Auth + onboarding + profile (F1, F2, F3, F16, F45 consent)
- [ ] **M5** Host listing + preferences (F4, F5, F12, F13, F18)
- [ ] **M6** Discover + swipe + filters (F6, F9)
- [ ] **M7** Matches + chat + notifications (F7, F8, F11, F20)
- [ ] **M8** Verification flow + admin panel (F17, F42, F43)
- [ ] **M9** Safety + privacy (F25, F45 deletion/export) + hardening
- [ ] **M10** End-to-end QA, polish, release build

---

## 4. Decision Log

Format: `D-<number> | date | decision | reason | status`. Status: `Active`, `Superseded by D-x`, `Needs legal review`.

| ID | Decision | Reason | Status |
|---|---|---|---|
| D-001 | App name is **Roomieo** | Chosen brand; board approved | Active (trademark/Play Store name check pending) |
| D-002 | Android: Kotlin + Jetpack Compose + MVVM + Hilt | User-specified stack | Active |
| D-003 | Backend: Python + FastAPI | User-specified (Python); FastAPI chosen for typing and speed | Active |
| D-004 | Database/Auth/Storage/Realtime: Supabase | User-specified | Active |
| D-005 | Chat via Supabase Realtime directly from the app, protected by RLS | Simpler, no websocket server to run | Active |
| D-006 | Sensitive logic (swipes, matching, verification decisions, admin, deletion) goes through FastAPI using the service role | Keeps rules server-side | Active |
| D-007 | Users must be **18+** (age gate at onboarding) | Safety and consent | Active |
| D-008 | Unverified users can complete a profile but are **hidden from Discover and cannot swipe** until verification is approved | Trust is the core promise | Active (revisit if onboarding drop-off is high) |
| D-009 | Phase 1 verification is **manual**: College ID photo, office email, or LinkedIn URL, reviewed by an admin | Avoid per-check API cost | Active |
| D-010 | Aadhaar numbers are **never stored**. Aadhaar verification is not implemented in Phase 1 | Privacy/legal risk | Active |
| D-011 | Verification documents are deleted **30 days after the decision** | Data minimization | Needs legal review |
| D-012 | Phone numbers are never returned by any API to other users | Number-hidden chat (F20) | Active |
| D-013 | Girls-only: a profile or listing flagged `girls_only` is visible only to verified female users, and a girls-only seeker sees only girls-only-eligible hosts | Safety | Active (see open question Q-2) |
| D-014 | Mutual match is created atomically in a Postgres function `record_swipe` | Avoid race conditions | Active |
| D-015 | Phase 1 ranking = hard filters + recency (no compatibility score) | F10 is Phase 2 | Active |
| D-016 | Push notifications in Phase 1: new match, new message, verification result. "Nearby listing" alerts deferred to Phase 2 | Scope control | Active |
| D-017 | Admin panel is a small server-rendered FastAPI + Jinja2 + HTMX app at `/admin`, role-gated | Fastest path, no separate frontend | Active |
| D-018 | Single Android app module with feature packages (no multi-module yet) | Speed for a small team | Active |
| D-019 | Money, payments and subscriptions are **not built** in Phase 1 | Free-first strategy | Active |
| D-020 | Admin role is stored in `app_metadata.role = 'admin'`, set only via service role | Users cannot self-promote | Active |

---

## 5. Data model summary (target for M1)

Tables (all with RLS enabled): `profiles`, `preferences`, `listings`, `swipes`, `matches`, `messages`, `verifications`, `reports`, `blocks`, `device_tokens`, `consents`, `admin_actions`.

Key enums: `gender` (female, male, non_binary, prefer_not_to_say), `food_pref` (veg, non_veg, jain, eggetarian), `smoking_drinking` (no, occasionally, yes), `sleep_type` (early_bird, night_owl, flexible), `guest_policy` (never, sometimes, often), `pets_pref` (no, ok, have), `cooking_pref` (rarely, sometimes, often), `active_role` (host, seeker), `duration_type` (long_term, time_limited), `verification_type` (college_id, office_email, linkedin), `verification_status` (unverified, pending, approved, rejected), `swipe_direction` (like, skip), `match_status` (active, unmatched, blocked), `report_reason` (fake_profile, broker, harassment, spam, inappropriate, other), `report_status` (open, reviewing, resolved, dismissed).

Storage buckets: `avatars` (public read, owner write), `listing-photos` (public read, owner write), `verification-docs` (private, owner write once, admin read via signed URL).

Full column lists live in `supabase/migrations/` and `docs/erd.md` once created. Update this section if the schema changes.

---

## 6. API surface summary (target for M2)

All under `/v1`, JWT (Supabase access token) required unless noted.

`POST /profile`, `GET /profile/me`, `PUT /profile/me`, `DELETE /account`, `GET /account/export`, `POST /consents`, `PUT /preferences`, `POST /listings`, `GET /listings/mine`, `PUT /listings/{id}`, `DELETE /listings/{id}`, `GET /discover`, `POST /swipes`, `GET /matches`, `POST /matches/{id}/unmatch`, `POST /verification`, `GET /verification/status`, `POST /report`, `POST /block`, `DELETE /block/{user_id}`, `POST /devices`, `GET /health` (no auth). Admin web: `/admin/*`.

Update with real request/response shapes in `docs/api.md` as they are built.

---

## 7. Conventions (quick reference)

- Git: Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `test:`), one branch per milestone (`m3-android-foundation`).
- Android: package-by-feature under `com.roomieo.app`, `UiState` sealed classes, one `ViewModel` per screen, unidirectional data flow, no business logic in composables.
- Backend: routers → services → repositories, Pydantic v2 schemas, async everywhere, no raw SQL in routers.
- SQL: migrations only (never edit the live DB by hand), `snake_case`, every table has `created_at`, RLS policy tests required.
- Copy/text: simple English first; keep all user-facing strings in `strings.xml` so Hindi can be added later.
- Full rules: `AGENT_RULES.md`.

---

## 8. Open questions

| ID | Question | Owner | Needed by |
|---|---|---|---|
| Q-1 | Is "Roomieo" available as an app name/trademark and a domain? | Founder | Before Play Store submission |
| Q-2 | How is gender verified for girls-only mode if a College ID does not show gender? (Options: admin judgement from selfie + ID, or self-declaration plus report-based enforcement.) | Founder | M5 |
| Q-3 | Which SMS provider for OTP in production, and has DLT registration been started? | Founder | Before launch |
| Q-4 | Final typeface choice | Founder/design | M3 (default Poppins + Inter until decided) |
| Q-5 | Exact verification document retention period (legal advice) | Founder | M8 |
| Q-6 | Launch city confirmation (Dehradun?) and which 2-3 colleges to seed | Founder | M10 |
| Q-7 | Privacy policy and Terms text (lawyer review) | Founder | Before launch |

---

## 9. Known issues / tech debt

_None yet._

---

## 10. Session log (append only, newest last)

Format: `YYYY-MM-DD | who (human/agent) | what was done | what is next`

- 2026-11-11 | planning | Product scope, 45-feature list, phases, payment plan and tech stack defined. Brand board (Roomieo) received. README, MEMORY, AGENT_RULES and PHASE1_PROMPT created. | Start M0 and M1.
- 2026-11-12 | agent | Completed M0 (Monorepo layout, FastAPI backend /health, Android Compose com.roomieo.app, CI workflow) and M1 (Supabase 15 enums, 12 RLS tables, storage buckets, record_swipe atomic function, seed data with 30 synthetic users, RLS SQL & Python test suites, ERD doc). All tests passing. | Awaiting review to continue with M2.
