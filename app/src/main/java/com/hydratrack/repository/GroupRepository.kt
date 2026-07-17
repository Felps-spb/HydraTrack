package com.hydratrack.repository

import com.hydratrack.model.CommentCreate
import com.hydratrack.model.CommentDto
import com.hydratrack.model.FeedEntryDto
import com.hydratrack.model.GroupCreate
import com.hydratrack.model.GroupDto
import com.hydratrack.model.GroupJoin
import com.hydratrack.model.LikeResponse
import com.hydratrack.model.RankingEntryDto
import com.hydratrack.network.ApiService
import com.hydratrack.utils.ApiResult
import com.hydratrack.utils.safeApiCall

class GroupRepository(private val api: ApiService) {

    suspend fun myGroups(): ApiResult<List<GroupDto>> = safeApiCall { api.myGroups() }

    suspend fun groupDetail(groupId: Int): ApiResult<GroupDto> =
        safeApiCall { api.groupDetail(groupId) }

    suspend fun createGroup(name: String, dailyGoalMl: Int, durationDays: Int): ApiResult<GroupDto> =
        safeApiCall { api.createGroup(GroupCreate(name.trim(), dailyGoalMl, durationDays)) }

    suspend fun joinGroup(code: String): ApiResult<GroupDto> =
        safeApiCall { api.joinGroup(GroupJoin(code.trim().uppercase())) }

    suspend fun ranking(groupId: Int, period: String): ApiResult<List<RankingEntryDto>> =
        safeApiCall { api.groupRanking(groupId, period) }

    suspend fun feed(groupId: Int): ApiResult<List<FeedEntryDto>> =
        safeApiCall { api.groupFeed(groupId) }

    suspend fun myFeed(): ApiResult<List<FeedEntryDto>> =
        safeApiCall { api.myFeed() }

    suspend fun toggleLike(logId: Int): ApiResult<LikeResponse> =
        safeApiCall { api.toggleLike(logId) }

    suspend fun comments(logId: Int): ApiResult<List<CommentDto>> =
        safeApiCall { api.comments(logId) }

    suspend fun addComment(logId: Int, text: String): ApiResult<CommentDto> =
        safeApiCall { api.addComment(logId, CommentCreate(text.trim())) }
}
