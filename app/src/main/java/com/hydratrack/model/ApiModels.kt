package com.hydratrack.model

data class UserDto(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val dailyGoalMl: Int,
    val avatarColor: String,
    val avatarUrl: String? = null,
)

data class TokenResponse(
    val accessToken: String,
    val tokenType: String,
    val user: UserDto,
)

data class RegisterRequest(
    val name: String,
    val username: String,
    val email: String,
    val password: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class UpdateUserRequest(
    val name: String? = null,
    val dailyGoalMl: Int? = null,
    val avatarColor: String? = null,
)

data class UserStats(
    val todayMl: Int,
    val dailyGoalMl: Int,
    val streak: Int,
    val totalMl: Int,
    val daysGoalMet: Int,
)

data class AchievementDto(
    val code: String,
    val title: String,
    val description: String,
    val emoji: String,
    val unlocked: Boolean,
)

data class WaterLogCreate(
    val amountMl: Int,
)

data class WaterLogDto(
    val id: Int,
    val amountMl: Int,
    val loggedAt: String,
    val localDate: String,
    val photoUrl: String? = null,
)

data class TodayResponse(
    val totalMl: Int,
    val goalMl: Int,
    val logs: List<WaterLogDto>,
)

data class DayHistoryDto(
    val date: String,
    val totalMl: Int,
    val goalMet: Boolean,
    val logs: List<WaterLogDto>,
)

data class GroupCreate(
    val name: String,
    val dailyGoalMl: Int,
    val durationDays: Int,
)

data class GroupJoin(
    val code: String,
)

data class GroupDto(
    val id: Int,
    val name: String,
    val code: String,
    val ownerId: Int,
    val dailyGoalMl: Int,
    val startDate: String,
    val endDate: String,
    val daysLeft: Int,
    val memberCount: Int,
)

data class RankingEntryDto(
    val position: Int,
    val user: UserDto,
    val totalMl: Int,
    val points: Int,
    val streak: Int,
)

data class FeedEntryDto(
    val logId: Int,
    val user: UserDto,
    val amountMl: Int,
    val totalTodayMl: Int,
    val streak: Int,
    val loggedAt: String,
    val photoUrl: String? = null,
    val likeCount: Int = 0,
    val likedByMe: Boolean = false,
    val commentCount: Int = 0,
)

data class LikeResponse(
    val liked: Boolean,
    val likeCount: Int,
)

data class CommentCreate(
    val text: String,
)

data class CommentDto(
    val id: Int,
    val user: UserDto,
    val text: String,
    val createdAt: String,
)

data class ChallengeDto(
    val code: String,
    val title: String,
    val description: String,
    val emoji: String,
    val target: Int,
    val progress: Int,
    val unit: String,
    val completed: Boolean,
)
