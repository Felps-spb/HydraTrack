package com.hydratrack.network

import com.hydratrack.model.AchievementDto
import com.hydratrack.model.ChallengeDto
import com.hydratrack.model.CommentCreate
import com.hydratrack.model.CommentDto
import com.hydratrack.model.DayHistoryDto
import com.hydratrack.model.FeedEntryDto
import com.hydratrack.model.GroupCreate
import com.hydratrack.model.GroupDto
import com.hydratrack.model.GroupJoin
import com.hydratrack.model.LikeResponse
import com.hydratrack.model.LoginRequest
import com.hydratrack.model.RankingEntryDto
import com.hydratrack.model.RegisterRequest
import com.hydratrack.model.TodayResponse
import com.hydratrack.model.TokenResponse
import com.hydratrack.model.UpdateUserRequest
import com.hydratrack.model.UserDto
import com.hydratrack.model.UserStats
import com.hydratrack.model.WaterLogCreate
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): TokenResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @GET("users/me")
    suspend fun me(): UserDto

    @PATCH("users/me")
    suspend fun updateMe(@Body body: UpdateUserRequest): UserDto

    @GET("users/me/stats")
    suspend fun myStats(): UserStats

    @GET("users/me/achievements")
    suspend fun myAchievements(): List<AchievementDto>

    @GET("users/me/challenges")
    suspend fun myChallenges(): List<ChallengeDto>

    @Multipart
    @POST("users/me/avatar")
    suspend fun uploadAvatar(@Part photo: MultipartBody.Part): UserDto

    @POST("water")
    suspend fun addWater(@Body body: WaterLogCreate): TodayResponse

    @Multipart
    @POST("water/photo")
    suspend fun addWaterWithPhoto(
        @Part("amount_ml") amountMl: RequestBody,
        @Part photo: MultipartBody.Part,
    ): TodayResponse

    @GET("water/today")
    suspend fun waterToday(): TodayResponse

    @GET("water/history")
    suspend fun waterHistory(@Query("limit_days") limitDays: Int = 30): List<DayHistoryDto>

    @POST("water/{logId}/like")
    suspend fun toggleLike(@Path("logId") logId: Int): LikeResponse

    @GET("water/{logId}/comments")
    suspend fun comments(@Path("logId") logId: Int): List<CommentDto>

    @POST("water/{logId}/comments")
    suspend fun addComment(
        @Path("logId") logId: Int,
        @Body body: CommentCreate,
    ): CommentDto

    @POST("groups")
    suspend fun createGroup(@Body body: GroupCreate): GroupDto

    @POST("groups/join")
    suspend fun joinGroup(@Body body: GroupJoin): GroupDto

    @GET("groups")
    suspend fun myGroups(): List<GroupDto>

    @GET("groups/feed")
    suspend fun myFeed(@Query("limit") limit: Int = 20): List<FeedEntryDto>

    @GET("groups/{id}")
    suspend fun groupDetail(@Path("id") groupId: Int): GroupDto

    @GET("groups/{id}/ranking")
    suspend fun groupRanking(
        @Path("id") groupId: Int,
        @Query("period") period: String,
    ): List<RankingEntryDto>

    @GET("groups/{id}/feed")
    suspend fun groupFeed(
        @Path("id") groupId: Int,
        @Query("limit") limit: Int = 20,
    ): List<FeedEntryDto>
}
