from datetime import date, datetime

from pydantic import BaseModel, ConfigDict, EmailStr, Field


class RegisterRequest(BaseModel):
    name: str = Field(min_length=1, max_length=100)
    username: str = Field(min_length=3, max_length=50, pattern=r"^[a-zA-Z0-9_.]+$")
    email: EmailStr
    password: str = Field(min_length=6, max_length=128)


class LoginRequest(BaseModel):
    email: EmailStr
    password: str


class UserOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    username: str
    email: str
    daily_goal_ml: int
    avatar_color: str
    avatar_url: str | None = None


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    user: UserOut


class UpdateUserRequest(BaseModel):
    name: str | None = Field(default=None, min_length=1, max_length=100)
    daily_goal_ml: int | None = Field(default=None, ge=500, le=10000)
    avatar_color: str | None = Field(default=None, max_length=9)


class UserStats(BaseModel):
    today_ml: int
    daily_goal_ml: int
    streak: int
    total_ml: int
    days_goal_met: int


class AchievementOut(BaseModel):
    code: str
    title: str
    description: str
    emoji: str
    unlocked: bool


class WaterLogCreate(BaseModel):
    amount_ml: int = Field(ge=1, le=5000)


class WaterLogOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    amount_ml: int
    logged_at: datetime
    local_date: date
    photo_url: str | None = None


class TodayResponse(BaseModel):
    total_ml: int
    goal_ml: int
    logs: list[WaterLogOut]


class DayHistory(BaseModel):
    date: date
    total_ml: int
    goal_met: bool
    logs: list[WaterLogOut]


class GroupCreate(BaseModel):
    name: str = Field(min_length=1, max_length=100)
    daily_goal_ml: int = Field(default=2000, ge=500, le=10000)
    duration_days: int = Field(default=30, ge=1, le=365)


class GroupJoin(BaseModel):
    code: str = Field(min_length=4, max_length=8)


class GroupOut(BaseModel):
    id: int
    name: str
    code: str
    owner_id: int
    daily_goal_ml: int
    start_date: date
    end_date: date
    days_left: int
    member_count: int


class RankingEntry(BaseModel):
    position: int
    user: UserOut
    total_ml: int
    points: int
    streak: int


class FeedEntry(BaseModel):
    log_id: int
    user: UserOut
    amount_ml: int
    total_today_ml: int
    streak: int
    logged_at: datetime
    photo_url: str | None = None
    like_count: int = 0
    liked_by_me: bool = False
    comment_count: int = 0


class LikeResponse(BaseModel):
    liked: bool
    like_count: int


class CommentCreate(BaseModel):
    text: str = Field(min_length=1, max_length=300)


class CommentOut(BaseModel):
    id: int
    user: UserOut
    text: str
    created_at: datetime


class ChallengeOut(BaseModel):
    code: str
    title: str
    description: str
    emoji: str
    target: int
    progress: int
    unit: str
    completed: bool
