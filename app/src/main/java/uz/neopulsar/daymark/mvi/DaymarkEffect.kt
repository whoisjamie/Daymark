package uz.neopulsar.daymark.mvi

import java.time.LocalDate
import uz.neopulsar.daymark.data.DaymarkPersisted

sealed interface DaymarkEffect {
    data object None : DaymarkEffect
    data class LoadPersisted(val currentDate: LocalDate) : DaymarkEffect
    data class SavePersisted(val data: DaymarkPersisted) : DaymarkEffect
}
