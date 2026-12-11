# Roomieo Security & Privacy Principles

## Non-negotiable Rules
1. **Row Level Security (RLS)** is enabled on all tables in Supabase with explicit, tested policies.
2. **Service Role Key** lives solely in backend environment variables and is never exposed to clients or checked into source control.
3. **No Phone or Email Exposure**: Phone numbers and emails are never exposed via APIs or RLS to other users (`D-012`).
4. **ID Documents & Retention**: Uploaded to private storage bucket `verification-docs`, accessible only to admins via short-lived signed URLs, and marked for deletion 30 days after decision (`delete_after`, `D-011`).
5. **No Aadhaar Storage**: Aadhaar numbers are never collected, stored, or logged (`D-010`, enforced in UI and Pydantic validation).
6. **Age Gate**: Minimum age of 18 is enforced at onboarding UI, DB check constraint (`check_age_18`), and FastAPI service validation (`D-007`).
7. **Girls-Only Enforcement**: Enforced server-side in `DiscoverService` and RLS (`D-013`), never only in UI.
8. **Admin Role Gating**: `/admin/*` endpoints verify `app_metadata.role == 'admin'` from the Supabase JWT and record all decisions in `admin_actions` (`D-020`).
