# Roomieo API Documentation

## Overview
All endpoints are versioned under `/v1` (except system `/health`).
Supabase JWT (Bearer token in `Authorization` header) is required for all endpoints unless explicitly marked public.

Error shape:
```json
{
  "error": {
    "code": "ERROR_CODE",
    "message": "Human-readable description"
  }
}
```

## System
### `GET /health`
- **Auth:** None
- **Response:**
  ```json
  {
    "status": "ok",
    "environment": "local"
  }
  ```
