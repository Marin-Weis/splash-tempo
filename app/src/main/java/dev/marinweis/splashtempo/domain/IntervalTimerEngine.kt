package dev.marinweis.splashtempo.domain

sealed interface TimerCue {
    data class CountdownTick(val secondsLeft: Int) : TimerCue
    data object RepStart : TimerCue
    data object WorkoutFinished : TimerCue
}

/**
 * Pure state machine driving interval send-off workouts.
 * Kept Android-free so every transition can be unit-tested deterministically.
 */
class IntervalTimerEngine(initialPreset: IntervalPreset) {

    var snapshot: TimerSnapshot = TimerSnapshot(preset = initialPreset)
        private set

    private var countdownAccumMillis: Long = 0L

    fun selectPreset(preset: IntervalPreset) {
        countdownAccumMillis = 0L
        snapshot = TimerSnapshot(preset = preset)
    }

    fun start(): List<TimerCue> {
        if (snapshot.phase == TimerPhase.FINISHED) {
            snapshot = TimerSnapshot(preset = snapshot.preset)
        }
        if (snapshot.phase == TimerPhase.IDLE) {
            countdownAccumMillis = 0L
            snapshot = snapshot.copy(
                phase = TimerPhase.COUNTDOWN,
                isRunning = true,
                countdownSecondsLeft = 3,
            )
            return listOf(TimerCue.CountdownTick(3))
        }
        snapshot = snapshot.copy(isRunning = true)
        return emptyList()
    }

    fun pause() {
        snapshot = snapshot.copy(isRunning = false)
    }

    fun reset() {
        countdownAccumMillis = 0L
        snapshot = TimerSnapshot(preset = snapshot.preset)
    }

    /**
     * Records a swimmer wall-touch during the active rep.
     * Remaining time until the next send-off becomes rest time.
     */
    fun recordTouch(): List<TimerCue> {
        if (snapshot.phase != TimerPhase.ACTIVE_REP || !snapshot.isRunning) return emptyList()
        if (snapshot.currentRepTappedTouch) return emptyList()

        val swimMillis = snapshot.repElapsedMillis
        val restMillis = (snapshot.sendoffMillis - swimMillis).coerceAtLeast(0L)
        val split = RepSplit(
            repNumber = snapshot.currentRep,
            swimDurationMillis = swimMillis,
            restDurationMillis = restMillis,
        )
        snapshot = snapshot.copy(
            splits = snapshot.splits + split,
            currentRepTappedTouch = true,
        )

        // If this was the final rep, finish immediately upon wall touch
        if (snapshot.currentRep >= snapshot.preset.reps) {
            snapshot = snapshot.copy(
                phase = TimerPhase.FINISHED,
                isRunning = false,
            )
            return listOf(TimerCue.WorkoutFinished)
        }
        return emptyList()
    }

    fun advance(deltaMillis: Long): List<TimerCue> {
        if (!snapshot.isRunning || deltaMillis <= 0L) return emptyList()
        val cues = mutableListOf<TimerCue>()

        when (snapshot.phase) {
            TimerPhase.COUNTDOWN -> {
                countdownAccumMillis += deltaMillis
                val newSecondsLeft = 3 - (countdownAccumMillis / 1000L).toInt()
                if (newSecondsLeft <= 0) {
                    snapshot = snapshot.copy(
                        phase = TimerPhase.ACTIVE_REP,
                        currentRep = 1,
                        repElapsedMillis = 0L,
                        totalElapsedMillis = 0L,
                        countdownSecondsLeft = 0,
                        currentRepTappedTouch = false,
                    )
                    cues.add(TimerCue.RepStart)
                } else if (newSecondsLeft < snapshot.countdownSecondsLeft) {
                    snapshot = snapshot.copy(countdownSecondsLeft = newSecondsLeft)
                    cues.add(TimerCue.CountdownTick(newSecondsLeft))
                }
            }

            TimerPhase.ACTIVE_REP -> {
                val prevRemainingSec = ((snapshot.repRemainingMillis + 999L) / 1000L).toInt()
                var newRepElapsed = snapshot.repElapsedMillis + deltaMillis
                val newTotalElapsed = snapshot.totalElapsedMillis + deltaMillis

                if (newRepElapsed >= snapshot.sendoffMillis) {
                    // Auto-record split if the swimmer didn't tap the wall button
                    var updatedSplits = snapshot.splits
                    if (!snapshot.currentRepTappedTouch) {
                        updatedSplits = updatedSplits + RepSplit(
                            repNumber = snapshot.currentRep,
                            swimDurationMillis = snapshot.sendoffMillis,
                            restDurationMillis = 0L,
                        )
                    }

                    if (snapshot.currentRep >= snapshot.preset.reps) {
                        snapshot = snapshot.copy(
                            phase = TimerPhase.FINISHED,
                            isRunning = false,
                            repElapsedMillis = snapshot.sendoffMillis,
                            totalElapsedMillis = newTotalElapsed,
                            splits = updatedSplits,
                        )
                        cues.add(TimerCue.WorkoutFinished)
                    } else {
                        newRepElapsed -= snapshot.sendoffMillis
                        snapshot = snapshot.copy(
                            currentRep = snapshot.currentRep + 1,
                            repElapsedMillis = newRepElapsed,
                            totalElapsedMillis = newTotalElapsed,
                            splits = updatedSplits,
                            currentRepTappedTouch = false,
                        )
                        cues.add(TimerCue.RepStart)
                    }
                } else {
                    snapshot = snapshot.copy(
                        repElapsedMillis = newRepElapsed,
                        totalElapsedMillis = newTotalElapsed,
                    )
                    val nextRemainingSec = ((snapshot.repRemainingMillis + 999L) / 1000L).toInt()
                    if (nextRemainingSec in 1..3 && nextRemainingSec < prevRemainingSec && snapshot.currentRep < snapshot.preset.reps) {
                        cues.add(TimerCue.CountdownTick(nextRemainingSec))
                    }
                }
            }

            TimerPhase.IDLE, TimerPhase.FINISHED -> Unit
        }
        return cues
    }
}
