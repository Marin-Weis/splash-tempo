package dev.marinweis.splashtempo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.marinweis.splashtempo.domain.SwimPaceCalculator

@Composable
fun PaceCalculatorScreen(
    state: PaceInputState,
    onUpdateTimes: (Int, Int) -> Unit,
) {
    var t400Text by remember { mutableStateOf(state.time400mSeconds.toString()) }
    var t200Text by remember { mutableStateOf(state.time200mSeconds.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PoolColors.Background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Critical Swim Speed (CSS)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = PoolColors.Ink,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = PoolColors.Surface,
            border = BorderStroke(1.dp, PoolColors.Border),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = t400Text,
                        onValueChange = { t400Text = it.filter(Char::isDigit) },
                        label = { Text("400m time (sec)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = t200Text,
                        onValueChange = { t200Text = it.filter(Char::isDigit) },
                        label = { Text("200m time (sec)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }

                Button(
                    onClick = {
                        onUpdateTimes(
                            t400Text.toIntOrNull() ?: 0,
                            t200Text.toIntOrNull() ?: 0,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Calculate Zones")
                }

                if (state.errorMessage != null) {
                    Text(state.errorMessage, color = PoolColors.RestOrange, style = MaterialTheme.typography.bodySmall)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("CSS Pace / 100m", fontSize = 12.sp, color = PoolColors.InkMuted)
                            Text(
                                "${SwimPaceCalculator.formatSeconds(state.cssResult.pacePer100mSeconds)} / 100m",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = PoolColors.PoolBlue,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Speed", fontSize = 12.sp, color = PoolColors.InkMuted)
                            Text(
                                "%.2f m/s".format(state.cssResult.speedMetersPerSecond),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PoolColors.Ink,
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Training Zones",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = PoolColors.Ink,
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.cssResult.zones, key = { it.name }) { zone ->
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(zone.name, fontWeight = FontWeight.SemiBold, color = PoolColors.Ink)
                            Text(zone.description, fontSize = 12.sp, color = PoolColors.InkMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${SwimPaceCalculator.formatSeconds(zone.pacePer100mSeconds)} / 100m",
                                fontWeight = FontWeight.Bold,
                                color = PoolColors.PoolBlue,
                            )
                            Text(
                                "50m: ${SwimPaceCalculator.formatSeconds(zone.split50mSeconds)}",
                                fontSize = 12.sp,
                                color = PoolColors.InkMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}
