package dev.marinweis.splashtempo.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel

private enum class Tab(val label: String, val icon: ImageVector) {
    TIMER("Timer", Icons.Default.Timer),
    PACE("CSS & Pace", Icons.Default.Speed),
    HISTORY("History", Icons.Default.History),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplashTempoApp(vm: SplashTempoViewModel = viewModel()) {
    var activeTab by remember { mutableStateOf(Tab.TIMER) }

    val timerState by vm.timerState.collectAsState()
    val presets by vm.availablePresets.collectAsState()
    val audioEnabled by vm.audioEnabled.collectAsState()
    val hapticsEnabled by vm.hapticsEnabled.collectAsState()
    val paceState by vm.paceState.collectAsState()
    val sessions by vm.historySessions.collectAsState()

    SplashTempoTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "SplashTempo",
                            fontWeight = FontWeight.Bold,
                            color = PoolColors.Ink,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PoolColors.Surface),
                )
            },
            bottomBar = {
                NavigationBar(containerColor = PoolColors.Surface) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            },
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (activeTab) {
                    Tab.TIMER -> WorkoutTimerScreen(
                        state = timerState,
                        presets = presets,
                        audioEnabled = audioEnabled,
                        hapticsEnabled = hapticsEnabled,
                        onSelectPreset = vm::selectPreset,
                        onAddCustomPreset = vm::addCustomPreset,
                        onToggleStartPause = vm::toggleStartPause,
                        onReset = vm::resetTimer,
                        onRecordTouch = vm::recordTouch,
                        onToggleAudio = vm::toggleAudio,
                        onToggleHaptics = vm::toggleHaptics,
                    )
                    Tab.PACE -> PaceCalculatorScreen(
                        state = paceState,
                        onUpdateTimes = vm::updateCssTimes,
                    )
                    Tab.HISTORY -> HistoryScreen(
                        sessions = sessions,
                        onDeleteSession = vm::deleteSession,
                    )
                }
            }
        }
    }
}
