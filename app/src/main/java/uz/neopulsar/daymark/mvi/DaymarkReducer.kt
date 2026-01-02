package uz.neopulsar.daymark.mvi

/**
 * Pure function that takes the current state and an intent, and returns a new state. All date logic
 * is handled here based on the dates passed in the intents.
 */
object DaymarkReducer {

    fun reduce(state: DaymarkState, intent: DaymarkIntent): DaymarkState {
        return when (intent) {
            is DaymarkIntent.AppLaunched -> {
                // We do nothing to the state here, just wait for LoadPersisted effect to trigger
                // StateLoaded.
                // The ViewModel will dispatch LoadPersisted when it sees this intent (or we could
                // store currentDate if needed,
                // but simpler to pass it through effects).
                state
            }
            is DaymarkIntent.StateLoaded -> {
                val p = intent.persisted
                val isDoneToday =
                        if (p.lastCompletedDate != null) {
                            p.lastCompletedDate == intent.currentDate
                        } else {
                            false
                        }

                state.copy(
                        habitTitle = p.habitTitle,
                        streakCount = p.streakCount,
                        lastCompletedDate = p.lastCompletedDate,
                        whyStarted = p.whyStarted,
                        reminderEnabled = p.reminderEnabled,
                        reminderTime = p.reminderTime,
                        isDoneToday = isDoneToday
                )
            }
            is DaymarkIntent.HabitTitleChanged -> {
                state.copy(habitTitle = intent.newTitle)
            }
            is DaymarkIntent.MarkTodayDoneTapped -> {
                // Idempotent: if already done today, do nothing
                if (state.lastCompletedDate == intent.currentDate) {
                    return state
                }

                val newStreak =
                        when {
                            state.lastCompletedDate == null -> 1

                            // If last completion was yesterday, increment
                            state.lastCompletedDate == intent.currentDate.minusDays(1) ->
                                    state.streakCount + 1

                            // If gap > 1 day (e.g. yesterday missing), reset to 1
                            else -> 1
                        }

                state.copy(
                        streakCount = newStreak,
                        lastCompletedDate = intent.currentDate,
                        isDoneToday = true
                )
            }
            DaymarkIntent.ResetTapped -> {
                state.copy(showResetDialog = true, resetWhyDraft = state.whyStarted)
            }
            is DaymarkIntent.ResetWhyChanged -> {
                state.copy(resetWhyDraft = intent.text)
            }
            DaymarkIntent.ResetCancelled -> {
                state.copy(
                        showResetDialog = false,
                        resetWhyDraft = state.whyStarted // Revert changes
                )
            }
            DaymarkIntent.ResetConfirmed -> {
                state.copy(
                        streakCount = 0,
                        lastCompletedDate = null,
                        isDoneToday = false,
                        whyStarted = state.resetWhyDraft.trim(),
                        showResetDialog = false
                )
            }
            is DaymarkIntent.ReminderToggleChanged -> {
                state.copy(reminderEnabled = intent.enabled)
            }
            is DaymarkIntent.ReminderTimeChanged -> {
                state.copy(reminderTime = intent.time)
            }
            DaymarkIntent.ClearError -> {
                state.copy(errorMessage = null)
            }
        }
    }
}
