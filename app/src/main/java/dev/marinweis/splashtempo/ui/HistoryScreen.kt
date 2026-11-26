package dev.marinweis.splashtempo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.marinweis.splashtempo.data.WorkoutSessionEntity
import dev.marinweis.splashtempo.domain.SwimPaceCalculator

@Composable
fun HistoryScreen(
    sessions: List<WorkoutSessionEntity>,
    onDeleteSession: (Long) -> Unit,
) {
    val totalMeters = sessions.sumOf { it.totalDistanceMeters }
    val bestPace100 = sessions.minOfOrNull { it.pacePer100mSeconds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PoolColors.Background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Session History (Room)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = PoolColors.Ink,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = PoolColors.Surface,
            border = BorderStroke(1.dp, PoolColors.Border),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                SummaryStat("Workouts", "${sessions.size}")
                SummaryStat("Total Volume", "${totalMeters}m")
                SummaryStat(
                    "Best Pace",
                    if (bestPace100 != null) "${SwimPaceCalculator.formatSeconds(bestPace100)}/100m" else "—",
                )
            }
        }

        if (sessions.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = PoolColors.Surface,
                border = BorderStroke(1.dp, PoolColors.Border),
            ) {
                Text(
                    text = "No completed sets yet. Finish a workout on the Timer tab to save it offline in Room.",
                    modifier = Modifier.padding(16.dp),
                    color = PoolColors.InkMuted,
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sessions, key = { it.id }) { session ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = PoolColors.Surface,
                        border = BorderStroke(1.dp, PoolColors.Border),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(session.presetName, fontWeight = FontWeight.SemiBold, color = PoolColors.Ink)
                                Text(
                                    "${session.category} · ${session.totalDistanceMeters}m · Avg ${SwimPaceCalculator.formatMillis(session.averageSwimSplitMillis)}",
                                    fontSize = 12.sp,
                                    color = PoolColors.InkMuted,
                                )
                                Text(
                                    "Best split ${SwimPaceCalculator.formatMillis(session.bestSplitMillis)} (${SwimPaceCalculator.formatSeconds(session.pacePer100mSeconds)}/100m)",
                                    fontSize = 12.sp,
                                    color = PoolColors.PoolBlue,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            IconButton(onClick = { onDeleteSession(session.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete session", tint = PoolColors.InkMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = PoolColors.InkMuted)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PoolColors.Ink)
    }
}
