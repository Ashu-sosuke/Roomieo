# Roomieo Backend

FastAPI backend service powering Roomieo product rules, hard-filter matching, verification reviews, reports, and administrative functions.

## Setup

```bash
python -m venv .venv
source .venv/bin/activate  # on Windows: .venv\Scripts\activate
pip install -e ".[dev]"
cp .env.example .env
uvicorn app.main:app --reload
```
