package com.hydratrack.repository

import com.hydratrack.database.AppDatabase
import com.hydratrack.database.DayEntity
import com.hydratrack.database.PendingLogEntity
import com.hydratrack.database.WaterLogEntity
import com.hydratrack.model.DayHistoryDto
import com.hydratrack.model.TodayResponse
import com.hydratrack.model.WaterLogCreate
import com.hydratrack.model.WaterLogDto
import com.hydratrack.network.ApiService
import com.hydratrack.utils.ApiResult
import com.hydratrack.utils.safeApiCall
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

sealed class AddWaterOutcome {
    data class Synced(val today: TodayResponse) : AddWaterOutcome()
    data object Queued : AddWaterOutcome()
    data class Failed(val message: String) : AddWaterOutcome()
}

class WaterRepository(
    private val api: ApiService,
    private val db: AppDatabase,
) {

    suspend fun addWater(amountMl: Int, photoFile: File? = null): ApiResult<TodayResponse> {
        return if (photoFile != null) {
            safeApiCall {
                val amountPart = amountMl.toString()
                    .toRequestBody("text/plain".toMediaType())
                val photoPart = MultipartBody.Part.createFormData(
                    "photo",
                    photoFile.name,
                    photoFile.asRequestBody("image/jpeg".toMediaType()),
                )
                api.addWaterWithPhoto(amountPart, photoPart)
            }
        } else {
            safeApiCall { api.addWater(WaterLogCreate(amountMl)) }
        }
    }

    suspend fun addWaterOrQueue(amountMl: Int, photoFile: File? = null): AddWaterOutcome {
        return when (val result = addWater(amountMl, photoFile)) {
            is ApiResult.Success -> AddWaterOutcome.Synced(result.data)
            is ApiResult.Error -> {
                if (result.code == null && photoFile == null) {
                    db.pendingLogDao().insert(PendingLogEntity(amountMl = amountMl))
                    AddWaterOutcome.Queued
                } else {
                    AddWaterOutcome.Failed(result.message)
                }
            }
        }
    }

    suspend fun syncPendingLogs(): Boolean {
        val pending = db.pendingLogDao().all()
        var allSynced = true
        for (log in pending) {
            when (safeApiCall { api.addWater(WaterLogCreate(log.amountMl)) }) {
                is ApiResult.Success -> db.pendingLogDao().delete(log.id)
                is ApiResult.Error -> {
                    allSynced = false
                    break
                }
            }
        }
        return allSynced
    }

    suspend fun pendingCount(): Int = db.pendingLogDao().count()

    suspend fun getToday(): ApiResult<TodayResponse> = safeApiCall { api.waterToday() }

    suspend fun getHistory(): ApiResult<List<DayHistoryDto>> {
        val result = safeApiCall { api.waterHistory() }
        when (result) {
            is ApiResult.Success -> cacheHistory(result.data)
            is ApiResult.Error -> {
                val cached = loadCachedHistory()
                if (cached.isNotEmpty()) return ApiResult.Success(cached)
            }
        }
        return result
    }

    private suspend fun cacheHistory(days: List<DayHistoryDto>) {
        val dayEntities = days.map { DayEntity(it.date, it.totalMl, it.goalMet) }
        val logEntities = days.flatMap { day ->
            day.logs.map { log ->
                WaterLogEntity(log.id, log.amountMl, log.loggedAt, log.localDate, log.photoUrl)
            }
        }
        db.waterDao().replaceAll(dayEntities, logEntities)
    }

    private suspend fun loadCachedHistory(): List<DayHistoryDto> {
        val days = db.waterDao().allDays()
        val logs = db.waterDao().allLogs().groupBy { it.localDate }
        return days.map { day ->
            DayHistoryDto(
                date = day.date,
                totalMl = day.totalMl,
                goalMet = day.goalMet,
                logs = logs[day.date].orEmpty().map { log ->
                    WaterLogDto(log.id, log.amountMl, log.loggedAt, log.localDate, log.photoUrl)
                },
            )
        }
    }
}
