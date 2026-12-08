package com.example

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.widgets.CozyWidgetUpdater
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.cozyDataStore: DataStore<Preferences> by preferencesDataStore(name = "cozy_desk_ultimate_save")

class CozyRepository(private val context: Context) {

    private val saveKey = stringPreferencesKey("cozy_save_json_v2")

    val saveStateFlow: Flow<CozySaveState> = context.cozyDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val raw = prefs[saveKey]
            val loaded = if (raw.isNullOrBlank()) {
                CozySaveState()
            } else {
                runCatching { CozyJsonCodec.fromJsonString(raw) }.getOrElse { CozySaveState() }
            }
            rolloverHabitsIfNewDay(loaded)
        }

    suspend fun updateState(transform: (CozySaveState) -> CozySaveState) {
        var latestState: CozySaveState? = null
        context.cozyDataStore.edit { prefs ->
            val current = prefs[saveKey]?.let { raw ->
                runCatching { CozyJsonCodec.fromJsonString(raw) }.getOrNull()
            } ?: CozySaveState()
            val rolled = rolloverHabitsIfNewDay(current)
            val updated = transform(rolled)
            latestState = updated
            prefs[saveKey] = CozyJsonCodec.toJsonString(updated)
        }
        latestState?.let { CozyWidgetUpdater.updateAllWidgets(context.applicationContext, it) }
    }

    suspend fun importJson(jsonString: String): CozySaveState {
        val parsed = CozyJsonCodec.fromJsonString(jsonString)
        val rolled = rolloverHabitsIfNewDay(parsed)
        context.cozyDataStore.edit { prefs ->
            prefs[saveKey] = CozyJsonCodec.toJsonString(rolled)
        }
        CozyWidgetUpdater.updateAllWidgets(context.applicationContext, rolled)
        return rolled
    }

    suspend fun resetAll() {
        val fresh = CozySaveState()
        context.cozyDataStore.edit { prefs ->
            prefs[saveKey] = CozyJsonCodec.toJsonString(fresh)
        }
        CozyWidgetUpdater.updateAllWidgets(context.applicationContext, fresh)
    }

    private fun rolloverHabitsIfNewDay(state: CozySaveState): CozySaveState {
        val today = CozySaveState.todayDateString()
        if (state.lastHabitDate == today) return state
        return state.copy(
            lastHabitDate = today,
            waterGlassesToday = 0,
            habits = state.habits.map { habit ->
                habit.copy(
                    isCompletedToday = false,
                    streak = if (habit.isCompletedToday) habit.streak else 0
                )
            }
        )
    }
}
