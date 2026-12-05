from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import settings
from app.core.errors import register_exception_handlers
from app.routers import (
    admin,
    v1_discover,
    v1_listings,
    v1_profile,
    v1_safety_verification,
    v1_swipes_matches,
)

app = FastAPI(
    title="Roomieo API",
    version="1.0.0",
    description="Backend API for Roomieo - flatmate finder for India",
)

register_exception_handlers(app)

# CORS configuration
origins = [
    "http://localhost:3000",
    "http://localhost:8000",
]
if settings.ENVIRONMENT == "local":
    origins.append("*")

app.add_middleware(
    CORSMiddleware,
    allow_origins=origins if settings.ENVIRONMENT != "local" else ["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(v1_profile.router)
app.include_router(v1_listings.router)
app.include_router(v1_discover.router)
app.include_router(v1_swipes_matches.router)
app.include_router(v1_safety_verification.router)
app.include_router(admin.router)


@app.get("/health", tags=["System"])
async def health_check() -> dict[str, str]:
    """Health check endpoint (no auth required)."""
    return {"status": "ok", "environment": settings.ENVIRONMENT}
