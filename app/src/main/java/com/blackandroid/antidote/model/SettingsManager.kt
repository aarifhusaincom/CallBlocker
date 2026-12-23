package com.blackandroid.antidote.model

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class BlockedCallRecord(
    val phoneNumber: String,
    val timestamp: Long,
    val count: Int
)

class SettingsManager(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val ANTIDOTE_SERVICE_KEY = booleanPreferencesKey("antidote_service_enabled")
        val BLOCK_UNKNOWN_KEY = booleanPreferencesKey("block_unknown")
        val BLOCK_SAVED_SERIES_KEY = booleanPreferencesKey("block_saved_series")
        val SHOW_IN_LOGS_KEY = booleanPreferencesKey("show_in_logs")
        val HANGUP_CALL_KEY = booleanPreferencesKey("hangup_call")
        val BLOCKED_COUNT_KEY = intPreferencesKey("blocked_count")
        val BLOCKED_LOGS_KEY = stringPreferencesKey("blocked_logs")
        val SAVED_SERIES_LIST_KEY = stringSetPreferencesKey("saved_series_list")
    }

    val antidoteServiceFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[ANTIDOTE_SERVICE_KEY] ?: true // Default true
    }

    val blockUnknownFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[BLOCK_UNKNOWN_KEY] ?: true
    }

    val blockSavedSeriesFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[BLOCK_SAVED_SERIES_KEY] ?: true
    }

    val showInLogsFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[SHOW_IN_LOGS_KEY] ?: true
    }

    val hangupCallFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[HANGUP_CALL_KEY] ?: true
    }

    val savedSeriesListFlow: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[SAVED_SERIES_LIST_KEY] ?: emptySet()
    }

    val blockedCountFlow: Flow<Int> = dataStore.data.map { preferences ->
        preferences[BLOCKED_COUNT_KEY] ?: 0
    }

    val blockedLogsFlow: Flow<List<BlockedCallRecord>> = dataStore.data.map { preferences ->
        val raw = preferences[BLOCKED_LOGS_KEY] ?: ""
        if (raw.isBlank()) emptyList()
        else {
            raw.split("|||").mapNotNull { entry ->
                val parts = entry.split(":::")
                if (parts.size >= 3) {
                    BlockedCallRecord(
                        phoneNumber = parts[0],
                        timestamp = parts[1].toLongOrNull() ?: System.currentTimeMillis(),
                        count = parts[2].toIntOrNull() ?: 1
                    )
                } else null
            }.sortedByDescending { it.timestamp }
        }
    }

    suspend fun setAntidoteService(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[ANTIDOTE_SERVICE_KEY] = value
        }
    }

    suspend fun setBlockUnknown(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[BLOCK_UNKNOWN_KEY] = value
        }
    }

    suspend fun setBlockSavedSeries(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[BLOCK_SAVED_SERIES_KEY] = value
        }
    }

    suspend fun setShowInLogs(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_IN_LOGS_KEY] = value
        }
    }

    suspend fun setHangupCall(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[HANGUP_CALL_KEY] = value
        }
    }

    suspend fun addSeries(series: String) {
        dataStore.edit { preferences ->
            val current = preferences[SAVED_SERIES_LIST_KEY] ?: emptySet()
            preferences[SAVED_SERIES_LIST_KEY] = current + series.trim()
        }
    }

    suspend fun removeSeries(series: String) {
        dataStore.edit { preferences ->
            val current = preferences[SAVED_SERIES_LIST_KEY] ?: emptySet()
            preferences[SAVED_SERIES_LIST_KEY] = current - series
        }
    }

    suspend fun recordBlockedCall(number: String) {
        dataStore.edit { preferences ->
            val currentCount = preferences[BLOCKED_COUNT_KEY] ?: 0
            preferences[BLOCKED_COUNT_KEY] = currentCount + 1

            val raw = preferences[BLOCKED_LOGS_KEY] ?: ""
            val mutableList = if (raw.isBlank()) mutableListOf() else raw.split("|||").toMutableList()

            val existingIndex = mutableList.indexOfFirst { it.startsWith("$number:::") }
            val currentNumCount = if (existingIndex >= 0) {
                val parts = mutableList[existingIndex].split(":::")
                mutableList.removeAt(existingIndex)
                (parts.getOrNull(2)?.toIntOrNull() ?: 1) + 1
            } else {
                1
            }

            mutableList.add(0, "$number:::${System.currentTimeMillis()}:::$currentNumCount")

            preferences[BLOCKED_LOGS_KEY] = mutableList.joinToString("|||")
        }
    }
}
