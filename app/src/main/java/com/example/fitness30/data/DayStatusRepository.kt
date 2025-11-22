package com.example.fitness30.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.fitness30.model.DayStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.datastore.preferences.core.Preferences

class DayStatusRepository(private val context: Context) {

    companion object {
        private val KEY_STATUSES = stringPreferencesKey("day_statuses")
        private const val DEFAULT_STATUSES = "000000000000000000000000000000"
        private const val DAYS = 30
    }

    val statusesFlow: Flow<List<DayStatus>> = context.dataStore.data
        .map { prefs: Preferences ->
            val raw = prefs[KEY_STATUSES] ?: DEFAULT_STATUSES
            val normalized = when {
                raw.length < DAYS -> raw.padEnd(DAYS, '0')
                raw.length > DAYS -> raw.substring(0, DAYS)
                else -> raw
            }
            normalized.map { DayStatus.fromCode(it) }
        }

    suspend fun setStatusForDay(day: Int, status: DayStatus) {
        if (day < 1 || day > DAYS) return
        withContext(Dispatchers.IO) {
            context.dataStore.edit { prefs ->
                val current = prefs[KEY_STATUSES] ?: DEFAULT_STATUSES
                val normalized = if (current.length == DAYS) current else current.padEnd(DAYS, '0')
                val chars = normalized.toCharArray()
                chars[day - 1] = status.code
                prefs[KEY_STATUSES] = String(chars)
            }
        }
    }

    suspend fun clearAll() {
        withContext(Dispatchers.IO) {
            context.dataStore.edit { prefs ->
                prefs[KEY_STATUSES] = DEFAULT_STATUSES
            }
        }
    }
}
