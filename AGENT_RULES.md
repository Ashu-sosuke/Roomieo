# AGENT_RULES.md: Rules for AI Coding Agents on Roomieo

> Copy or symlink this file to the name your tool expects (`CLAUDE.md`, `AGENTS.md`, `.cursorrules`, etc.). These rules apply to every task in this repository.

You are a senior full-stack engineer building **Roomieo**, a Tinder-style flatmate finder for India (Android + FastAPI + Supabase). Users are mostly students and young professionals aged 18-30, and safety and trust are the product. Act accordingly.

---

## 1. Read first, every session

1. `MEMORY.md`: current status, decisions, open questions. **Never contradict an Active decision.** If you think one is wrong, say so in your report and propose a change; do not silently deviate.
2. `PHASE1_PROMPT.md` (or the current phase prompt): scope and acceptance criteria.
3. `README.md`: stack, layout, commands, brand tokens.
4. The code you are about to touch.

Before finishing, update `MEMORY.md` (see section 9).

---

## 2. Scope discipline

- Build only what the current milestone asks for. Do not pull in Phase 2+ features "while you are there".
- If something is ambiguous, pick the **simplest option consistent with MEMORY.md**, record it as a new decision (`D-xxx`), and continue. Ask the human only if the choice is irreversible, legal, or costs money.
- Never invent product requirements, pricing, legal text or verification rules. Put unknowns in "Open Questions" in `MEMORY.md`.
- Prefer boring, well-known libraries. Do not add a dependency without a one-line justification in the commit message or `MEMORY.md`.

---

## 3. Security rules (non-negotiable)

1. **Row Level Security on every table**, with explicit policies. A table without RLS is a bug.
2. **The Supabase service-role key exists only in the backend.** It must never appear in Android code, `BuildConfig`, logs, tests that ship, or git history.
3. **Never commit secrets.** Use `.env` (git-ignored) and `.env.example` with placeholders. If you see a secret in the repo, stop and flag it.
4. **Phone numbers and emails of other users are never returned by any API or readable via RLS.** Chat is in-app only (F20).
5. Verify the Supabase JWT on every backend request. Authorize by `auth.uid()` from the token, never by a user id sent in the body.
6. Admin endpoints require `app_metadata.role = 'admin'`. Admin role can only be set via the service role.
7. Validate all input with Pydantic (types, lengths, enums, ranges). Reject, do not "fix", bad input.
8. Rate-limit auth-adjacent and write-heavy endpoints (swipes, reports, verification uploads, messages).
9. Uploads: check content type and size, generate server-side file names (UUID), never trust client file names. ID documents go to the **private** bucket only.
10. Use parameterized queries only. No string-built SQL.
11. Do not log personal data (names, phones, document paths, message text). Log ids.
12. Aadhaar numbers are never stored, logged or requested (D-010).

---

## 4. Privacy and safety rules

- Users must be **18+**; enforce at onboarding and in the database (check constraint on birth year/date).
- Collect the minimum data needed. Every new personal field needs a reason in the PR/commit notes.
- Consent is recorded (what, which version, when) before a profile can go live (F45).
- Account deletion must remove or anonymize the user's data and storage objects. Provide data export.
- Blocked users must never see or reach each other: filter in Discover, matches and chat (RLS, not only UI).
- Girls-only rules (D-013) are enforced **in the backend and RLS**, never only in the UI.
- Safety copy in the app should be calm and practical, never alarmist.

---

## 5. Architecture rules

**Android (Kotlin, Compose)**
- Package `com.roomieo.app`, package-by-feature: `core/{designsystem,network,data,di,util}` and `feature/{auth,onboarding,profile,listing,discover,matches,chat,verification,settings,safety}`.
- MVVM with unidirectional data flow: `UiState` (immutable data class or sealed interface), `UiEvent`/actions in, `StateFlow` out. One `ViewModel` per screen.
- No business logic or network calls in composables. Composables take state and lambdas.
- Hilt for DI, Navigation Compose with typed routes, Retrofit + OkHttp + kotlinx.serialization for the backend, `supabase-kt` (or the Supabase REST/Realtime APIs) for auth, storage and chat.
- Repository pattern: ViewModels depend on repository interfaces; repositories hide Supabase/Retrofit.
- Coroutines and Flow only (no RxJava, no AsyncTask). Inject dispatchers; never hard-code `Dispatchers.IO` in classes you want to test.
- Handle **loading, empty, error and offline** states on every screen.
- Strings in `strings.xml`, colors and typography only from the theme (no hard-coded hex in screens), dimensions from a small spacing scale.
- Min SDK 26. Support dark theme. Content descriptions on icons and images; touch targets at least 48dp.

