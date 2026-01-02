package uz.neopulsar.daymark.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.neopulsar.daymark.mvi.DaymarkEffect
import uz.neopulsar.daymark.mvi.DaymarkIntent
import uz.neopulsar.daymark.mvi.DaymarkReducer
import uz.neopulsar.daymark.mvi.DaymarkState

class DaymarkViewModel : ViewModel() {

    private val _state = MutableStateFlow(DaymarkState())
    val state: StateFlow<DaymarkState> = _state.asStateFlow()

    private val _effect = Channel<DaymarkEffect>()
    val effect = _effect.receiveAsFlow()

    fun processIntent(intent: DaymarkIntent) {
        _state.update { currentState ->
            val newState = DaymarkReducer.reduce(currentState, intent)

            // Check if persistence is needed (simple check: if state changed)
            if (newState != currentState) {
                // In a real app we would launch a coroutine to save to DataStore
                // or emit an effect. For now, we just emit the effect.
                viewModelScope.launch { _effect.send(DaymarkEffect.PersistStateRequested) }
            }
            newState
        }
    }
}
