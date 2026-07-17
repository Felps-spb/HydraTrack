from datetime import date, timedelta

from sqlalchemy import func
from sqlalchemy.orm import Session

from .models import FeedComment, FeedLike, User, WaterLog
from .schemas import AchievementOut, ChallengeOut

ACHIEVEMENTS = [
    ("first_glass", "Primeiro copo", "Registre seu primeiro copo de água", "💧"),
    ("streak_7", "Em chamas", "Mantenha uma sequência de 7 dias", "🔥"),
    ("streak_30", "Imparável", "Mantenha uma sequência de 30 dias", "🏆"),
    ("liters_100", "Oceano", "Consuma 100 litros no total", "🌊"),
    ("goal_10", "Disciplinado", "Bata sua meta diária 10 vezes", "✅"),
    ("logs_100", "Constante", "Faça 100 registros de água", "📈"),
]


def day_totals(db: Session, user_id: int) -> dict[date, int]:
    rows = (
        db.query(WaterLog.local_date, func.sum(WaterLog.amount_ml))
        .filter(WaterLog.user_id == user_id)
        .group_by(WaterLog.local_date)
        .all()
    )
    return {row[0]: int(row[1]) for row in rows}


def compute_streak(totals: dict[date, int], goal_ml: int, today: date) -> int:
    streak = 0
    day = today
    if totals.get(day, 0) < goal_ml:
        day = day - timedelta(days=1)
    while totals.get(day, 0) >= goal_ml:
        streak += 1
        day = day - timedelta(days=1)
    return streak


def user_stats(db: Session, user: User, today: date) -> dict:
    totals = day_totals(db, user.id)
    total_ml = sum(totals.values())
    days_goal_met = sum(1 for value in totals.values() if value >= user.daily_goal_ml)
    return {
        "today_ml": totals.get(today, 0),
        "daily_goal_ml": user.daily_goal_ml,
        "streak": compute_streak(totals, user.daily_goal_ml, today),
        "total_ml": total_ml,
        "days_goal_met": days_goal_met,
    }


def user_achievements(db: Session, user: User, today: date) -> list[AchievementOut]:
    totals = day_totals(db, user.id)
    total_ml = sum(totals.values())
    streak = compute_streak(totals, user.daily_goal_ml, today)
    days_goal_met = sum(1 for value in totals.values() if value >= user.daily_goal_ml)
    log_count = db.query(func.count(WaterLog.id)).filter(WaterLog.user_id == user.id).scalar() or 0

    unlocked = {
        "first_glass": log_count >= 1,
        "streak_7": streak >= 7,
        "streak_30": streak >= 30,
        "liters_100": total_ml >= 100_000,
        "goal_10": days_goal_met >= 10,
        "logs_100": log_count >= 100,
    }
    return [
        AchievementOut(
            code=code,
            title=title,
            description=description,
            emoji=emoji,
            unlocked=unlocked[code],
        )
        for code, title, description, emoji in ACHIEVEMENTS
    ]


def period_range(period: str, today: date) -> tuple[date, date]:
    if period == "daily":
        return today, today
    if period == "weekly":
        start = today - timedelta(days=today.weekday())
        return start, today
    if period == "monthly":
        return today.replace(day=1), today
    return today, today


def member_period_stats(
    db: Session,
    user: User,
    goal_ml: int,
    start: date,
    end: date,
    today: date,
) -> dict:
    rows = (
        db.query(WaterLog.local_date, func.sum(WaterLog.amount_ml), func.count(WaterLog.id))
        .filter(
            WaterLog.user_id == user.id,
            WaterLog.local_date >= start,
            WaterLog.local_date <= end,
        )
        .group_by(WaterLog.local_date)
        .all()
    )
    total_ml = sum(int(row[1]) for row in rows)
    log_count = sum(int(row[2]) for row in rows)
    days_goal_met = sum(1 for row in rows if int(row[1]) >= goal_ml)

    all_totals = day_totals(db, user.id)
    streak = compute_streak(all_totals, goal_ml, today)

    points = log_count * 20 + days_goal_met * 100 + streak * 50
    return {
        "total_ml": total_ml,
        "points": points,
        "streak": streak,
    }


def feed_social_counts(
    db: Session,
    log_ids: list[int],
    current_user_id: int,
) -> tuple[dict[int, int], set[int], dict[int, int]]:
    if not log_ids:
        return {}, set(), {}

    like_counts = {
        row[0]: int(row[1])
        for row in db.query(FeedLike.water_log_id, func.count(FeedLike.id))
        .filter(FeedLike.water_log_id.in_(log_ids))
        .group_by(FeedLike.water_log_id)
        .all()
    }
    my_likes = {
        row[0]
        for row in db.query(FeedLike.water_log_id)
        .filter(
            FeedLike.water_log_id.in_(log_ids),
            FeedLike.user_id == current_user_id,
        )
        .all()
    }
    comment_counts = {
        row[0]: int(row[1])
        for row in db.query(FeedComment.water_log_id, func.count(FeedComment.id))
        .filter(FeedComment.water_log_id.in_(log_ids))
        .group_by(FeedComment.water_log_id)
        .all()
    }
    return like_counts, my_likes, comment_counts


def user_challenges(db: Session, user: User, today: date) -> list[ChallengeOut]:
    totals = day_totals(db, user.id)
    streak = compute_streak(totals, user.daily_goal_ml, today)

    month_start = today.replace(day=1)
    month_total = sum(value for day, value in totals.items() if day >= month_start)

    week_start = today - timedelta(days=today.weekday())
    week_log_count = (
        db.query(func.count(WaterLog.id))
        .filter(WaterLog.user_id == user.id, WaterLog.local_date >= week_start)
        .scalar()
        or 0
    )
    week_days_met = sum(
        1
        for day, value in totals.items()
        if day >= week_start and value >= user.daily_goal_ml
    )

    definitions = [
        ChallengeOut(
            code="week_perfect",
            title="Semana Perfeita",
            description="Bata sua meta todos os dias desta semana",
            emoji="✅",
            target=7,
            progress=min(week_days_met, 7),
            unit="dias",
            completed=week_days_met >= 7,
        ),
        ChallengeOut(
            code="streak_7",
            title="Pegando Fogo",
            description="Mantenha uma sequência de 7 dias",
            emoji="🔥",
            target=7,
            progress=min(streak, 7),
            unit="dias",
            completed=streak >= 7,
        ),
        ChallengeOut(
            code="month_50l",
            title="Oceano do Mês",
            description="Beba 50 litros neste mês",
            emoji="🌊",
            target=50,
            progress=min(month_total // 1000, 50),
            unit="litros",
            completed=month_total >= 50_000,
        ),
        ChallengeOut(
            code="week_logs_20",
            title="Constância",
            description="Faça 20 registros nesta semana",
            emoji="📈",
            target=20,
            progress=min(int(week_log_count), 20),
            unit="registros",
            completed=week_log_count >= 20,
        ),
        ChallengeOut(
            code="streak_30",
            title="Lenda da Hidratação",
            description="Mantenha 30 dias seguidos batendo a meta",
            emoji="👑",
            target=30,
            progress=min(streak, 30),
            unit="dias",
            completed=streak >= 30,
        ),
    ]
    return definitions