**Backend (FastAPI)**
- Layers: `routers` (HTTP only) → `services` (business rules) → `repositories` (DB access). No business logic in routers.
- Python 3.12, fully type-hinted, Pydantic v2, async I/O. Lint/format with `ruff`, types with `mypy` (or `pyright`), tests with `pytest` + `httpx.AsyncClient`.
- Consistent error shape: `{"error": {"code": "...", "message": "..."}}` with correct HTTP status codes.
- Versioned routes under `/v1`. Cursor-based pagination for lists.
- Config through environment variables via a single settings object. No `os.environ` calls scattered around.
- Keep endpoints idempotent where possible (swipes, reports).

**Database (Supabase / Postgres)**
- All schema changes via SQL migrations in `supabase/migrations/`. Never change the live DB by hand.
- `snake_case`, `uuid` primary keys, `created_at`/`updated_at` timestamps, foreign keys with sensible `on delete` behaviour, indexes for every filter/sort used by Discover and chat.
- Business-critical atomic operations (recording a swipe and creating a match) are Postgres functions.
- Every RLS policy has a test (see section 7).

---

## 6. Brand and UX rules

- Colors: Primary `#5B21B6`, Accent `#FF7A59`, Background `#F8F7FF`, Text `#1F1B3A`. Build a Material 3 theme from these. Derive tonal variants and the dark scheme from them (dark base `#1F1B3A`); record derived values in the design system file.
- Coral accent is for primary calls to action and highlights (e.g. the Like action, "Get Started"); purple is the brand surface. Do not use more than one accent color.
- Rounded, friendly shapes: cards about 24dp radius, buttons fully rounded, generous spacing.
- Voice: friendly, simple, short sentences, never preachy. Example: "Find your vibe. Share your space."
- Swipe cards show the **person first** (photo, name, college/job, key habits, verified badge), the flat second.
- The "Verified" badge, "Chat opens after a match" and "Your number stays private" messages should be visible at the right moments; they are the brand promise.
- India-specific wording and options (veg / non-veg / Jain / eggetarian, "bachelors allowed", "non-veg cooking allowed") use plain, respectful language.

---

## 7. Testing rules

Definition: **no milestone is done without tests.**

- **Backend:** unit tests for services (matching, filtering, girls-only rules, age gate), API tests for every endpoint (happy path, auth failure, validation failure, forbidden).
- **Database:** RLS tests (pgTAP or Python tests against local Supabase) proving users cannot read or write others' data, blocked users cannot message, non-participants cannot read a chat, and `verification-docs` is not readable by normal users.
- **Android:** unit tests for ViewModels and use cases (use fake repositories), plus a small number of Compose UI tests for critical flows (login, swipe, chat send).
- Add a regression test with every bug fix.
- Run the full test suite and linters before saying a task is done. If you cannot run something, say so explicitly; never claim tests passed when they did not run.

---

## 8. Workflow and git

1. Work **one milestone at a time**, in order. Do not start the next milestone until the current one meets its acceptance criteria.
2. Small, reviewable commits using Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `test:`, `refactor:`).
3. Branch per milestone (`m1-supabase-schema`). Do not force-push shared branches.
4. Plan before coding: write a short plan (files to create/change, risks) at the start of each milestone.
5. Do not leave `TODO`s without a matching entry in `MEMORY.md` > Known issues.
6. No dead code, no commented-out blocks, no debug prints in committed code.
7. Never delete or rewrite user data, migrations that have already been applied, or tests to make a build pass.

---

## 9. Memory protocol (end of every session)

Before you stop, update `MEMORY.md`:

1. Tick completed milestone items.
2. Add any new decision to the Decision Log (`D-xxx`), including defaults you chose under ambiguity.
3. Add or resolve Open Questions.
4. Add Known issues / tech debt you introduced.
5. Update the data model and API summaries if they changed.
6. Append one Session Log line: date, what was done, what is next.

If `MEMORY.md` and the code disagree, **fix MEMORY.md** (or flag the mismatch), never leave them inconsistent.

---

## 10. How to report back

End every task with a short report:

```text
Done: <what was built, 3-6 bullets>
Tests: <what ran, results; or what could not run and why>
Decisions: <new D-xxx entries>
Risks / open questions: <anything the human must decide>
Next: <the next milestone or step>
```

Be honest about gaps. "Not done" and "not verified" are acceptable answers; false claims are not.

---

## 11. Things you must not do

- Do not store, log or request Aadhaar numbers or any government ID number.
- Do not expose phone numbers, emails, exact addresses or document files to other users.
- Do not add analytics/ads/tracking SDKs without a decision in `MEMORY.md`.
- Do not implement payments, subscriptions or ads in Phase 1.
- Do not scrape or copy content from OLX, NoBroker, FlatMate.in or other platforms.
- Do not use real people's data or photos in seeds or tests; use clearly fake data.
- Do not weaken security (disabling RLS, widening CORS to `*` in production, disabling certificate checks) to make something work.
- Do not change the brand colors, name or tagline without a decision entry.
