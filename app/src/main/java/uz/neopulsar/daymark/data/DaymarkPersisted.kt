package uz.neopulsar.daymark.data

import java.time.LocalDate
import java.time.LocalTime

data class DaymarkPersisted(
        val habitTitle: String,
        val streakCount: Int,
        val lastCompletedDate: LocalDate?,
        val whyStarted: String,
        val reminderEnabled: Boolean,
        val reminderTime: LocalTime?
)
