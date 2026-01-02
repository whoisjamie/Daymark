package uz.neopulsar.daymark.mvi

data class DaymarkState(
    val isLoading: Boolean = false,
    val dayCount: Int = 0
)
