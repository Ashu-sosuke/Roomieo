# Roomieo — UI/UX Redesign & Same-Gender Matching Report

> **Date:** 2026-12-11  
> **Scope:** Complete Android UI/UX redesign (`com.roomieo.app`) + Same-gender matching enforcement across Android, FastAPI, and Supabase.

---

## 1. Done

### Design System & Visual Assets
- **Brand Tokens ([Color.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/core/designsystem/theme/Color.kt), [Type.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/core/designsystem/theme/Type.kt), [Theme.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/core/designsystem/theme/Theme.kt)):**
  - Updated palette with `RoomieoMuted = #77718F`, `RoomieoBorder = #E9E3F5`, `RoomieoSurfaceLight = #FFFFFF`, `RoomieoLightBackground = #F8F7FF`, `RoomieoPurplePrimary = #5B21B6`, `RoomieoCoralAccent = #FF7A59`, `RoomieoBackgroundDark = #1F1B3A`.
  - Standardized typography hierarchy (`RoomieoDisplayFamily`, `RoomieoBodyFamily`, weights 400/500/600/700).
- **Custom Brand Visuals & Animations ([RoomieoBrandVisuals.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/core/designsystem/components/RoomieoBrandVisuals.kt), [RoomieoPhotoCarousel.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/core/designsystem/components/RoomieoPhotoCarousel.kt)):**
  - `RoomieoLogoMark`: Custom Canvas purple house silhouette with white and coral people inside.
  - `RoomieoAvatarImage`: Real portrait photo rendering with clean fallback initials.
  - `RoomieoConfettiOverlay`: Lightweight Canvas confetti animation.
- **Bundled Synthetic Assets (`android/app/src/main/res/drawable/`):**
  - `avatar_male_1.jpg`, `avatar_male_2.jpg`, `avatar_female_1.jpg`, `avatar_female_2.jpg`
  - `illus_onboarding_friends.jpg` (same-gender friends illustration)
  - `illus_room_bedroom.jpg` (sunlit purple-accented apartment bedroom)

### Same-Gender Matching Enforcement (`D-032`)
- **Database ([20261211000004_same_gender_matching.sql](file:///d:/CodeHub/Roomieo/supabase/migrations/20261211000004_same_gender_matching.sql)):** Updated `record_swipe` to enforce `v_from_gender = v_to_gender` for `male` and `female` profiles.
- **Backend ([discover_service.py](file:///d:/CodeHub/Roomieo/backend/app/services/discover_service.py), [swipe_match_service.py](file:///d:/CodeHub/Roomieo/backend/app/services/swipe_match_service.py)):** Enforced `row["gender"] == my_gender` in Discover and `403 SAME_GENDER_REQUIRED` on cross-gender swipes.
- **Android ([DiscoverRepository.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/core/data/repository/DiscoverRepository.kt), [MatchRepository.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/core/data/repository/MatchRepository.kt)):** Enforced same-gender filtering in `MockDiscoverRepository` and seeded `MockMatchRepository` with same-gender matches.

### Screens Redesigned & Added
- **Splash & Onboarding ([SplashScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/splash/SplashScreen.kt), [OnboardingScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/onboarding/OnboardingScreen.kt)):** Custom `RoomieoLogoMark`, 4-slide onboarding with bundled illustrations, 2x2 pillar grid, and safety shield.
- **Role Selection & Profile Onboarding ([RoleSelectionScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/onboarding/RoleSelectionScreen.kt), [Step1BasicInfo.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/profile/onboarding/steps/Step1BasicInfo.kt), [Step5Preferences.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/profile/onboarding/steps/Step5Preferences.kt)):** Portrait photo picker, explicit same-gender matching cards, removed cross-gender preference options.
- **Discover, Filters & Detail ([DiscoverSwipeCard.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/discover/DiscoverSwipeCard.kt), [DiscoverScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/discover/DiscoverScreen.kt), [DiscoveryFiltersSheet.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/filters/DiscoveryFiltersSheet.kt)):** Top-right `Verified` pill, portrait-first photo carousel, haptic feedback on Like/Skip, removed cross-gender filter.
- **Match Celebration, Matches & Chat ([MatchCelebrationScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/matches/MatchCelebrationScreen.kt), [MatchesScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/matches/MatchesScreen.kt), [ChatScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/chat/ChatScreen.kt)):** Confetti + pulsing heart animation, side-by-side same-gender portraits, online indicator dot, *"Your number stays private. Chat opens only after a mutual match."* banner.
- **Host Listing & Flatmate Requests ([HostListingScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/listing/HostListingScreen.kt), [FlatmateRequestsScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/requests/FlatmateRequestsScreen.kt)):** Room illustration gallery, same-gender flatmate policy card, new person-first Flatmate Requests screen + post bottom sheet.
- **Profile Tab ([ProfileTabScreen.kt](file:///d:/CodeHub/Roomieo/android/app/src/main/java/com/roomieo/app/feature/profile/ProfileTabScreen.kt)):** Account overview list layout with `Verified User` card, Role Switcher, My Listing, Flatmate Requests, My Matches, Settings, Safety & Privacy, and Log Out.

---

## 2. Tests
- Updated [DiscoverTest.kt](file:///d:/CodeHub/Roomieo/android/app/src/test/java/com/roomieo/app/feature/discover/DiscoverTest.kt), [MatchAndChatTest.kt](file:///d:/CodeHub/Roomieo/android/app/src/test/java/com/roomieo/app/feature/matches/MatchAndChatTest.kt), and [test_api_v1.py](file:///d:/CodeHub/Roomieo/backend/tests/test_api_v1.py) for same-gender matching rules.
- **Pending local execution:** Run `.\gradlew test assembleDebug installDebug` in `android/` and `.\.venv\Scripts\python.exe -m pytest -v` in `backend/`.

---

## 3. Design Decisions & Outstanding Issues
- **Decisions:** `D-032` (strict same-gender matching across UI, FastAPI, and Postgres).
- **Open Question (`Q-8`):** Matching eligibility for `non_binary` and `prefer_not_to_say` enum values is preserved in the schema and awaits founder policy confirmation.
- **Typography:** Uses geometric sans (`FontFamily.SansSerif`) with explicit weight hierarchy; bundled `.ttf` Poppins/Inter font files can be dropped into `res/font/` at any time without changing component code.

---

## 4. Next Steps
1. Run Android Gradle tests & install debug APK on emulator/device.
2. Run Backend `pytest`, `ruff`, and `mypy`.
3. Complete **M10 End-to-End QA & Release Build**.
