package uz.neopulsar.daymark.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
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
        val viewModel: DaymarkViewModel =
                viewModel(factory = DaymarkViewModel.provideFactory(context))

        val state by viewModel.state.collectAsState()

        LaunchedEffect(Unit) {
                // AppLaunched triggers the load-from-disk flow in ViewModel
                viewModel.processIntent(DaymarkIntent.AppLaunched(LocalDate.now()))
        }

        DaymarkContent(state = state, onIntent = viewModel::processIntent)
}

@Composable
fun DaymarkContent(state: DaymarkState, onIntent: (DaymarkIntent) -> Unit) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Column(
                        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                ) {
                        // Habit Title
                        Text(
                                text = state.habitTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        // Streak Count
                        Text(
                                text = "${state.streakCount}",
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                                text = "days",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Status Text
                        val statusText =
                                if (state.isDoneToday) "Done for today ✓" else "Not marked today"
                        Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        // Mark Today Done Button
                        Button(
                                onClick = {
                                        onIntent(DaymarkIntent.MarkTodayDoneTapped(LocalDate.now()))
                                },
                                enabled = !state.isDoneToday,
                                modifier =
                                        Modifier.fillMaxSize()
                                                .weight(0.2f, fill = false) // Limit height slightly
                        ) {
                                Text(
                                        text = "Mark today done",
                                        style = MaterialTheme.typography.titleMedium
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Reset Button
                        TextButton(onClick = { onIntent(DaymarkIntent.ResetTapped) }) {
                                Text(text = "Reset", color = MaterialTheme.colorScheme.error)
                        }

                        if (state.showResetDialog) {
                                ResetDialog(
                                        whyStartedDraft = state.resetWhyDraft,
                                        onWhyChanged = {
                                                onIntent(DaymarkIntent.ResetWhyChanged(it))
                                        },
                                        onConfirm = { onIntent(DaymarkIntent.ResetConfirmed) },
                                        onDismiss = { onIntent(DaymarkIntent.ResetCancelled) }
                                )
                        }
                }
        }
}

@Preview(showBackground = true)
@Composable
private fun DaymarkScreenPreview() {
        DaymarkTheme {
                DaymarkContent(
                        state =
                                DaymarkState(
                                        streakCount = 12,
                                        habitTitle = "Morning Run",
                                        isDoneToday = false
                                ),
                        onIntent = {}
                )
        }
}
