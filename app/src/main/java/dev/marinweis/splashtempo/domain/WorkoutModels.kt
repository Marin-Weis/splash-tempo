package dev.marinweis.splashtempo.domain

enum class SwimCategory(val label: String) {
    FREESTYLE("Freestyle"),
    RESCUE("Lifesaving"),
    SPRINT("Sprint"),
}

data class IntervalPreset(
    val id: String,
    val name: String,
    val reps: Int,
    val distanceMeters: Int,
    val sendoffSeconds: Int,
    val category: SwimCategory,
) {
    val totalDistanceMeters: Int get() = reps * distanceMeters
}

enum class TimerPhase {
    IDLE,
    COUNTDOWN,
    ACTIVE_REP,
    FINISHED,
}

data class RepSplit(
    val repNumber: Int,
    val swimDurationMillis: Long,
    val restDurationMillis: Long,
) {
    val totalRepMillis: Long get() = swimDurationMillis + restDurationMillis
}

data class TimerSnapshot(
    val preset: IntervalPreset,
    val phase: TimerPhase = TimerPhase.IDLE,
    val isRunning: Boolean = false,
    val currentRep: Int = 1,
    val repElapsedMillis: Long = 0L,
    val totalElapsedMillis: Long = 0L,
    val countdownSecondsLeft: Int = 3,
    val splits: List<RepSplit> = emptyList(),
    val currentRepTappedTouch: Boolean = false,
) {
    val sendoffMillis: Long get() = preset.sendoffSeconds * 1000L
    val repRemainingMillis: Long get() = (sendoffMillis - repElapsedMillis).coerceAtLeast(0L)
}
