package uz.neopulsar.daymark.mvi

import java.time.LocalDate
import java.time.LocalTime
import uz.neopulsar.daymark.data.DaymarkPersisted

sealed interface DaymarkIntent {
    data class AppLaunched(val currentDate: LocalDate) : DaymarkIntent
    data class StateLoaded(val persisted: DaymarkPersisted, val currentDate: LocalDate) :
            DaymarkIntent
    data class HabitTitleChanged(val newTitle: String) : DaymarkIntent
    data class MarkTodayDoneTapped(val currentDate: LocalDate) : DaymarkIntent
    data object ResetTapped : DaymarkIntent
    data object ResetCancelled : DaymarkIntent
    data class ResetWhyChanged(val text: String) : DaymarkIntent
    data object ResetConfirmed : DaymarkIntent
    data class ReminderToggleChanged(val enabled: Boolean) : DaymarkIntent
    data class ReminderTimeChanged(val time: LocalTime) : DaymarkIntent
    data object ClearError : DaymarkIntent
}
