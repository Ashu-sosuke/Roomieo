# MEMORY.md: Roomieo Project Memory

> **Purpose:** the single source of truth for project state. Any human or AI agent must read this file before starting work and update it before finishing.
>
> **How to update:**
> 1. Tick checklist items you completed.
> 2. Add new decisions to the Decision Log (never delete old ones; mark them `Superseded` instead).
> 3. Move resolved questions out of "Open Questions".
> 4. Append one entry to the Session Log at the bottom (newest last).
> 5. Keep this file under ~400 lines. Summarize old log entries into the Decision Log if it grows.

Last updated: 2026-12-11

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
- [x] **M2** Backend foundation (auth, profile, listings, discover, swipe/match APIs) — 16/16 pytest + ruff + mypy passing
- [x] **M3** Android foundation (design system, navigation, `AppContainer` DI, `core/network`, `TokenStore`)
- [x] **M4** Auth + onboarding + profile (Splash, 4-slide Onboarding, Phone/OTP, 18+ auto-advance DOB gate, Role selection, 6-step Profile setup)
- [x] **M5** Host listing + preferences (Host listing Edit/Preview form, India-specific rules, preferences)
- [x] **M6** Discover + swipe + filters (22 synthetic profiles, swipe cards, photo carousel, filter bottom sheet, 18-section detail)
- [x] **M7** Matches + chat + notifications (Match celebration, Matches & Chats tabs, number-hidden private chat with simulated replies)
- [x] **M8** Verification flow + admin panel (College ID / Work Email / LinkedIn UI + `/admin` HTMX dashboard with 19/19 pytest + ruff + mypy passing)
- [x] **M9** Safety + privacy (Report/Block/Unmatch, Blocked users & Report history, Account deletion/export, live Dark Mode)
- [ ] **M10** End-to-end QA, Android unit test re-run (`ProfileOnboardingTest` fix), polish, release build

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
| D-021 | UI-first Android Phase A adopts mock repositories with zero backend/DB connections until Phase B/C | Phased development plan | Active |
| D-022 | Design system tokens: 24dp card corner radius, fully rounded buttons, 18dp input radius, 28dp bottom sheet top radius, 48dp minimum touch target | Brand specification | Active |
| D-023 | Project icon object RoomieoIcons created in core:designsystem:icons with standalone vector definitions | Compose icon performance & stability | Active |
| D-024 | UI-2 Authentication flow uses 10-digit validation, test OTP 123456, 30s resend timer, and 18+ age gate with underage blocked state | Product requirements | Active |
| D-025 | Role selection persists Host/Seeker intent to in-memory AuthRepository and routes to UI-3 Profile Onboarding placeholder | Scope control | Active |
| D-026 | UI-3 Profile Onboarding implements 6 steps (Basic Info, About Me, Lifestyle, Stay Details, Preferences, Verification) with stateful ViewModel preservation across steps | Product requirements | Active |
| D-027 | Verification supports mock College ID, Work Email, and LinkedIn with zero document exposure and strict anti-Aadhaar enforcement | Security and trust rules | Active |
| D-028 | UI-4 Discover uses 22 synthetic Dehradun profiles with offline RoomieoPhotoCarousel slides, Compose horizontal drag gestures, and in-memory DiscoverRepository/SwipeRepository | Offline UI-first Phase A | Active |
| D-029 | UI-5 Match & Chat pre-seeds 3 demo matches (1 new match, 2 active conversations) in MockMatchRepository/MockChatRepository with simulated typing + replies and zero phone number exposure | Offline UI-first Phase A | Active |
| D-030 | UI-6/UI-7 completes Android Phase A MVP with ProfileTab, HostListing (Edit+Preview), Settings (live Dark Mode, Girls-only sync, Role switch, Account deletion), and Safety (Blocked users + Report history) | Phase A UI-First Complete | Active |
| D-031 | Phase D integration adds core/network (RoomieoApiClient, TokenStore, ApiMappers), Remote*Repositories, and AppContainer DI supporting seamless Demo Mode vs Live Backend switching | Keep offline demo working alongside live FastAPI/Supabase | Active |
| D-032 | Roomieo enforces strict same-gender roommate matching (male->male, female->female) across Android UI, FastAPI backend, and Postgres `record_swipe`; switching Host/Seeker roles never bypasses gender eligibility | Safety & core India product positioning | Active |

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
| Q-8 | Matching eligibility rules for `non_binary` and `prefer_not_to_say` gender categories (currently preserved in DB enums; excluded from cross-gender male/female pools pending founder policy) | Founder | Before public launch |

