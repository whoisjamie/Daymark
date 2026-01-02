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

class DaymarkViewModel(private val repository: DaymarkPrefsDataSource) : ViewModel() {

    private val _state = MutableStateFlow(DaymarkState())
    val state: StateFlow<DaymarkState> = _state.asStateFlow()

    private val _effect = Channel<DaymarkEffect>()
    val effect = _effect.receiveAsFlow()

    fun processIntent(intent: DaymarkIntent) {
        // 1. Handle side-effects that need to happen BEFORE or INSTEAD of reduction
        // (None for now, all logic in reducer or post-reduction)

        // 2. Reduce state
        val currentState = _state.value
        val newState = DaymarkReducer.reduce(currentState, intent)

        // 3. Update state
        _state.value = newState

        // 4. Handle side-effects AFTER reduction
        viewModelScope.launch {
            when (intent) {
                is DaymarkIntent.AppLaunched -> {
                    // Trigger load from disk
                    val persisted = repository.persistedData.first()
                    processIntent(DaymarkIntent.StateLoaded(persisted, intent.currentDate))
                }
                is DaymarkIntent.StateLoaded -> {
                    // State is hydrated, nothing more to do
                }
                else -> {
                    // Check if we need to save.
                    // We save on specific intents to be safe and explicit, or we could diff the
                    // state.
                    // Diffing specific fields is safer for "minimal writes".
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
                        return DaymarkViewModel(repository) as T
                    }
                }
    }
}
