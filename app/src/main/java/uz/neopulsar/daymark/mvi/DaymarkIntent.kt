package uz.neopulsar.daymark.mvi

sealed interface DaymarkIntent {
    data object AppLaunched : DaymarkIntent
}
