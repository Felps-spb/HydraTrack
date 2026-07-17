package com.hydratrack.utils

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore(name = "hydratrack_prefs")

class TokenManager(private val context: Context) {

    private val tokenKey = stringPreferencesKey("access_token")
    private val userIdKey = intPreferencesKey("user_id")
    private val remindersKey = booleanPreferencesKey("reminders_enabled")
    private val todayMlKey = intPreferencesKey("today_ml")
    private val goalMlKey = intPreferencesKey("goal_ml")

    @Volatile
    private var cachedToken: String? = null

    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs -> prefs[tokenKey] }

    fun getTokenSync(): String? {
        cachedToken?.let { return it }
        val token = runBlocking { tokenFlow.first() }
        cachedToken = token
        return token
    }

    suspend fun getToken(): String? = cachedToken ?: tokenFlow.first().also { cachedToken = it }

    val remindersEnabledFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[remindersKey] ?: false }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[remindersKey] = enabled }
    }

    suspend fun saveTodayProgress(todayMl: Int, goalMl: Int) {
        context.dataStore.edit { prefs ->
            prefs[todayMlKey] = todayMl
            prefs[goalMlKey] = goalMl
        }
    }

    suspend fun getTodayProgress(): Pair<Int, Int> {
        val prefs = context.dataStore.data.first()
        return (prefs[todayMlKey] ?: 0) to (prefs[goalMlKey] ?: 2000)
    }

    suspend fun saveSession(token: String, userId: Int) {
        cachedToken = token
        context.dataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[userIdKey] = userId
        }
    }

    suspend fun clear() {
        cachedToken = null
        context.dataStore.edit { prefs -> prefs.clear() }
    }
}
