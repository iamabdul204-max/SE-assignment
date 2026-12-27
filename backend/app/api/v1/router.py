from fastapi import APIRouter
from app.api.v1.endpoints import health, auth, admin, product

api_router = APIRouter()
api_router.include_router(health.router, tags=["Health"])
api_router.include_router(auth.router, prefix="/auth", tags=["Manufacturer Auth"])
api_router.include_router(admin.router, prefix="/admin", tags=["Admin Verification"])
api_router.include_router(product.router, prefix="/product", tags=["Products"])
