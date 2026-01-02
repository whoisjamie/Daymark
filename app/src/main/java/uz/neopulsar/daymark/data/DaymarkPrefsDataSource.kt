package uz.neopulsar.daymark.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "daymark_prefs")

class DaymarkPrefsDataSource(private val context: Context) {

    private val KEY_HABIT_TITLE = stringPreferencesKey("habit_title")
    private val KEY_STREAK_COUNT = intPreferencesKey("streak_count")
    private val KEY_LAST_COMPLETED = stringPreferencesKey("last_completed_date")
    private val KEY_WHY_STARTED = stringPreferencesKey("why_started")
    private val KEY_REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
    private val KEY_REMINDER_TIME = stringPreferencesKey("reminder_time")

    val persistedData: Flow<DaymarkPersisted> =
            context.dataStore.data.map { prefs ->
                DaymarkPersisted(
                        habitTitle = prefs[KEY_HABIT_TITLE] ?: "My Habit",
                        streakCount = prefs[KEY_STREAK_COUNT] ?: 0,
                        lastCompletedDate =
                                prefs[KEY_LAST_COMPLETED]?.let {
                                    runCatching { LocalDate.parse(it) }.getOrNull()
                                },
                        whyStarted = prefs[KEY_WHY_STARTED] ?: "",
                        reminderEnabled = prefs[KEY_REMINDER_ENABLED] ?: false,
                        reminderTime =
                                prefs[KEY_REMINDER_TIME]?.let {
                                    runCatching { LocalTime.parse(it) }.getOrNull()
                                }
                )
            }

    suspend fun save(data: DaymarkPersisted) {
        context.dataStore.edit { prefs ->
            prefs[KEY_HABIT_TITLE] = data.habitTitle
            prefs[KEY_STREAK_COUNT] = data.streakCount

            if (data.lastCompletedDate != null) {
                prefs[KEY_LAST_COMPLETED] = data.lastCompletedDate.toString() // ISO-8601
            } else {
                prefs.remove(KEY_LAST_COMPLETED)
            }

            prefs[KEY_WHY_STARTED] = data.whyStarted
            prefs[KEY_REMINDER_ENABLED] = data.reminderEnabled

            if (data.reminderTime != null) {
                prefs[KEY_REMINDER_TIME] = data.reminderTime.toString() // ISO-8601
            } else {
                prefs.remove(KEY_REMINDER_TIME)
            }
        }
    }
}
