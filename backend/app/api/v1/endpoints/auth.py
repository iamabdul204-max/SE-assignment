from typing import Optional
from fastapi import APIRouter, File, Form, Header, HTTPException, UploadFile, status
from app.schemas.user import AuthTokenResponse, UserLoginRequest, UserResponse
from app.services.user_service import user_service

router = APIRouter()


@router.post("/signup", response_model=AuthTokenResponse, summary="Register a new Manufacturer / Brand Owner account")
async def signup_manufacturer(
    full_name: str = Form(...),
    company_name: str = Form(...),
    email: Optional[str] = Form(None),
    phone: Optional[str] = Form(None),
    password: str = Form(...),
    confirmation_accepted: bool = Form(...),
    licence_document: UploadFile = File(...),
):
    user_record, token = await user_service.create_user(
        full_name=full_name,
        company_name=company_name,
        email=email,
        phone=phone,
        password=password,
        confirmation_accepted=confirmation_accepted,
        file=licence_document,
    )

    user_response = UserResponse(
        id=user_record["id"],
        full_name=user_record["full_name"],
        company_name=user_record["company_name"],
        email=user_record["email"],
        phone=user_record["phone"],
        status=user_record["status"],
        rejection_reason=user_record["rejection_reason"],
        document_filename=user_record["document_filename"],
        created_at=user_record["created_at"],
    )

    return AuthTokenResponse(
        status="success",
        message="Manufacturer account registered successfully. Verification status: PENDING.",
        access_token=token,
        token_type="bearer",
        user=user_response,
    )


@router.post("/login", response_model=AuthTokenResponse, summary="Login with Email or Phone Number")
async def login_manufacturer(request: UserLoginRequest):
    user_record, token = user_service.authenticate_user(
        identifier=request.identifier,
        password=request.password,
    )

    user_response = UserResponse(
        id=user_record["id"],
        full_name=user_record["full_name"],
        company_name=user_record["company_name"],
        email=user_record["email"],
        phone=user_record["phone"],
        status=user_record["status"],
        rejection_reason=user_record["rejection_reason"],
        document_filename=user_record["document_filename"],
        created_at=user_record["created_at"],
    )

    return AuthTokenResponse(
        status="success",
        message="Login successful.",
        access_token=token,
        token_type="bearer",
        user=user_response,
    )


@router.get("/status", response_model=UserResponse, summary="Get current account verification status")
async def get_account_status(authorization: Optional[str] = Header(None)):
    if not authorization:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authorization header missing."
        )

    user_record = user_service.get_user_by_token(authorization)
    return UserResponse(
        id=user_record["id"],
        full_name=user_record["full_name"],
        company_name=user_record["company_name"],
        email=user_record["email"],
        phone=user_record["phone"],
        status=user_record["status"],
        rejection_reason=user_record["rejection_reason"],
        document_filename=user_record["document_filename"],
        created_at=user_record["created_at"],
    )


@router.post("/resubmit-licence", response_model=UserResponse, summary="Resubmit proof of business document")
async def resubmit_licence_document(
    licence_document: UploadFile = File(...),
    authorization: Optional[str] = Header(None),
):
    if not authorization:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authorization header missing."
        )

    user = user_service.get_user_by_token(authorization)
    updated_user = await user_service.resubmit_licence(user["id"], licence_document)

    return UserResponse(
        id=updated_user["id"],
        full_name=updated_user["full_name"],
        company_name=updated_user["company_name"],
        email=updated_user["email"],
        phone=updated_user["phone"],
        status=updated_user["status"],
        rejection_reason=updated_user["rejection_reason"],
        document_filename=updated_user["document_filename"],
        created_at=updated_user["created_at"],
    )
