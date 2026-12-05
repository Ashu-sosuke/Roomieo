from typing import Annotated
from uuid import UUID

import jwt
from fastapi import Depends, Header, status

from app.config import settings
from app.core.errors import AppError


def decode_supabase_jwt(token: str) -> dict[str, object]:
    """Verify and decode a Supabase HS256 JWT."""
    try:
        payload = jwt.decode(
            token,
            settings.SUPABASE_JWT_SECRET,
            algorithms=["HS256"],
            options={"verify_aud": False},
        )
        return dict(payload)
    except jwt.ExpiredSignatureError as exc:
        raise AppError(
            code="TOKEN_EXPIRED",
            message="Access token has expired.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        ) from exc
    except jwt.InvalidTokenError as exc:
        raise AppError(
            code="INVALID_TOKEN",
            message="Invalid authentication token.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        ) from exc


async def get_current_user_id(
    authorization: Annotated[str | None, Header()] = None,
) -> UUID:
    """Extract and validate auth.uid() from the Bearer JWT."""
    if not authorization or not authorization.lower().startswith("bearer "):
        raise AppError(
            code="UNAUTHORIZED",
            message="Missing or malformed Authorization header.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )

    token = authorization[7:].strip()
    if not token:
        raise AppError(
            code="UNAUTHORIZED",
            message="Empty Bearer token.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )

    payload = decode_supabase_jwt(token)
    sub = payload.get("sub")
    if not isinstance(sub, str):
        raise AppError(
            code="INVALID_TOKEN",
            message="Token missing subject claim.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )

    try:
        return UUID(sub)
    except ValueError as exc:
        raise AppError(
            code="INVALID_TOKEN",
            message="Token subject is not a valid UUID.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        ) from exc


async def require_admin(
    authorization: Annotated[str | None, Header()] = None,
) -> UUID:
    """Verify JWT and enforce app_metadata.role == 'admin' (D-020)."""
    if not authorization or not authorization.lower().startswith("bearer "):
        raise AppError(
            code="UNAUTHORIZED",
            message="Missing or malformed Authorization header.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )

    token = authorization[7:].strip()
    if not token:
        raise AppError(
            code="UNAUTHORIZED",
            message="Empty Bearer token.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )

    payload = decode_supabase_jwt(token)
    app_meta = payload.get("app_metadata")
    role = app_meta.get("role") if isinstance(app_meta, dict) else None
    if role != "admin":
        raise AppError(
            code="FORBIDDEN",
            message="Admin privileges required.",
            status_code=status.HTTP_403_FORBIDDEN,
        )

    sub = payload.get("sub")
    if not isinstance(sub, str):
        raise AppError(
            code="INVALID_TOKEN",
            message="Token missing subject claim.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )
    try:
        return UUID(sub)
    except ValueError as exc:
        raise AppError(
            code="INVALID_TOKEN",
            message="Token subject is not a valid UUID.",
            status_code=status.HTTP_401_UNAUTHORIZED,
        ) from exc


CurrentUserId = Annotated[UUID, Depends(get_current_user_id)]
AdminUserId = Annotated[UUID, Depends(require_admin)]
