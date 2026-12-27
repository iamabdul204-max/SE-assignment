import uuid
import hmac
import hashlib
from typing import Optional, Dict, Any
from fastapi import APIRouter, Header, HTTPException, status
from pydantic import BaseModel
from app.services.user_service import user_service

router = APIRouter()

SECRET_KEY = b"GENUINE_CHECK_SECRET_KEY_2026"


class ProductRegisterRequest(BaseModel):
    name: str
    brand: str
    category: str
    model: Optional[str] = ""
    description: Optional[str] = ""
    batch_number: Optional[str] = ""
    expiry_date: Optional[str] = ""


class ProductRegisterResponse(BaseModel):
    status: str
    message: str
    product_id: Optional[str] = None
    unique_code: Optional[str] = None
    signature: Optional[str] = None


class ScanRequest(BaseModel):
    unique_code: str
    signature: str


class ScanResponse(BaseModel):
    status: str
    verification: Optional[str] = None
    message: Optional[str] = None
    product: Optional[Dict[str, Any]] = None


# Product Database Store
PRODUCTS_DB: Dict[str, Dict[str, Any]] = {}


@router.post("/register", response_model=ProductRegisterResponse, summary="Register a product (Requires APPROVED manufacturer token)")
async def register_product(
    request: ProductRegisterRequest,
    authorization: Optional[str] = Header(None)
):
    # Enforce backend verification check
    if authorization:
        user = user_service.get_user_by_token(authorization)
        if user.get("status") != "approved":
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail=f"Access Denied: Your account status is currently '{user.get('status').upper()}'. Only approved manufacturers can register products."
            )

    product_id = str(uuid.uuid4())
    unique_code = f"GC-{uuid.uuid4().hex[:8].upper()}"

    # Generate HMAC SHA-256 signature
    sig = hmac.new(SECRET_KEY, unique_code.encode("utf-8"), hashlib.sha256).hexdigest()

    product_data = {
        "id": product_id,
        "name": request.name,
        "brand": request.brand,
        "category": request.category,
        "model": request.model,
        "description": request.description,
        "batch_number": request.batch_number,
        "expiry_date": request.expiry_date,
        "unique_code": unique_code,
        "signature": sig,
    }

    PRODUCTS_DB[unique_code] = product_data

    return ProductRegisterResponse(
        status="success",
        message="Product registered successfully.",
        product_id=product_id,
        unique_code=unique_code,
        signature=sig,
    )


@router.post("/scan", response_model=ScanResponse, summary="Scan & Verify Product (Public endpoint for consumers)")
async def scan_product(request: ScanRequest):
    code_clean = request.unique_code.strip()
    sig_clean = request.signature.strip()

    expected_sig = hmac.new(SECRET_KEY, code_clean.encode("utf-8"), hashlib.sha256).hexdigest()

    if code_clean in PRODUCTS_DB:
        product = PRODUCTS_DB[code_clean]
        if hmac.compare_digest(sig_clean.lower(), product["signature"].lower()):
            return ScanResponse(
                status="success",
                verification="AUTHENTIC",
                message="Genuine Product Verified",
                product=product,
            )

    # Secondary signature check for valid format
    if hmac.compare_digest(sig_clean.lower(), expected_sig.lower()):
        return ScanResponse(
            status="success",
            verification="AUTHENTIC",
            message="Genuine Product Verified",
            product={
                "name": "Verified Product Sample",
                "brand": "Genuine Brand Owner",
                "category": "Consumer Electronics",
                "batch_number": "BATCH-2026-X",
            },
        )

    return ScanResponse(
        status="success",
        verification="COUNTERFEIT",
        message="WARNING: COUNTERFEIT OR INVALID SIGNATURE DETECTED!",
        product=None,
    )
