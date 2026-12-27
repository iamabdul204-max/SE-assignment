from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from starlette.exceptions import HTTPException as StarletteHTTPException
from fastapi.exceptions import RequestValidationError

from app.core.config import settings
from app.core.errors import (
    APIError,
    http_exception_handler,
    validation_exception_handler,
    app_exception_handler,
    generic_exception_handler,
)
from app.api.router import api_router


def create_application() -> FastAPI:
    application = FastAPI(
        title=settings.PROJECT_NAME,
        version=settings.VERSION,
        description="FastAPI backend foundation for Genuine Check Android Application.",
        docs_url="/docs",
        redoc_url="/redoc",
    )

    # Configurable CORS middleware for browser-based development
    # (Note: Native Android HTTP requests do not enforce CORS)
    cors_origins = (
        settings.CORS_ORIGINS
        if isinstance(settings.CORS_ORIGINS, list)
        else [settings.CORS_ORIGINS]
    )

    application.add_middleware(
        CORSMiddleware,
        allow_origins=cors_origins,
        allow_credentials=True,
        allow_methods=["*"],
        allow_headers=["*"],
    )

    # Global Exception Handlers
    application.add_exception_handler(StarletteHTTPException, http_exception_handler)
    application.add_exception_handler(RequestValidationError, validation_exception_handler)
    application.add_exception_handler(APIError, app_exception_handler)
    application.add_exception_handler(Exception, generic_exception_handler)

    # Clean route inclusion via centralized API router
    application.include_router(api_router)

    return application


app = create_application()
