from fastapi import APIRouter
from app.api.v1.router import api_router as v1_router
from app.api.v1.endpoints import product

api_router = APIRouter()
# API v1 routes (/api/v1/...)
api_router.include_router(v1_router, prefix="/api/v1")
# Compatibility product routes (/api/product/...)
api_router.include_router(product.router, prefix="/api/product", tags=["Products Legacy"])
