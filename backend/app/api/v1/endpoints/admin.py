from typing import List, Optional
from fastapi import APIRouter, HTTPException, status
from app.schemas.user import AdminRejectRequest, UserResponse
from app.services.user_service import user_service

router = APIRouter()


@router.get("/applications", response_model=List[UserResponse], summary="List all manufacturer applications")
async def list_applications():
    users = user_service.get_all_applications()
    return [
        UserResponse(
            id=u["id"],
            full_name=u["full_name"],
            company_name=u["company_name"],
            email=u.get("email"),
            phone=u.get("phone"),
            status=u["status"],
            rejection_reason=u.get("rejection_reason"),
            document_filename=u.get("document_filename"),
            created_at=u["created_at"],
        )
        for u in users
    ]


@router.post("/approve/{user_id}", response_model=UserResponse, summary="Approve a manufacturer application")
async def approve_manufacturer(user_id: str):
    updated = user_service.approve_user(user_id)
    return UserResponse(
        id=updated["id"],
        full_name=updated["full_name"],
        company_name=updated["company_name"],
        email=updated.get("email"),
        phone=updated.get("phone"),
        status=updated["status"],
        rejection_reason=updated.get("rejection_reason"),
        document_filename=updated.get("document_filename"),
        created_at=updated["created_at"],
    )


@router.post("/reject/{user_id}", response_model=UserResponse, summary="Reject a manufacturer application")
async def reject_manufacturer(user_id: str, request: AdminRejectRequest):
    if not request.reason or not request.reason.strip():
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="A clear rejection reason must be provided."
        )

    updated = user_service.reject_user(user_id, request.reason.strip())
    return UserResponse(
        id=updated["id"],
        full_name=updated["full_name"],
        company_name=updated["company_name"],
        email=updated.get("email"),
        phone=updated.get("phone"),
        status=updated["status"],
        rejection_reason=updated.get("rejection_reason"),
        document_filename=updated.get("document_filename"),
        created_at=updated["created_at"],
    )
