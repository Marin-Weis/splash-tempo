package dev.marinweis.splashtempo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.marinweis.splashtempo.data.SplashTempoDatabase
import dev.marinweis.splashtempo.data.WorkoutRepository
import dev.marinweis.splashtempo.data.WorkoutSessionEntity
import dev.marinweis.splashtempo.domain.CssResult
import dev.marinweis.splashtempo.domain.IntervalPreset
import dev.marinweis.splashtempo.domain.IntervalTimerEngine
import dev.marinweis.splashtempo.domain.SwimCategory
import dev.marinweis.splashtempo.domain.SwimPaceCalculator
import dev.marinweis.splashtempo.domain.TimerCue
import dev.marinweis.splashtempo.domain.TimerPhase
import dev.marinweis.splashtempo.domain.TimerSnapshot
import dev.marinweis.splashtempo.feedback.AudioHapticCue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PaceInputState(
    val time400mSeconds: Int = 340, // 5:40
    val time200mSeconds: Int = 160, // 2:40
    val cssResult: CssResult = SwimPaceCalculator.calculateCss(340, 160),
    val errorMessage: String? = null,
)

class SplashTempoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkoutRepository(
        SplashTempoDatabase.getInstance(application).workoutDao(),
    )
    private val cuePlayer = AudioHapticCue(application)

    private val presets = WorkoutRepository.defaultPresets
    private val engine = IntervalTimerEngine(presets.first())

    private val _timerState = MutableStateFlow(engine.snapshot)
    val timerState: StateFlow<TimerSnapshot> = _timerState.asStateFlow()

    private val _availablePresets = MutableStateFlow(presets)
    val availablePresets: StateFlow<List<IntervalPreset>> = _availablePresets.asStateFlow()

    private val _audioEnabled = MutableStateFlow(true)
    val audioEnabled: StateFlow<Boolean> = _audioEnabled.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(true)
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _paceState = MutableStateFlow(PaceInputState())
    val paceState: StateFlow<PaceInputState> = _paceState.asStateFlow()

    val historySessions: StateFlow<List<WorkoutSessionEntity>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var tickerJob: Job? = null

    fun selectPreset(preset: IntervalPreset) {
        tickerJob?.cancel()
        engine.selectPreset(preset)
        _timerState.value = engine.snapshot
    }

    fun addCustomPreset(reps: Int, distanceMeters: Int, sendoffSeconds: Int, category: SwimCategory) {
        val custom = IntervalPreset(
            id = "custom_${System.currentTimeMillis()}",
            name = "$reps × ${distanceMeters}m ${category.label}",
            reps = reps.coerceIn(1, 50),
            distanceMeters = distanceMeters.coerceIn(25, 1500),
            sendoffSeconds = sendoffSeconds.coerceIn(15, 600),
            category = category,
        )
        _availablePresets.value = listOf(custom) + _availablePresets.value
        selectPreset(custom)
    }

    fun toggleStartPause() {
        if (engine.snapshot.isRunning) {
            engine.pause()
            tickerJob?.cancel()
            _timerState.value = engine.snapshot
        } else {
            val cues = engine.start()
            _timerState.value = engine.snapshot
            playCues(cues)
            startTicker()
        }
    }

    fun resetTimer() {
        tickerJob?.cancel()
        engine.reset()
        _timerState.value = engine.snapshot
    }

    fun recordTouch() {
        val cues = engine.recordTouch()
        _timerState.value = engine.snapshot
        playCues(cues)
        if (engine.snapshot.phase == TimerPhase.FINISHED) {
            tickerJob?.cancel()
            persistCompletedWorkout(engine.snapshot)
        }
    }

    fun toggleAudio() {
        _audioEnabled.value = !_audioEnabled.value
    }

    fun toggleHaptics() {
        _hapticsEnabled.value = !_hapticsEnabled.value
    }

    fun updateCssTimes(time400Seconds: Int, time200Seconds: Int) {
        if (time200Seconds <= 0 || time400Seconds <= time200Seconds) {
            _paceState.value = _paceState.value.copy(
                time400mSeconds = time400Seconds,
                time200mSeconds = time200Seconds,
                errorMessage = "400m time must be greater than 200m time.",
            )
            return
        }
        val result = SwimPaceCalculator.calculateCss(time400Seconds, time200Seconds)
        _paceState.value = PaceInputState(
            time400mSeconds = time400Seconds,
            time200mSeconds = time200Seconds,
            cssResult = result,
            errorMessage = null,
        )
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            repository.deleteSession(id)
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (engine.snapshot.isRunning) {
                delay(50L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val cues = engine.advance(delta)
                _timerState.value = engine.snapshot
                playCues(cues)
                if (engine.snapshot.phase == TimerPhase.FINISHED) {
                    persistCompletedWorkout(engine.snapshot)
                    break
                }
            }
        }
    }

    private fun playCues(cues: List<TimerCue>) {
        val audio = _audioEnabled.value
        val haptics = _hapticsEnabled.value
        cues.forEach { cuePlayer.play(it, audio, haptics) }
    }

    private fun persistCompletedWorkout(snap: TimerSnapshot) {
        if (snap.splits.isEmpty()) return
        val avgSplit = snap.splits.map { it.swimDurationMillis }.average().toLong()
        val bestSplit = snap.splits.minOf { it.swimDurationMillis }
        val pace100 = SwimPaceCalculator.pacePer100mSeconds(
            distanceMeters = snap.preset.distanceMeters,
            durationMillis = avgSplit,
        )
        val entity = WorkoutSessionEntity(
            presetName = snap.preset.name,
            category = snap.preset.category.label,
            reps = snap.preset.reps,
            distancePerRepMeters = snap.preset.distanceMeters,
            totalDistanceMeters = snap.preset.totalDistanceMeters,
            sendoffSeconds = snap.preset.sendoffSeconds,
            totalDurationMillis = snap.totalElapsedMillis,
            averageSwimSplitMillis = avgSplit,
            bestSplitMillis = bestSplit,
            pacePer100mSeconds = pace100,
            completedAtEpochMillis = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.saveSession(entity)
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        cuePlayer.release()
    }
}
