from typing import List, Union
from pydantic import field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    PROJECT_NAME: str = "Genuine Check API"
    VERSION: str = "1.0.0"
    ENVIRONMENT: str = "development"

    # Configurable CORS allowlist through environment variables.
    # Native Android HTTP clients (Retrofit/OkHttp) do not enforce CORS policies.
    # Configured here for web/browser clients in future development.
    CORS_ORIGINS: Union[List[str], str] = [
        "http://127.0.0.1:8000",
        "http://localhost:8000",
        "http://10.0.2.2:8000",
    ]

    @field_validator("CORS_ORIGINS", mode="before")
    @classmethod
    def assemble_cors_origins(cls, v: Union[str, List[str]]) -> List[str]:
        if isinstance(v, str):
            if not v.startswith("["):
                return [i.strip() for i in v.split(",") if i.strip()]
        return v  # type: ignore

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=True,
        extra="ignore",
    )


settings = Settings()
