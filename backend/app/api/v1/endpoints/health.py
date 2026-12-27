from datetime import datetime, timezone
from fastapi import APIRouter
from app.core.config import settings
from app.schemas.health import HealthCheckResponse, RootStatusResponse

router = APIRouter()


@router.get("/", response_model=RootStatusResponse, summary="Get application info and API status")
async def get_root_status():
    return RootStatusResponse(
        app_name=settings.PROJECT_NAME,
        status="running",
        version=settings.VERSION,
    )


@router.get("/health", response_model=HealthCheckResponse, summary="Get server health status")
async def get_health_status():
    return HealthCheckResponse(
        status="healthy",
        timestamp=datetime.now(timezone.utc),
        version=settings.VERSION,
        environment=settings.ENVIRONMENT,
    )
