package uz.neopulsar.daymark.mvi

import java.time.LocalDate
import java.time.LocalTime

data class DaymarkState(
        val habitTitle: String = "My Habit",
        val streakCount: Int = 0,
        val lastCompletedDate: LocalDate? = null,
        val isDoneToday: Boolean = false,
        val showResetDialog: Boolean = false,
        val whyStarted: String = "",
        val resetWhyDraft: String = "",
        val reminderEnabled: Boolean = false,
        val reminderTime: LocalTime? = null,
        val errorMessage: String? = null
)
