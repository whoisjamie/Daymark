package uz.neopulsar.daymark.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.time.LocalTime
import uz.neopulsar.daymark.mvi.DaymarkIntent
import uz.neopulsar.daymark.mvi.DaymarkState
import uz.neopulsar.daymark.ui.theme.DaymarkTheme

@Composable
fun DaymarkScreen() {
        val context = androidx.compose.ui.platform.LocalContext.current
        val viewModel: DaymarkViewModel =
                viewModel(factory = DaymarkViewModel.provideFactory(context))

        val state by viewModel.state.collectAsState()

        LaunchedEffect(Unit) { viewModel.processIntent(DaymarkIntent.AppLaunched(LocalDate.now())) }

        DaymarkContent(state = state, onIntent = viewModel::processIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaymarkContent(state: DaymarkState, onIntent: (DaymarkIntent) -> Unit) {
        var showTimePicker by remember { mutableStateOf(false) }

        if (showTimePicker) {
                val initialTime = state.reminderTime ?: LocalTime.of(20, 0)
                val timePickerState =
                        rememberTimePickerState(
                                initialHour = initialTime.hour,
                                initialMinute = initialTime.minute,
                                is24Hour = true
                        )

                AlertDialog(
                        onDismissRequest = { showTimePicker = false },
                        confirmButton = {
                                TextButton(
                                        onClick = {
                                                val newTime =
                                                        LocalTime.of(
                                                                timePickerState.hour,
                                                                timePickerState.minute
                                                        )
                                                onIntent(DaymarkIntent.ReminderTimeChanged(newTime))
                                                showTimePicker = false
                                        }
                                ) { Text("Done") }
                        },
                        dismissButton = {
                                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                        },
                        text = { TimePicker(state = timePickerState) }
                )
        }

        Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
                Column(
                        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        // Habit Title
                        Spacer(modifier = Modifier.height(32.dp))
                        Text(
                                text = state.habitTitle,
                                style =
                                        MaterialTheme.typography.titleLarge.copy(
                                                fontWeight =
                                                        androidx.compose.ui.text.font.FontWeight
                                                                .Medium
                                        ),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                        )

                        // Center Content: Streak Block
                        Column(
                                modifier =
                                        Modifier.weight(1f).fillMaxWidth().semantics(
                                                        mergeDescendants = true
                                                ) {
                                                contentDescription =
                                                        "Streak: ${state.streakCount} days. ${if (state.isDoneToday) "Done for today" else "Not marked today"}"
                                        },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                        ) {
                                Text(
                                        text = "CONSISTENCY STREAK",
                                        style =
                                                MaterialTheme.typography.labelMedium.copy(
                                                        letterSpacing = 1.5.sp,
                                                        fontWeight =
                                                                androidx.compose.ui.text.font
                                                                        .FontWeight.Bold,
                                                        fontSize = 11.sp
                                                ),
                                        color = MaterialTheme.colorScheme.secondary
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                        text = "${state.streakCount}",
                                        style =
                                                MaterialTheme.typography.displayLarge.copy(
                                                        fontSize = 96.sp,
                                                        fontWeight =
                                                                androidx.compose.ui.text.font
                                                                        .FontWeight.Bold
                                                ),
                                        color = MaterialTheme.colorScheme.onBackground
                                )

                                Text(
                                        text = "days",
                                        style =
                                                MaterialTheme.typography.headlineSmall.copy(
                                                        color = MaterialTheme.colorScheme.secondary,
                                                        fontWeight =
                                                                androidx.compose.ui.text.font
                                                                        .FontWeight.Normal
                                                )
                                )

                                Spacer(modifier = Modifier.height(32.dp))

                                val statusText =
                                        if (state.isDoneToday) "Done for today ✓"
                                        else "Not marked today"
                                val statusColor =
                                        if (state.isDoneToday)
                                                uz.neopulsar.daymark.ui.theme.SuccessGreen
                                        else MaterialTheme.colorScheme.secondary

                                Text(
                                        text = statusText,
                                        style =
                                                MaterialTheme.typography.bodyLarge.copy(
                                                        fontWeight =
                                                                androidx.compose.ui.text.font
                                                                        .FontWeight.Medium
                                                ),
                                        color = statusColor
                                )
                        }

                        // Reminder Section
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(
                                        modifier =
                                                Modifier.weight(1f).clickable(
                                                                enabled = state.reminderEnabled,
                                                                onClickLabel =
                                                                        "Change reminder time"
                                                        ) { showTimePicker = true }
                                ) {
                                        Text(
                                                text = "Daily reminder",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onBackground
                                        )
                                        if (state.reminderEnabled) {
                                                val timeText =
                                                        state.reminderTime?.toString() ?: "20:00"
                                                Text(
                                                        text = timeText,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.primary
                                                )
                                        }
                                }

                                Switch(
                                        checked = state.reminderEnabled,
                                        onCheckedChange = {
                                                onIntent(DaymarkIntent.ReminderToggleChanged(it))
                                        },
                                        modifier =
                                                Modifier.semantics {
                                                        contentDescription = "Toggle daily reminder"
                                                },
                                        colors =
                                                SwitchDefaults.colors(
                                                        checkedThumbColor =
                                                                MaterialTheme.colorScheme.onPrimary,
                                                        checkedTrackColor =
                                                                MaterialTheme.colorScheme.primary
                                                )
                                )
                        }

                        // Bottom Actions
                        Button(
                                onClick = {
                                        onIntent(DaymarkIntent.MarkTodayDoneTapped(LocalDate.now()))
                                },
                                enabled = !state.isDoneToday,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                colors =
                                        ButtonDefaults.buttonColors(
                                                disabledContainerColor =
                                                        MaterialTheme.colorScheme.onBackground.copy(
                                                                alpha = 0.12f
                                                        ),
                                                disabledContentColor =
                                                        MaterialTheme.colorScheme.onBackground.copy(
                                                                alpha = 0.38f
                                                        )
                                        ),
                                modifier =
                                        Modifier.fillMaxWidth().height(56.dp).semantics {
                                                contentDescription =
                                                        if (state.isDoneToday)
                                                                "Habit already marked as done for today"
                                                        else "Mark habit as done for today"
                                        }
                        ) {
                                Text(
                                        text =
                                                if (state.isDoneToday) "Already marked"
                                                else "Mark today done",
                                        style =
                                                MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight =
                                                                androidx.compose.ui.text.font
                                                                        .FontWeight.SemiBold
                                                )
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Reset Button
                        TextButton(
                                onClick = { onIntent(DaymarkIntent.ResetTapped) },
                                modifier =
                                        Modifier.semantics {
                                                contentDescription = "Reset current streak"
                                        }
                        ) {
                                Text(
                                        text = "Reset streak",
                                        color =
                                                MaterialTheme.colorScheme.onBackground.copy(
                                                        alpha = 0.4f
                                                ),
                                        style = MaterialTheme.typography.bodyMedium
                                )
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
