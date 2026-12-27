import os
import json
import uuid
import hashlib
import secrets
from datetime import datetime, timezone
from typing import Dict, List, Optional
from fastapi import UploadFile, HTTPException, status
from app.schemas.user import UserResponse

STORAGE_DIR = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(__file__))), "storage")
LICENCE_DIR = os.path.join(STORAGE_DIR, "licences")
USERS_FILE = os.path.join(STORAGE_DIR, "users_db.json")
TOKENS_FILE = os.path.join(STORAGE_DIR, "tokens_db.json")

os.makedirs(LICENCE_DIR, exist_ok=True)

ALLOWED_EXTENSIONS = {".pdf", ".jpg", ".jpeg", ".png"}
MAX_FILE_SIZE = 10 * 1024 * 1024  # 10 MB


def _hash_password(password: str, salt: Optional[str] = None) -> tuple[str, str]:
    if not salt:
        salt = secrets.token_hex(16)
    salted_pwd = (password + salt).encode('utf-8')
    pwd_hash = hashlib.sha256(salted_pwd).hexdigest()
    return pwd_hash, salt


def _load_json(file_path: str) -> dict:
    if os.path.exists(file_path):
        try:
            with open(file_path, "r", encoding="utf-8") as f:
                return json.load(f)
        except Exception:
            return {}
    return {}


def _save_json(file_path: str, data: dict):
    os.makedirs(os.path.dirname(file_path), exist_ok=True)
    with open(file_path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2)


class UserService:
    def __init__(self):
        self.users = _load_json(USERS_FILE)
        self.tokens = _load_json(TOKENS_FILE)

    def _sync(self):
        _save_json(USERS_FILE, self.users)
        _save_json(TOKENS_FILE, self.tokens)

    def validate_file(self, file: UploadFile) -> str:
        filename = file.filename or ""
        ext = os.path.splitext(filename)[1].lower()
        if ext not in ALLOWED_EXTENSIONS:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail=f"Invalid file format '{ext}'. Only PDF, JPG, and PNG files are supported."
            )
        return ext

    async def save_licence_file(self, user_id: str, file: UploadFile) -> str:
        ext = self.validate_file(file)
        saved_filename = f"{user_id}_licence{ext}"
        destination_path = os.path.join(LICENCE_DIR, saved_filename)

        content = await file.read()
        if len(content) > MAX_FILE_SIZE:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="File size exceeds maximum allowed limit of 10MB."
            )

        with open(destination_path, "wb") as f:
            f.write(content)

        return saved_filename

    async def create_user(
        self,
        full_name: str,
        company_name: str,
        email: Optional[str],
        phone: Optional[str],
        password: str,
        confirmation_accepted: bool,
        file: UploadFile,
    ) -> tuple[dict, str]:
        email_clean = email.strip() if email else None
        phone_clean = phone.strip() if phone else None

        if not email_clean and not phone_clean:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="At least one contact identifier (Email Address or Phone Number) must be provided."
            )

        if not confirmation_accepted:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="You must confirm that you are an authorized representative of the business."
            )

        # Check existing email / phone
        for uid, user in self.users.items():
            if email_clean and user.get("email") == email_clean:
                raise HTTPException(
                    status_code=status.HTTP_400_BAD_REQUEST,
                    detail="An account with this email address already exists."
                )
            if phone_clean and user.get("phone") == phone_clean:
                raise HTTPException(
                    status_code=status.HTTP_400_BAD_REQUEST,
                    detail="An account with this phone number already exists."
                )

        user_id = str(uuid.uuid4())
        doc_filename = await self.save_licence_file(user_id, file)
        pwd_hash, salt = _hash_password(password)

        user_record = {
            "id": user_id,
            "full_name": full_name,
            "company_name": company_name,
            "email": email_clean,
            "phone": phone_clean,
            "password_hash": pwd_hash,
            "salt": salt,
            "status": "pending",  # DEFAULT REQUIREMENT: ALWAYS PENDING ON SIGNUP
            "rejection_reason": None,
            "document_filename": doc_filename,
            "created_at": datetime.now(timezone.utc).isoformat(),
        }

        self.users[user_id] = user_record
        token = secrets.token_hex(24)
        self.tokens[token] = user_id
        self._sync()

        return user_record, token

    def authenticate_user(self, identifier: str, password: str) -> tuple[dict, str]:
        identifier_clean = identifier.strip()
        found_user = None

        for uid, user in self.users.items():
            if user.get("email") == identifier_clean or user.get("phone") == identifier_clean:
                found_user = user
                break

        if not found_user:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Invalid email/phone or password."
            )

        pwd_hash, _ = _hash_password(password, found_user["salt"])
        if pwd_hash != found_user["password_hash"]:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Invalid email/phone or password."
            )

        token = secrets.token_hex(24)
        self.tokens[token] = found_user["id"]
        self._sync()

        return found_user, token

    def get_user_by_token(self, token: str) -> dict:
        token_clean = token.replace("Bearer ", "").strip()
        user_id = self.tokens.get(token_clean)
        if not user_id or user_id not in self.users:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Session expired or invalid authentication token."
            )
        return self.users[user_id]

    async def resubmit_licence(self, user_id: str, file: UploadFile) -> dict:
        if user_id not in self.users:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="User account not found."
            )

        doc_filename = await self.save_licence_file(user_id, file)
        self.users[user_id]["document_filename"] = doc_filename
        self.users[user_id]["status"] = "pending"  # Re-set to pending for admin verification
        self.users[user_id]["rejection_reason"] = None
        self._sync()

        return self.users[user_id]

    def get_all_applications(self) -> List[dict]:
        return list(self.users.values())

    def approve_user(self, user_id: str) -> dict:
        if user_id not in self.users:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="User account not found."
            )
        self.users[user_id]["status"] = "approved"
        self.users[user_id]["rejection_reason"] = None
        self._sync()
        return self.users[user_id]

    def reject_user(self, user_id: str, reason: str) -> dict:
        if user_id not in self.users:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="User account not found."
            )
        self.users[user_id]["status"] = "rejected"
        self.users[user_id]["rejection_reason"] = reason
        self._sync()
        return self.users[user_id]


user_service = UserService()
