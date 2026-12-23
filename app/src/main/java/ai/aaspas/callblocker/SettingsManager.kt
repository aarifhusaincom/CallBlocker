package ai.aaspas.callblocker

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
        val BLOCK_UNKNOWN_KEY = booleanPreferencesKey("block_unknown")
        val SHOW_IN_LOGS_KEY = booleanPreferencesKey("show_in_logs")
        val BLOCKED_COUNT_KEY = intPreferencesKey("blocked_count")
        val BLOCKED_LOGS_KEY = stringPreferencesKey("blocked_logs")
    }

    val blockUnknownFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[BLOCK_UNKNOWN_KEY] ?: false
    }

    val showInLogsFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[SHOW_IN_LOGS_KEY] ?: false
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
            }
        }
    }

    suspend fun setBlockUnknown(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[BLOCK_UNKNOWN_KEY] = value
        }
    }

    suspend fun setShowInLogs(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_IN_LOGS_KEY] = value
        }
    }

    suspend fun recordBlockedCall(number: String) {
        dataStore.edit { preferences ->
            val currentCount = preferences[BLOCKED_COUNT_KEY] ?: 0
            preferences[BLOCKED_COUNT_KEY] = currentCount + 1

            val raw = preferences[BLOCKED_LOGS_KEY] ?: ""
            val mutableList = if (raw.isBlank()) mutableListOf() else raw.split("|||").toMutableList()

            val existingIndex = mutableList.indexOfFirst { it.startsWith("$number:::") }
            if (existingIndex >= 0) {
                val parts = mutableList[existingIndex].split(":::")
                val currentNumCount = (parts.getOrNull(2)?.toIntOrNull() ?: 1) + 1
                mutableList[existingIndex] = "$number:::${System.currentTimeMillis()}:::$currentNumCount"
            } else {
                mutableList.add(0, "$number:::${System.currentTimeMillis()}:::1")
            }

            preferences[BLOCKED_LOGS_KEY] = mutableList.joinToString("|||")
        }
    }
}
