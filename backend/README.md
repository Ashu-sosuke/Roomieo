# Roomieo Backend

FastAPI backend service powering Roomieo product rules, hard-filter discovery, atomic swipe/matching, verification reviews, safety reports, and the HTMX admin panel.

## Architecture
- `app/core/`: JWT auth (`get_current_user_id`, `require_admin`), standard error handling (`AppError`), and config (`Settings`).
- `app/models/`: Pydantic v2 schemas aligned with `supabase/migrations/`.
- `app/repositories/`: `RoomieoRepository` protocol, `SupabaseRepository` (service-role client), and `InMemoryRepository` (for fast isolated tests).
- `app/services/`: Business rules (`ProfileService`, `ListingService`, `DiscoverService`, `SwipeMatchService`, `SafetyVerificationService`, `AdminService`).
- `app/routers/`: `/v1/*` JSON endpoints and `/admin/*` HTMX HTML views.

## Setup & Local Commands

```powershell
cd backend
python -m venv .venv
.\.venv\Scripts\activate
pip install -e ".[dev]"
cp .env.example .env

# Run server
.\.venv\Scripts\uvicorn.exe app.main:app --reload --host 0.0.0.0 --port 8000

# Run tests, linter & type checker
.\.venv\Scripts\python.exe -m pytest -v
.\.venv\Scripts\python.exe -m ruff check app tests
.\.venv\Scripts\python.exe -m mypy app
```
