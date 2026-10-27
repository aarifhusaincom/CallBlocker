package ai.aaspas.callblocker

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val BLOCK_UNKNOWN_KEY = booleanPreferencesKey("block_unknown")
        val SHOW_IN_LOGS_KEY = booleanPreferencesKey("show_in_logs")
    }

    val blockUnknownFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[BLOCK_UNKNOWN_KEY] ?: false
    }

    val showInLogsFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[SHOW_IN_LOGS_KEY] ?: false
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
}