import os
from datetime import date
from pathlib import Path
from uuid import uuid4

from fastapi import APIRouter, Depends, File, Form, HTTPException, UploadFile
from sqlalchemy import func
from sqlalchemy.orm import Session

from ..database import get_db
from ..deps import get_current_user, get_local_date
from ..models import FeedComment, FeedLike, User, WaterLog
from ..schemas import (
    CommentCreate,
    CommentOut,
    DayHistory,
    LikeResponse,
    TodayResponse,
    UserOut,
    WaterLogCreate,
    WaterLogOut,
)

router = APIRouter(prefix="/water", tags=["water"])

PHOTOS_DIR = Path(os.getenv("PHOTOS_DIR", "photos"))
PHOTOS_DIR.mkdir(parents=True, exist_ok=True)

MAX_PHOTO_BYTES = 10 * 1024 * 1024
ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp"}


@router.post("", response_model=TodayResponse, status_code=201)
def add_water(
    payload: WaterLogCreate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    log = WaterLog(
        user_id=current_user.id,
        amount_ml=payload.amount_ml,
        local_date=today,
    )
    db.add(log)
    db.commit()
    return _today_response(db, current_user, today)


@router.post("/photo", response_model=TodayResponse, status_code=201)
async def add_water_with_photo(
    amount_ml: int = Form(ge=1, le=5000),
    photo: UploadFile = File(...),
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    content = await photo.read()
    if len(content) > MAX_PHOTO_BYTES:
        raise HTTPException(status_code=413, detail="Foto muito grande (máximo 10 MB)")

    ext = os.path.splitext(photo.filename or "")[1].lower()
    if ext not in ALLOWED_EXTENSIONS:
        ext = ".jpg"
    filename = f"{uuid4().hex}{ext}"
    (PHOTOS_DIR / filename).write_bytes(content)

    log = WaterLog(
        user_id=current_user.id,
        amount_ml=amount_ml,
        local_date=today,
        photo_path=filename,
    )
    db.add(log)
    db.commit()
    return _today_response(db, current_user, today)


@router.get("/today", response_model=TodayResponse)
def today_logs(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    return _today_response(db, current_user, today)


@router.get("/history", response_model=list[DayHistory])
def history(
    limit_days: int = 30,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    logs = (
        db.query(WaterLog)
        .filter(WaterLog.user_id == current_user.id)
        .order_by(WaterLog.local_date.desc(), WaterLog.logged_at.desc())
        .all()
    )
    days: dict[date, list[WaterLog]] = {}
    for log in logs:
        days.setdefault(log.local_date, []).append(log)

    result = []
    for day, day_logs in list(days.items())[:limit_days]:
        total = sum(log.amount_ml for log in day_logs)
        result.append(
            DayHistory(
                date=day,
                total_ml=total,
                goal_met=total >= current_user.daily_goal_ml,
                logs=[WaterLogOut.model_validate(log) for log in day_logs],
            )
        )
    return result


@router.post("/{log_id}/like", response_model=LikeResponse)
def toggle_like(
    log_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    log = db.get(WaterLog, log_id)
    if log is None:
        raise HTTPException(status_code=404, detail="Registro não encontrado")

    existing = (
        db.query(FeedLike)
        .filter(FeedLike.water_log_id == log_id, FeedLike.user_id == current_user.id)
        .first()
    )
    if existing:
        db.delete(existing)
        liked = False
    else:
        db.add(FeedLike(water_log_id=log_id, user_id=current_user.id))
        liked = True
    db.commit()

    count = (
        db.query(func.count(FeedLike.id))
        .filter(FeedLike.water_log_id == log_id)
        .scalar()
        or 0
    )
    return LikeResponse(liked=liked, like_count=int(count))


@router.get("/{log_id}/comments", response_model=list[CommentOut])
def list_comments(
    log_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    if db.get(WaterLog, log_id) is None:
        raise HTTPException(status_code=404, detail="Registro não encontrado")

    comments = (
        db.query(FeedComment)
        .filter(FeedComment.water_log_id == log_id)
        .order_by(FeedComment.created_at.asc())
        .all()
    )
    return [
        CommentOut(
            id=comment.id,
            user=UserOut.model_validate(comment.user),
            text=comment.text,
            created_at=comment.created_at,
        )
        for comment in comments
    ]


@router.post("/{log_id}/comments", response_model=CommentOut, status_code=201)
def add_comment(
    log_id: int,
    payload: CommentCreate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    if db.get(WaterLog, log_id) is None:
        raise HTTPException(status_code=404, detail="Registro não encontrado")

    comment = FeedComment(
        water_log_id=log_id,
        user_id=current_user.id,
        text=payload.text.strip(),
    )
    db.add(comment)
    db.commit()
    db.refresh(comment)
    return CommentOut(
        id=comment.id,
        user=UserOut.model_validate(current_user),
        text=comment.text,
        created_at=comment.created_at,
    )


def _today_response(db: Session, user: User, today: date) -> TodayResponse:
    logs = (
        db.query(WaterLog)
        .filter(WaterLog.user_id == user.id, WaterLog.local_date == today)
        .order_by(WaterLog.logged_at.desc())
        .all()
    )
    total = (
        db.query(func.coalesce(func.sum(WaterLog.amount_ml), 0))
        .filter(WaterLog.user_id == user.id, WaterLog.local_date == today)
        .scalar()
    )
    return TodayResponse(
        total_ml=int(total),
        goal_ml=user.daily_goal_ml,
        logs=[WaterLogOut.model_validate(log) for log in logs],
    )
