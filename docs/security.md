# Roomieo Security & Privacy Principles

## Non-negotiable Rules
1. **Row Level Security (RLS)** is enabled on all tables in Supabase with explicit, tested policies.
2. **Service Role Key** lives solely in backend environment variables and is never exposed to clients or checked into source control.
3. **No Phone or Email Exposure**: Phone numbers and emails are never exposed via APIs or RLS to other users.
4. **ID Documents**: Uploaded to private storage bucket `verification-docs` and only accessible by admins via short-lived signed URLs (5 minutes max).
5. **No Aadhaar Storage**: Aadhaar numbers are never collected, stored, or logged (D-010).
6. **Age Gate**: Minimum age of 18 is enforced at registration, DB constraints, and backend validations.
