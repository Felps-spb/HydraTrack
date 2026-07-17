import os
from datetime import date
from pathlib import Path
from uuid import uuid4

from fastapi import APIRouter, Depends, File, HTTPException, UploadFile
from sqlalchemy.orm import Session

from ..database import get_db
from ..deps import get_current_user, get_local_date
from ..models import User
from ..schemas import (
    AchievementOut,
    ChallengeOut,
    UpdateUserRequest,
    UserOut,
    UserStats,
)
from ..services import user_achievements, user_challenges, user_stats

router = APIRouter(prefix="/users", tags=["users"])

PHOTOS_DIR = Path(os.getenv("PHOTOS_DIR", "photos"))
PHOTOS_DIR.mkdir(parents=True, exist_ok=True)

MAX_PHOTO_BYTES = 10 * 1024 * 1024
ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp"}


@router.get("/me", response_model=UserOut)
def me(current_user: User = Depends(get_current_user)):
    return current_user


@router.patch("/me", response_model=UserOut)
def update_me(
    payload: UpdateUserRequest,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    if payload.name is not None:
        current_user.name = payload.name.strip()
    if payload.daily_goal_ml is not None:
        current_user.daily_goal_ml = payload.daily_goal_ml
    if payload.avatar_color is not None:
        current_user.avatar_color = payload.avatar_color
    db.commit()
    db.refresh(current_user)
    return current_user


@router.get("/me/stats", response_model=UserStats)
def my_stats(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    return user_stats(db, current_user, today)


@router.get("/me/achievements", response_model=list[AchievementOut])
def my_achievements(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    return user_achievements(db, current_user, today)


@router.get("/me/challenges", response_model=list[ChallengeOut])
def my_challenges(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    return user_challenges(db, current_user, today)


@router.post("/me/avatar", response_model=UserOut)
async def upload_avatar(
    photo: UploadFile = File(...),
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    content = await photo.read()
    if len(content) > MAX_PHOTO_BYTES:
        raise HTTPException(status_code=413, detail="Foto muito grande (máximo 10 MB)")

    ext = os.path.splitext(photo.filename or "")[1].lower()
    if ext not in ALLOWED_EXTENSIONS:
        ext = ".jpg"
    filename = f"avatar_{uuid4().hex}{ext}"
    (PHOTOS_DIR / filename).write_bytes(content)

    if current_user.avatar_path:
        old = PHOTOS_DIR / current_user.avatar_path
        if old.exists():
            old.unlink()

    current_user.avatar_path = filename
    db.commit()
    db.refresh(current_user)
    return current_user
