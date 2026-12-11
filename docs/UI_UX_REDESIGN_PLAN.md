# Roomieo — Complete UI/UX Redesign & Same-Gender Matching Plan

> **Date:** 2026-12-11  
> **Scope:** Complete visual, UX, asset, and same-gender eligibility redesign across Android (`com.roomieo.app`), FastAPI (`backend/`), and Supabase (`supabase/`).

---

## 1. Repository Audit Summary

### What Exists & Works Well
- **Architecture:** Clean package-by-feature MVVM (`core/{designsystem,model,navigation,data,di,network}`, `feature/{auth,onboarding,profile,discover,filters,matches,chat,listing,settings,safety,splash}`).
- **Navigation & Modes:** Full `RoomieoNavGraph` + 4-tab `MainAppShell` (`Discover`, `Matches`, `Chats`, `Profile`) supporting both **Demo Mode** (22 offline synthetic profiles) and **Live Backend Mode** (`AppContainer` -> FastAPI + Supabase).
- **Backend & DB:** FastAPI `/v1/*` + `/admin/*` HTMX panel (19/19 pytest, `ruff`, `mypy` passing) and Supabase 12 RLS tables + `record_swipe` RPC.

### Gaps & Issues Identified
1. **Critical Matching Policy Gap (Cross-Gender Exposure):**
   - `MockDiscoverRepository`, `DiscoverService`, `SwipeMatchService`, `record_swipe` SQL function, `Step5Preferences`, `DiscoveryFiltersSheet`, and `HostListingScreen` (`mixedGenderAllowed`) currently allow cross-gender discovery unless `girls_only` is manually toggled.
   - **Required Fix:** Enforce strict **same-gender matching (`male -> male`, `female -> female`)** across Android UI/Repositories, FastAPI `DiscoverService` / `SwipeMatchService`, and Postgres `record_swipe`. Preserve `non_binary` and `prefer_not_to_say` in enums and log `Q-8` in `MEMORY.md` for founder confirmation.
2. **Visual & Asset Gap (Emoji-Heavy Placeholders):**
   - `android/app/src/main/res/drawable/` has zero profile photos or onboarding/room illustrations; `RoomieoPhotoCarousel` and `OnboardingScreen` rely on emojis (`👨‍💻`, `🤝`, `🏠`).
   - **Required Fix:** Generate and bundle synthetic, high-resolution Indian male/female portrait photos, same-gender onboarding friend illustration, and room photography into `res/drawable/`, plus custom Compose vector/Canvas illustrations for states & celebrations.
3. **Design Token Alignment:**
   - Update `Color.kt` to use `Muted = #77718F`, `Border = #E9E3F5`, `Surface = #FFFFFF`, `Background = #F8F7FF`, `Primary = #5B21B6`, `Accent = #FF7A59`, `DarkBase = #1F1B3A`.
   - Refine `Type.kt` hierarchy (Poppins-style display/headings + Inter-style body/labels, weights 400/500/600/700).
4. **Missing Screen & Layout Polish:**
   - **Flatmate Requests Screen (Screen L)** does not exist yet — must be built with person-first cards filtered by same-gender eligibility.
   - **Discover Card** needs a cleaner Tinder/Bumble-inspired layout: large portrait photo with top-right `Verified` pill, crisp white info section, lifestyle pills, and floating circular `X` (Skip) and Coral `♥` (Like) action buttons.
   - **Match Celebration** needs confetti/heart animations and side-by-side same-gender photos.
   - **Profile Screen** needs the clean account-overview list layout (`Verified User` card, `My Profile`, `My Listing`, `Flatmate Requests`, `My Matches`, `Settings`, `Safety & Privacy`, `Help & Support`, `Log Out`).

---

## 2. Design Token Updates (`core/designsystem`)
- `Color.kt`: Add exact `RoomieoMuted = Color(0xFF77718F)`, `RoomieoBorder = Color(0xFFE9E3F5)`, `RoomieoSurfaceLight = Color(0xFFFFFFFF)`, dark surfaces anchored on `#1F1B3A`.
- `Type.kt`: Explicit 400/500/600/700 hierarchy for display, headline, title, body, and label styles.
- `RoomieoPhotoCarousel.kt`: Support real `DrawableRes` photo assets with smooth crossfade + story-bar indicators (fallback gradient only if no drawable).
- `RoomieoIllustrations.kt`: Custom vector/Canvas illustrations & animated loaders/confetti/typing dots (respecting `LocalReducedMotion` / system animator scale).

---

## 3. Screen-by-Screen Redesign Plan

| Milestone | Screens / Layers | Key Changes |
|---|---|---|
| **M1: Assets & Design System** | `res/drawable/`, `Color.kt`, `Type.kt`, `RoomieoPhotoCarousel.kt`, `RoomieoAnimations.kt` | Bundle synthetic portraits & illustrations, update brand tokens, add confetti/heart/shield animations. |
| **M2: Same-Gender Enforcement** | `MockDiscoverRepository`, `DiscoverService`, `SwipeMatchService`, `supabase/migrations/` | Enforce `male->male` & `female->female` everywhere; update `test_api_v1.py` & `DiscoverTest.kt`. |
| **M3: Splash, Onboarding & Auth** | `SplashScreen`, `OnboardingScreen`, `LoginScreen`, `OtpVerificationScreen`, `AgeConfirmationScreen`, `RoleSelectionScreen` | Branded house-with-two-people tile, 4 same-gender slides, auto-advance OTP & DOB, clear same-gender explanation on gender/role selection. |
| **M4: Profile Onboarding** | `Step1..Step6`, `ProfileOnboardingScreen`, `ProfileCompletionSuccessScreen` | Photo picker with bundled synthetic portraits, remove opposite-gender options from Step 5, polished verification status cards. |
| **M5: Discover, Filters & Detail** | `DiscoverSwipeCard`, `DiscoverScreen`, `DiscoveryFiltersSheet`, `ProfileDetailScreen` | Portrait-first photo card, floating `X` / Coral `♥` buttons, haptic feedback, remove cross-gender filter, add Block + Report on Detail. |
| **M6: Match Celebration, Matches & Chat** | `MatchCelebrationScreen`, `MatchesScreen`, `ChatScreen` | Confetti + pulsing heart animation, online indicator, number-hidden privacy banner, clean rounded bubbles. |
| **M7: Host Listing & Flatmate Requests** | `HostListingScreen`, `FlatmateRequestsScreen` (new) | Same-gender flatmate notice, remove `mixedGenderAllowed`, room photo preview, person-first Flatmate Requests screen. |
| **M8: Profile, Settings, Verification, Safety & QA** | `ProfileTabScreen`, `SettingsScreen`, `SafetyScreen`, `RoomieoNavGraph` | Account-overview list layout, Log Out button, Data Export/Deletion actions in Safety, full test & build verification. |

---

## 4. Testing Strategy & Risks
- **Backend:** Run `pytest -v`, `ruff check`, `mypy app` after enforcing same-gender eligibility in `DiscoverService` and `SwipeMatchService`.
- **Android:** Run `.\gradlew test`, `.\gradlew assembleDebug`, and `.\gradlew installDebug` after every milestone group.
- **Risks:**
  - Existing tests in `test_api_v1.py` or `DiscoverTest.kt` that assumed cross-gender matching must be updated to test same-gender enforcement explicitly.
  - Bundled PNG assets must be appropriately sized (`<= 1024px`) to keep APK size fast and memory usage low.
