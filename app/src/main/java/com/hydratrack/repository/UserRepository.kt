package com.hydratrack.repository

import com.hydratrack.database.AppDatabase
import com.hydratrack.database.UserEntity
import com.hydratrack.model.AchievementDto
import com.hydratrack.model.ChallengeDto
import com.hydratrack.model.UpdateUserRequest
import com.hydratrack.model.UserDto
import com.hydratrack.model.UserStats
import com.hydratrack.network.ApiService
import com.hydratrack.utils.ApiResult
import com.hydratrack.utils.safeApiCall
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class UserRepository(
    private val api: ApiService,
    private val db: AppDatabase,
) {

    suspend fun getMe(): ApiResult<UserDto> {
        val result = safeApiCall { api.me() }
        when (result) {
            is ApiResult.Success -> cacheUser(result.data)
            is ApiResult.Error -> {
                db.userDao().getUser()?.let { cached ->
                    return ApiResult.Success(
                        UserDto(
                            id = cached.id,
                            name = cached.name,
                            username = cached.username,
                            email = cached.email,
                            dailyGoalMl = cached.dailyGoalMl,
                            avatarColor = cached.avatarColor,
                        )
                    )
                }
            }
        }
        return result
    }

    suspend fun updateMe(request: UpdateUserRequest): ApiResult<UserDto> {
        val result = safeApiCall { api.updateMe(request) }
        if (result is ApiResult.Success) cacheUser(result.data)
        return result
    }

    suspend fun getStats(): ApiResult<UserStats> = safeApiCall { api.myStats() }

    suspend fun getAchievements(): ApiResult<List<AchievementDto>> =
        safeApiCall { api.myAchievements() }

    suspend fun getChallenges(): ApiResult<List<ChallengeDto>> =
        safeApiCall { api.myChallenges() }

    suspend fun uploadAvatar(file: File): ApiResult<UserDto> {
        val result = safeApiCall {
            val part = MultipartBody.Part.createFormData(
                "photo",
                file.name,
                file.asRequestBody("image/jpeg".toMediaType()),
            )
            api.uploadAvatar(part)
        }
        if (result is ApiResult.Success) cacheUser(result.data)
        return result
    }

    private suspend fun cacheUser(user: UserDto) {
        db.userDao().upsert(
            UserEntity(
                id = user.id,
                name = user.name,
                username = user.username,
                email = user.email,
                dailyGoalMl = user.dailyGoalMl,
                avatarColor = user.avatarColor,
            )
        )
    }
}
