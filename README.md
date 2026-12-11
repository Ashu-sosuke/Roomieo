# Roomieo
**Find your vibe. Share your space. More than just a room.**

Roomieo is a Tinder-style flatmate finder for India. Someone who already has a flat posts a "Need a flatmate" request (college/job, timings, stay duration, rent share, habits). Someone looking for a room swipes through verified people, and chat opens only after a mutual match.

**Brand personality:** Friendly, Trusted, Modern.

## Why Roomieo (vs. OLX / NoBroker)

| Problem on classifieds apps | Roomieo's answer |
|---|---|
| Listing-first, you never see the person | Person-first profiles, flat second |
| Spam calls, brokers, fake photos | Verified users + chat only after a mutual match |
| No idea about habits or lifestyle fit | Habits, food preference and landlord-rules filters built for India |
| Safety concerns, especially for women | Girls-only mode, report/block, number-hidden chat |

## Core pillars (from the brand board)

- **Swipe & Match**
- **Verified Users**
- **India-Specific Filters** (veg/non-veg, bachelors allowed, mixed gender, non-veg cooking)
- **Chat Only After Match**

## Project status

| Phase | Goal | Status |
|---|---|---|
| Phase 0 | Preparation: scope, wireframes, repo setup | Complete |
| Phase 1 | MVP: verified users, swipe, match, chat in one city (free) | In progress |
| Phase 2 | Trust and retention: compatibility score, reviews, rent split, SOS | Planned |
| Phase 3 | Growth and first revenue: boost, premium, groups, referrals | Planned |
| Phase 4 | Scale: agreements, partners, new cities, iOS | Planned |

Live status is tracked in [MEMORY.md](MEMORY.md).

## Phase 1 scope (20 features)

F1 Login/OTP, F2 Host & Seeker roles, F3 Person-first profile, F4 Host flat details, F5 Stay duration, F6 Swipe cards, F7 Mutual match, F8 In-app chat, F9 Search filters, F11 Notifications, F12 Landlord/society rules, F13 Food preference, F16 Lifestyle habits, F17 Manual verification, F18 Girls-only mode, F20 Number-hidden chat, F25 Report/Block, F42 Admin dashboard (basic), F43 Verification review panel, F45 Privacy and consent (DPDP basics).

Explicitly not in Phase 1: compatibility score (F10), language/hometown match (F14, F15), reviews (F22), rent split (F27, F28), payments, groups, communities.

## Tech stack

| Layer | Technology |
|---|---|
| Android app | Kotlin, Jetpack Compose (Material 3), MVVM, Navigation Compose, `HttpURLConnection` API client (`core/network`), `AppContainer` DI (Demo + Live modes) |
| Backend | Python 3.12+, FastAPI, Pydantic v2, Uvicorn |
| Database / Auth / Storage / Realtime | Supabase (PostgreSQL, Row Level Security, Phone OTP auth, private Storage buckets, Realtime for chat) |
| Push notifications | Firebase Cloud Messaging |
| Admin panel (Phase 1) | FastAPI + server-rendered HTML + HTMX at `/admin`, admin-role only (`app_metadata.role = 'admin'`) |
| CI | GitHub Actions (lint + tests) |

### Architecture in one line

Android app → (simple reads, chat, uploads) Supabase directly under RLS, and (matching, swipes, verification decisions, admin, anything sensitive) → FastAPI → Supabase.

## Repository layout

```text
roomieo/
├── README.md
├── MEMORY.md            # living project memory (decisions, status, log)
├── AGENT_RULES.md       # rules for AI coding agents
├── PHASE1_PROMPT.md     # the Phase 1 build prompt
├── android/             # Kotlin + Compose app (package: com.roomieo.app)
├── backend/             # FastAPI service
│   ├── app/
│   ├── tests/
│   └── pyproject.toml
├── supabase/            # migrations, seed data, RLS tests, config.toml
├── docs/                # API contract, ERD, wireframes, legal drafts
└── .github/workflows/
```

## Getting started

### Prerequisites

- Android Studio (latest stable), JDK 17+
- Python 3.12+
- Docker (for local Supabase)
- Supabase CLI
- A Firebase project (for FCM) and `google-services.json`

### 1. Supabase (local)

```bash
cd supabase
supabase start      # starts local Postgres, Auth, Storage, Realtime
supabase db reset   # applies migrations + seed data
```

### 2. Backend

```bash
cd backend
python -m venv .venv && source .venv/bin/activate  # on Windows: .venv\Scripts\activate
pip install -e ".[dev]"
cp .env.example .env
uvicorn app.main:app --reload
pytest
```

### 3. Android

```powershell
cd android
cp local.properties.example local.properties
.\gradlew test
.\gradlew assembleDebug
.\gradlew installDebug
```

> **Demo Mode:** Tap **Explore in Demo Mode** on the Login screen to explore the full UI with 22 synthetic Dehradun profiles offline, or test live FastAPI connectivity via **Profile → Settings → Backend Connection** (`http://10.0.2.2:8000/health`).

## Environment variables

| Variable | Where | Notes |
|---|---|---|
| `SUPABASE_URL` | backend, android | Project URL |
| `SUPABASE_ANON_KEY` | android | Public anon key, safe in the app |
| `SUPABASE_SERVICE_ROLE_KEY` | backend only | Never ship in the app, never commit |
| `SUPABASE_JWT_SECRET` | backend | Used to verify access tokens |
| `FCM_CREDENTIALS_JSON` | backend | Firebase service account (path or JSON) |
| `API_BASE_URL` | android | Backend URL |
| `ENVIRONMENT` | backend | local, staging, production |

## Brand tokens

| Token | Hex | Use |
|---|---|---|
| Primary | `#5B21B6` | Buttons, app bars, brand surfaces |
| Accent | `#FF7A59` | CTAs, highlights, the "vibe"/"space" accents |
| Background | `#F8F7FF` | Screen background |
| Text | `#1F1B3A` | Body and headings; also the dark surface base |

Logo: house outline with two people (one white, one coral) on a purple rounded-square tile.
Tone of voice: warm, simple, never preachy. Short sentences.
Typeface: rounded geometric sans (Poppins for headings, Inter for body).
Shapes: cards 24dp, buttons fully rounded.

## Safety and privacy principles

- Phone numbers are never shown to other users.
- ID documents live in a private bucket and are visible only to admins.
- Every table has Row Level Security. No exceptions.
- Users must be 18+.
- Consent is collected at sign-up and users can delete their account and data.
- See [AGENT_RULES.md](AGENT_RULES.md) for full engineering rules.

## Contributing

- Read `MEMORY.md` and `AGENT_RULES.md` first.
- Work in small milestones; one branch per milestone.
- Every change updates `MEMORY.md` (status + log).
- Tests must pass and lint must be clean before merging.
