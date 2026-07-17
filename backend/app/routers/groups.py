import random
import string
from datetime import date, timedelta

from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy import func
from sqlalchemy.orm import Session

from ..database import get_db
from ..deps import get_current_user, get_local_date
from ..models import Group, GroupMember, User, WaterLog
from ..schemas import (
    FeedEntry,
    GroupCreate,
    GroupJoin,
    GroupOut,
    RankingEntry,
    UserOut,
)
from ..services import (
    compute_streak,
    day_totals,
    feed_social_counts,
    member_period_stats,
    period_range,
)

router = APIRouter(prefix="/groups", tags=["groups"])


def _generate_code(db: Session) -> str:
    alphabet = string.ascii_uppercase + string.digits
    while True:
        code = "".join(random.choices(alphabet, k=6))
        if not db.query(Group).filter(Group.code == code).first():
            return code


def _group_out(db: Session, group: Group, today: date) -> GroupOut:
    member_count = (
        db.query(func.count(GroupMember.id))
        .filter(GroupMember.group_id == group.id)
        .scalar()
        or 0
    )
    days_left = max(0, (group.end_date - today).days)
    return GroupOut(
        id=group.id,
        name=group.name,
        code=group.code,
        owner_id=group.owner_id,
        daily_goal_ml=group.daily_goal_ml,
        start_date=group.start_date,
        end_date=group.end_date,
        days_left=days_left,
        member_count=member_count,
    )


def _require_membership(db: Session, group_id: int, user_id: int) -> Group:
    group = db.get(Group, group_id)
    if group is None:
        raise HTTPException(status_code=404, detail="Grupo não encontrado")
    member = (
        db.query(GroupMember)
        .filter(GroupMember.group_id == group_id, GroupMember.user_id == user_id)
        .first()
    )
    if member is None:
        raise HTTPException(status_code=403, detail="Você não participa deste grupo")
    return group


@router.post("", response_model=GroupOut, status_code=201)
def create_group(
    payload: GroupCreate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    group = Group(
        name=payload.name.strip(),
        code=_generate_code(db),
        owner_id=current_user.id,
        daily_goal_ml=payload.daily_goal_ml,
        start_date=today,
        end_date=today + timedelta(days=payload.duration_days),
    )
    db.add(group)
    db.flush()
    db.add(GroupMember(group_id=group.id, user_id=current_user.id))
    db.commit()
    db.refresh(group)
    return _group_out(db, group, today)


@router.post("/join", response_model=GroupOut)
def join_group(
    payload: GroupJoin,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    group = db.query(Group).filter(Group.code == payload.code.upper().strip()).first()
    if group is None:
        raise HTTPException(status_code=404, detail="Código de grupo inválido")
    existing = (
        db.query(GroupMember)
        .filter(GroupMember.group_id == group.id, GroupMember.user_id == current_user.id)
        .first()
    )
    if existing:
        return _group_out(db, group, today)
    db.add(GroupMember(group_id=group.id, user_id=current_user.id))
    db.commit()
    return _group_out(db, group, today)


@router.get("", response_model=list[GroupOut])
def my_groups(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    groups = (
        db.query(Group)
        .join(GroupMember, GroupMember.group_id == Group.id)
        .filter(GroupMember.user_id == current_user.id)
        .order_by(Group.created_at.desc())
        .all()
    )
    return [_group_out(db, group, today) for group in groups]


@router.get("/feed", response_model=list[FeedEntry])
def my_feed(
    limit: int = 20,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    group_ids = [
        row[0]
        for row in db.query(GroupMember.group_id)
        .filter(GroupMember.user_id == current_user.id)
        .all()
    ]
    if not group_ids:
        return []

    member_ids = {
        row[0]
        for row in db.query(GroupMember.user_id)
        .filter(GroupMember.group_id.in_(group_ids))
        .all()
    }

    logs = (
        db.query(WaterLog)
        .filter(WaterLog.user_id.in_(member_ids))
        .order_by(WaterLog.logged_at.desc())
        .limit(limit)
        .all()
    )

    cache: dict[int, dict] = {}
    like_counts, my_likes, comment_counts = feed_social_counts(
        db, [log.id for log in logs], current_user.id
    )
    result = []
    for log in logs:
        user = log.user
        if user.id not in cache:
            totals = day_totals(db, user.id)
            cache[user.id] = {
                "today": totals.get(today, 0),
                "streak": compute_streak(totals, user.daily_goal_ml, today),
            }
        result.append(
            FeedEntry(
                log_id=log.id,
                user=UserOut.model_validate(user),
                amount_ml=log.amount_ml,
                total_today_ml=cache[user.id]["today"],
                streak=cache[user.id]["streak"],
                logged_at=log.logged_at,
                photo_url=log.photo_url,
                like_count=like_counts.get(log.id, 0),
                liked_by_me=log.id in my_likes,
                comment_count=comment_counts.get(log.id, 0),
            )
        )
    return result


@router.get("/{group_id}", response_model=GroupOut)
def group_detail(
    group_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    group = _require_membership(db, group_id, current_user.id)
    return _group_out(db, group, today)


@router.get("/{group_id}/ranking", response_model=list[RankingEntry])
def group_ranking(
    group_id: int,
    period: str = "daily",
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    group = _require_membership(db, group_id, current_user.id)
    start, end = period_range(period, today)

    members = (
        db.query(User)
        .join(GroupMember, GroupMember.user_id == User.id)
        .filter(GroupMember.group_id == group.id)
        .all()
    )

    entries = []
    for member in members:
        stats = member_period_stats(db, member, group.daily_goal_ml, start, end, today)
        entries.append((member, stats))

    entries.sort(key=lambda item: (-item[1]["points"], -item[1]["total_ml"]))

    return [
        RankingEntry(
            position=index + 1,
            user=UserOut.model_validate(member),
            total_ml=stats["total_ml"],
            points=stats["points"],
            streak=stats["streak"],
        )
        for index, (member, stats) in enumerate(entries)
    ]


@router.get("/{group_id}/feed", response_model=list[FeedEntry])
def group_feed(
    group_id: int,
    limit: int = 20,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
    today: date = Depends(get_local_date),
):
    group = _require_membership(db, group_id, current_user.id)

    logs = (
        db.query(WaterLog)
        .join(GroupMember, GroupMember.user_id == WaterLog.user_id)
        .filter(GroupMember.group_id == group.id)
        .order_by(WaterLog.logged_at.desc())
        .limit(limit)
        .all()
    )

    cache: dict[int, dict] = {}
    like_counts, my_likes, comment_counts = feed_social_counts(
        db, [log.id for log in logs], current_user.id
    )
    result = []
    for log in logs:
        user = log.user
        if user.id not in cache:
            totals = day_totals(db, user.id)
            cache[user.id] = {
                "today": totals.get(today, 0),
                "streak": compute_streak(totals, group.daily_goal_ml, today),
            }
        result.append(
            FeedEntry(
                log_id=log.id,
                user=UserOut.model_validate(user),
                amount_ml=log.amount_ml,
                total_today_ml=cache[user.id]["today"],
                streak=cache[user.id]["streak"],
                logged_at=log.logged_at,
                photo_url=log.photo_url,
                like_count=like_counts.get(log.id, 0),
                liked_by_me=log.id in my_likes,
                comment_count=comment_counts.get(log.id, 0),
            )
        )
    return result
