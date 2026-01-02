package uz.neopulsar.daymark.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import uz.neopulsar.daymark.data.DaymarkPersisted
import uz.neopulsar.daymark.data.DaymarkPrefsDataSource
import uz.neopulsar.daymark.mvi.DaymarkEffect
import uz.neopulsar.daymark.mvi.DaymarkIntent
import uz.neopulsar.daymark.mvi.DaymarkReducer
import uz.neopulsar.daymark.mvi.DaymarkState
import uz.neopulsar.daymark.worker.ReminderScheduler

class DaymarkViewModel(
        private val applicationContext: Context,
        private val repository: DaymarkPrefsDataSource
) : ViewModel() {

    private val _state = MutableStateFlow(DaymarkState())
    val state: StateFlow<DaymarkState> = _state.asStateFlow()

    private val _effect = Channel<DaymarkEffect>()
    val effect = _effect.receiveAsFlow()

    fun processIntent(intent: DaymarkIntent) {
        val currentState = _state.value
        val newState = DaymarkReducer.reduce(currentState, intent)
        _state.value = newState

        viewModelScope.launch {
            when (intent) {
                is DaymarkIntent.AppLaunched -> {
                    val persisted = repository.persistedData.first()
                    // Schedule (or re-schedule) if needed on load
                    if (persisted.reminderEnabled && persisted.reminderTime != null) {
                        ReminderScheduler.scheduleReminder(
                                applicationContext,
                                persisted.reminderTime
                        )
                    }
                    processIntent(DaymarkIntent.StateLoaded(persisted, intent.currentDate))
                }
                is DaymarkIntent.StateLoaded -> {
                    // No-op
                }
                else -> {
                    if (shouldPersist(currentState, newState)) {
                        repository.save(
                                DaymarkPersisted(
                                        habitTitle = newState.habitTitle,
                                        streakCount = newState.streakCount,
                                        lastCompletedDate = newState.lastCompletedDate,
                                        whyStarted = newState.whyStarted,
                                        reminderEnabled = newState.reminderEnabled,
                                        reminderTime = newState.reminderTime
                                )
                        )

                        // Handle side effects for reminders
                        if (newState.reminderEnabled && newState.reminderTime != null) {
                            if (currentState.reminderTime != newState.reminderTime ||
                                            !currentState.reminderEnabled
                            ) {
                                ReminderScheduler.scheduleReminder(
                                        applicationContext,
                                        newState.reminderTime
                                )
                            }
                        } else {
                            if (currentState.reminderEnabled) {
                                ReminderScheduler.cancelReminder(applicationContext)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun shouldPersist(old: DaymarkState, new: DaymarkState): Boolean {
        return old.habitTitle != new.habitTitle ||
                old.streakCount != new.streakCount ||
                old.lastCompletedDate != new.lastCompletedDate ||
                old.whyStarted != new.whyStarted ||
                old.reminderEnabled != new.reminderEnabled ||
                old.reminderTime != new.reminderTime
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(
                            modelClass: Class<T>,
                            extras: CreationExtras
                    ): T {
                        val appContext = context.applicationContext
                        val repository = DaymarkPrefsDataSource(appContext)
                        return DaymarkViewModel(appContext, repository) as T
                    }
                }
    }
}
