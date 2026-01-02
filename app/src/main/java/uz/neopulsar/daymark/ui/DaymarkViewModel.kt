package uz.neopulsar.daymark.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import uz.neopulsar.daymark.mvi.DaymarkEffect
import uz.neopulsar.daymark.mvi.DaymarkIntent
import uz.neopulsar.daymark.mvi.DaymarkState

class DaymarkViewModel : ViewModel() {

    private val _state = MutableStateFlow(DaymarkState())
    val state: StateFlow<DaymarkState> = _state.asStateFlow()

    private val _effect = Channel<DaymarkEffect>()
    val effect = _effect.receiveAsFlow()

    fun processIntent(intent: DaymarkIntent) {
        when (intent) {
            DaymarkIntent.AppLaunched -> {
                // Initialize checks or logic here
            }
        }
    }
}