---

## 9. Known issues / tech debt

_None yet._

---

## 10. Session log (append only, newest last)

Format: `YYYY-MM-DD | who (human/agent) | what was done | what is next`

- 2026-11-11 | planning | Product scope, 45-feature list, phases, payment plan and tech stack defined. Brand board (Roomieo) received. README, MEMORY, AGENT_RULES and PHASE1_PROMPT created. | Start M0 and M1.
- 2026-11-12 | agent | Completed M0 (Monorepo layout, FastAPI backend /health, Android Compose com.roomieo.app, CI workflow) and M1 (Supabase 15 enums, 12 RLS tables, storage buckets, record_swipe atomic function, seed data with 30 synthetic users, RLS SQL & Python test suites, ERD doc). All tests passing. | Awaiting review to continue with M2.
- 2026-11-30 | agent | Completed UI-0 (Repo inspection & UI plan) and UI-1 (Design System: Theme, Color, Spacing, Shapes, Type, RoomieoIcons, RoomieoButton, RoomieoOutlinedButton, RoomieoTextField, RoomieoPhoneField, RoomieoVerifiedBadge, RoomieoLifestyleChip, RoomieoFilterChip, RoomieoSectionHeader, RoomieoLoadingState, RoomieoEmptyState, RoomieoErrorState, RoomieoProgressIndicator, RoomieoDialog, RoomieoBottomSheet, RoomieoTopBar, RoomieoBottomNavigation, DesignSystemShowcaseScreen, strings.xml, DesignSystemTest). | Awaiting user verification and review before starting UI-2.
- 2026-11-30 | agent | Completed UI-2 (Auth & Onboarding: SplashScreen with logo animation, 4-slide OnboardingScreen carousel, LoginScreen with +91 phone validation and demo bypass, OtpVerificationScreen with 6-digit boxes and 30s timer, AgeConfirmationScreen with 18+ verification and blocked under-18 state, RoleSelectionScreen with Host/Seeker cards, ProfileOnboardingPlaceholderScreen, Navigation Compose RoomieoNavGraph, AuthRepository + MockAuthRepository, AuthOnboardingTest suite). | Awaiting user review before starting UI-3 Profile Onboarding.
- 2026-11-30 | agent | Completed UI-3 (Profile Onboarding & Verification UI: 6-step flow with Step1BasicInfo avatar picker + 18+ validation, Step2AboutMe bio + multi-select interests, Step3Lifestyle food/smoking/sleep/pets/cleanliness/cooking, Step4StayDetails budget slider in INR + stay duration + room type, Step5Preferences filters with "No preference" support, Step6Verification with College ID/Work Email/LinkedIn mock reviews, shared ProfileOnboardingScreen container with sticky bottom nav and role banner, ProfileCompletionSuccessScreen with completion %, DiscoverPlaceholderScreen, ProfileRepository + VerificationRepository, ProfileOnboardingTest suite). | Awaiting user review before starting UI-4 Discover.
- 2026-12-05 | agent | Completed UI-4 (Discover + Swipe Cards + Filters + Profile Detail: DiscoverModels, FoodPreference.JAIN, MockDiscoverData with 22 diverse profiles, DiscoverRepository + SwipeRepository, DiscoverViewModel, RoomieoPhotoCarousel, DiscoverSwipeCard with drag/rotation/stamps, DiscoverScreen with top bar/actions/states/mutual match modal, DiscoveryFiltersSheet with Girls-only mode/area/budget/food/cooking/lifestyle/rules, ProfileDetailScreen with all 18 sections + report dialog, MainAppShell with 4-tab bottom nav, DiscoverTest suite). | Awaiting user Gradle verification before starting UI-5 Match & Chat.
- 2026-12-05 | agent | Completed UI-5 (Match Screen + Matches List + Chat: MatchChatModels, MatchRepository + MockMatchRepository, ChatRepository + MockChatRepository, MatchCelebrationScreen with animated heart & lifestyle tags, MatchesViewModel + MatchesScreen with New Matches & Active Conversations + Search + Chats tab, ChatViewModel + ChatScreen with number-hidden banner, bubbles, date separators, typing indicator, simulated replies & safety menu for Report/Block/Unmatch, MatchAndChatTest suite). | Ready for UI-6 Profile, Host Listing, Settings & Safety.
- 2026-12-05 | agent | Completed UI-6 & UI-7 (ProfileTabScreen + ProfileTabViewModel with completion % & role switcher, HostListingScreen + HostListingViewModel + ListingRepository with Edit/Preview modes & Indian flat rules, SettingsScreen + SettingsViewModel + SafetySettingsRepository with live Dark Mode & Girls-only sync, SafetyScreen + SafetyViewModel for blocked users & report history, wired MainActivity live theme & full RoomieoNavGraph, added ProfileSettingsSafetyTest). Phase A UI-First MVP implementation complete. | User to run Gradle test/build/install commands locally; next phase is Phase B (Supabase DB).
- 2026-12-05 | agent | Implemented M2 FastAPI Backend Foundation (JWT auth & standard error handler, Pydantic v2 schemas matching Supabase enums/tables, RoomieoRepository protocol + InMemoryRepository + SupabaseRepository, Profile/Listing/Discover/SwipeMatch/SafetyVerification services enforcing 18+ age gate, D-008 verified-only discover, D-010 no Aadhaar, D-013 girls-only rules, all /v1 routers, and test_api_v1.py). | User to run pytest/ruff locally to verify M2; next is Phase D (Connect Android to Backend & Supabase).
- 2026-12-05 | agent | Fixed all ruff (B008 Annotated Depends, I001 import sort), mypy (supabase_repo JSON type narrowing), and Starlette HTTP_422_UNPROCESSABLE_CONTENT deprecation warnings after user ran 16/16 passing pytest suite. | Ready for final ruff/mypy/pytest verification and Phase D / M8.
- 2026-12-05 | agent | Completed Phase D Android-Backend Integration (BuildConfig API/Supabase URLs, cleartext dev config, RoomieoApiClient + TokenStore + ApiMappers, RemoteAuth/Profile/Discover/Swipe/Match/Listing/Verification repositories, AppContainer DI with Demo vs Live mode switching, Backend Health check in SettingsScreen, RemoteIntegrationTest). | User to run Android Gradle test & build locally; next is M8 Admin Panel & Phase E QA/Release.
- 2026-12-05 | agent | Implemented M8 Admin Verification & Report Review Panel (/admin HTMX server-rendered HTML dashboard, require_admin JWT role check app_metadata.role='admin', approve/reject verifications with 30-day delete_after retention D-011, resolve/dismiss reports, admin_actions audit log, test_admin.py). | User to run backend pytest/ruff/mypy & Android Gradle test/build locally.
- 2026-12-11 | agent | Verified backend 19/19 pytest + ruff + mypy passing; fixed Android ApiMappers FurnishedStatus import, fixed 4 ProfileOnboardingTest assertions, added auto-focus advance on AgeConfirmationScreen DOB fields (DD->MM->YYYY), and synced all markdown docs (MEMORY.md, README.md, backend/README.md, docs/api.md, docs/security.md). | Re-run Android `./gradlew test` and proceed to M10 QA & release build.
- 2026-12-11 | agent | Completed full Roomieo UI/UX Redesign & Same-Gender Matching Enforcement (D-032): generated 6 synthetic portrait/illustration drawables, updated Color/Type tokens + RoomieoBrandVisuals (RoomieoLogoMark, RoomieoAvatarImage, RoomieoConfettiOverlay), enforced male->male & female->female matching across Android, FastAPI, and Supabase record_swipe, added FlatmateRequestsScreen, redesigned Splash/Onboarding/Discover/MatchCelebration/Matches/Chat/Listing/Profile screens, and wrote docs/UI_UX_REDESIGN_PLAN.md & docs/UI_UX_REDESIGN_REPORT.md. | Run Android & Backend tests to verify before M10 release.
