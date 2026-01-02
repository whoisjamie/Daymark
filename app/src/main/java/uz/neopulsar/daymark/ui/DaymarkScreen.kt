package uz.neopulsar.daymark.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import uz.neopulsar.daymark.mvi.DaymarkIntent
import uz.neopulsar.daymark.mvi.DaymarkState
import uz.neopulsar.daymark.ui.theme.DaymarkTheme

@Composable
fun DaymarkScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: DaymarkViewModel = viewModel(factory = DaymarkViewModel.provideFactory(context))

    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        // AppLaunched triggers the load-from-disk flow in ViewModel
        viewModel.processIntent(DaymarkIntent.AppLaunched(LocalDate.now()))
    }

    DaymarkContent(state = state)
}

@Composable
fun DaymarkContent(state: DaymarkState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                    text = state.habitTitle,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "${state.streakCount} days", style = MaterialTheme.typography.displayLarge)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DaymarkScreenPreview() {
    DaymarkTheme { DaymarkContent(state = DaymarkState(streakCount = 5, habitTitle = "Run 5k")) }
}
