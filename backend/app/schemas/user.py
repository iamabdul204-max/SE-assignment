from typing import Optional
from pydantic import BaseModel, EmailStr, Field


class UserSignupRequest(BaseModel):
    full_name: str
    company_name: str
    email: Optional[str] = None
    phone: Optional[str] = None
    password: str
    confirmation_accepted: bool = False


class UserLoginRequest(BaseModel):
    identifier: str  # Email or Phone
    password: str


class UserResponse(BaseModel):
    id: str
    full_name: str
    company_name: str
    email: Optional[str] = None
    phone: Optional[str] = None
    status: str  # "pending", "approved", "rejected"
    rejection_reason: Optional[str] = None
    document_filename: Optional[str] = None
    created_at: str


class AuthTokenResponse(BaseModel):
    status: str = "success"
    message: str
    access_token: str
    token_type: str = "bearer"
    user: UserResponse


class AdminRejectRequest(BaseModel):
    reason: str = Field(..., example="Document is blurry or expired.")
