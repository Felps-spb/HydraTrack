package com.hydratrack.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_user")
data class UserEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val dailyGoalMl: Int,
    val avatarColor: String,
)

@Entity(tableName = "cached_water_logs")
data class WaterLogEntity(
    @PrimaryKey val id: Int,
    val amountMl: Int,
    val loggedAt: String,
    val localDate: String,
    val photoUrl: String? = null,
)

@Entity(tableName = "cached_days")
data class DayEntity(
    @PrimaryKey val date: String,
    val totalMl: Int,
    val goalMet: Boolean,
)

@Entity(tableName = "pending_logs")
data class PendingLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amountMl: Int,
    val createdAt: Long = System.currentTimeMillis(),
)
