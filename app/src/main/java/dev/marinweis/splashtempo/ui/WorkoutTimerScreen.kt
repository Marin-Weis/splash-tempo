package dev.marinweis.splashtempo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.marinweis.splashtempo.domain.IntervalPreset
import dev.marinweis.splashtempo.domain.SwimCategory
import dev.marinweis.splashtempo.domain.SwimPaceCalculator
import dev.marinweis.splashtempo.domain.TimerPhase
import dev.marinweis.splashtempo.domain.TimerSnapshot

@Composable
fun WorkoutTimerScreen(
    state: TimerSnapshot,
    presets: List<IntervalPreset>,
    audioEnabled: Boolean,
    hapticsEnabled: Boolean,
    onSelectPreset: (IntervalPreset) -> Unit,
    onAddCustomPreset: (Int, Int, Int, SwimCategory) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onRecordTouch: () -> Unit,
    onToggleAudio: () -> Unit,
    onToggleHaptics: () -> Unit,
) {
    var showCustomDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PoolColors.Background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Preset selector row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Interval Sets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = PoolColors.Ink,
            )
            TextButton(onClick = { showCustomDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Custom set")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets, key = { it.id }) { preset ->
                val selected = preset.id == state.preset.id
                FilterChip(
                    selected = selected,
                    onClick = { onSelectPreset(preset) },
                    label = { Text(preset.name, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                )
            }
        }

        // Main watch card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = PoolColors.Surface,
            border = BorderStroke(1.dp, PoolColors.Border),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PhaseBadge(state)

                val mainDisplay = when (state.phase) {
                    TimerPhase.COUNTDOWN -> "00:0${state.countdownSecondsLeft}.0"
                    else -> SwimPaceCalculator.formatMillis(state.repElapsedMillis)
                }

                Text(
                    text = mainDisplay,
                    style = TextStyle(
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        color = PoolColors.Ink,
                        fontFeatureSettings = "tnum",
                    ),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatCell("Rep", "${state.currentRep} / ${state.preset.reps}")
                    StatCell("Send-off", SwimPaceCalculator.formatSeconds(state.preset.sendoffSeconds))
                    StatCell("Next in", SwimPaceCalculator.formatMillis(state.repRemainingMillis))
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onToggleStartPause,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.isRunning) "Pause" else if (state.phase == TimerPhase.IDLE) "Start" else "Resume")
                    }

                    OutlinedButton(
                        onClick = onRecordTouch,
                        enabled = state.phase == TimerPhase.ACTIVE_REP && state.isRunning && !state.currentRepTappedTouch,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Wall Touch", fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onReset) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset")
                    }
                    Row {
                        IconButton(onClick = onToggleAudio) {
                            Icon(
                                if (audioEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Toggle audio cue",
                                tint = if (audioEnabled) PoolColors.PoolBlue else PoolColors.InkMuted,
                            )
                        }
                        IconButton(onClick = onToggleHaptics) {
                            Icon(
                                Icons.Default.Vibration,
                                contentDescription = "Toggle vibration",
                                tint = if (hapticsEnabled) PoolColors.PoolBlue else PoolColors.InkMuted,
                            )
                        }
                    }
                }
            }
        }

        // Recorded splits list
        Text(
            text = "Splits (${state.splits.size}/${state.preset.reps})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = PoolColors.Ink,
        )

        if (state.splits.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = PoolColors.Surface,
                border = BorderStroke(1.dp, PoolColors.Border),
            ) {
                Text(
                    text = "Tap Wall Touch at the end of each rep to log swim and rest splits.",
                    modifier = Modifier.padding(16.dp),
                    color = PoolColors.InkMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.splits.reversed(), key = { it.repNumber }) { split ->
                    val pace100 = SwimPaceCalculator.pacePer100mSeconds(
                        state.preset.distanceMeters,
                        split.swimDurationMillis,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = PoolColors.Surface,
                        border = BorderStroke(1.dp, PoolColors.Border),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Rep #${split.repNumber}", fontWeight = FontWeight.SemiBold, color = PoolColors.Ink)
                            Text(
                                "Swim ${SwimPaceCalculator.formatMillis(split.swimDurationMillis)}",
                                color = PoolColors.PoolBlue,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                "Rest ${SwimPaceCalculator.formatMillis(split.restDurationMillis)}",
                                color = PoolColors.InkMuted,
                            )
                            Text(
                                "${SwimPaceCalculator.formatSeconds(pace100)}/100m",
                                color = PoolColors.Ink,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomDialog) {
        CustomPresetDialog(
            onDismiss = { showCustomDialog = false },
            onSave = { reps, dist, sendoff, category ->
                onAddCustomPreset(reps, dist, sendoff, category)
                showCustomDialog = false
            },
        )
    }
}

@Composable
private fun PhaseBadge(state: TimerSnapshot) {
    val (label, bg, fg) = when {
        state.phase == TimerPhase.COUNTDOWN -> Triple("GET READY", PoolColors.RestOrangeSoft, PoolColors.RestOrange)
        state.phase == TimerPhase.FINISHED -> Triple("SET COMPLETE", PoolColors.SwimGreenSoft, PoolColors.SwimGreen)
        state.currentRepTappedTouch -> Triple("RESTING AT WALL", PoolColors.RestOrangeSoft, PoolColors.RestOrange)
        state.phase == TimerPhase.ACTIVE_REP -> Triple("SWIMMING", PoolColors.PoolBlueSoft, PoolColors.PoolBlue)
        else -> Triple(state.preset.category.label.uppercase(), PoolColors.SurfaceMuted, PoolColors.InkMuted)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            color = fg,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = PoolColors.InkMuted)
        Text(
            value,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = PoolColors.Ink,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun CustomPresetDialog(
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, SwimCategory) -> Unit,
) {
    var repsText by remember { mutableStateOf("6") }
    var distText by remember { mutableStateOf("50") }
    var sendoffText by remember { mutableStateOf("50") }
    var category by remember { mutableStateOf(SwimCategory.FREESTYLE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Interval Set") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it.filter(Char::isDigit) },
                    label = { Text("Repetitions") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = distText,
                    onValueChange = { distText = it.filter(Char::isDigit) },
                    label = { Text("Distance per rep (meters)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = sendoffText,
                    onValueChange = { sendoffText = it.filter(Char::isDigit) },
                    label = { Text("Send-off interval (seconds)") },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SwimCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    repsText.toIntOrNull() ?: 6,
                    distText.toIntOrNull() ?: 50,
                    sendoffText.toIntOrNull() ?: 50,
                    category,
                )
            }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
