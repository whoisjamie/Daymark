package uz.neopulsar.daymark.mvi

sealed interface DaymarkEffect {
    data object None : DaymarkEffect
    data object PersistStateRequested : DaymarkEffect
}
