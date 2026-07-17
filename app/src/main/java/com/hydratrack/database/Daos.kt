package com.hydratrack.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface UserDao {
    @Query("SELECT * FROM cached_user LIMIT 1")
    suspend fun getUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("DELETE FROM cached_user")
    suspend fun clear()
}

@Dao
interface WaterDao {
    @Query("SELECT * FROM cached_water_logs WHERE localDate = :date ORDER BY loggedAt DESC")
    suspend fun logsForDate(date: String): List<WaterLogEntity>

    @Query("SELECT * FROM cached_water_logs ORDER BY loggedAt DESC")
    suspend fun allLogs(): List<WaterLogEntity>

    @Query("SELECT * FROM cached_days ORDER BY date DESC")
    suspend fun allDays(): List<DayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<WaterLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDays(days: List<DayEntity>)

    @Query("DELETE FROM cached_water_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM cached_days")
    suspend fun clearDays()

    @Transaction
    suspend fun replaceAll(days: List<DayEntity>, logs: List<WaterLogEntity>) {
        clearDays()
        clearLogs()
        insertDays(days)
        insertLogs(logs)
    }
}

@Dao
interface PendingLogDao {
    @Query("SELECT * FROM pending_logs ORDER BY createdAt ASC")
    suspend fun all(): List<PendingLogEntity>

    @Query("SELECT COUNT(*) FROM pending_logs")
    suspend fun count(): Int

    @Insert
    suspend fun insert(log: PendingLogEntity)

    @Query("DELETE FROM pending_logs WHERE id = :id")
    suspend fun delete(id: Int)
}
