from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import settings

app = FastAPI(
    title="Roomieo API",
    version="1.0.0",
    description="Backend API for Roomieo - flatmate finder for India",
)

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


@app.get("/health", tags=["System"])
async def health_check() -> dict[str, str]:
    """Health check endpoint (no auth required)."""
    return {"status": "ok", "environment": settings.ENVIRONMENT}
