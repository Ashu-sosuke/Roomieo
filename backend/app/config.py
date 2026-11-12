from typing import Literal

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    ENVIRONMENT: Literal["local", "staging", "production"] = "local"
    PORT: int = 8000
    HOST: str = "0.0.0.0"

    SUPABASE_URL: str = "http://localhost:54321"
    SUPABASE_ANON_KEY: str = "dummy-anon-key"
    SUPABASE_SERVICE_ROLE_KEY: str = "dummy-service-role-key"
    SUPABASE_JWT_SECRET: str = "dummy-jwt-secret-min-32-chars-long"

    FCM_CREDENTIALS_JSON: str | None = None
    ADMIN_SECRET_KEY: str = "admin-secret-key-change-in-prod"

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )


settings = Settings()
