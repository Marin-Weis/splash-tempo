package dev.marinweis.splashtempo.domain

import kotlin.math.roundToInt

data class TrainingZone(
    val name: String,
    val description: String,
    val pacePer100mSeconds: Int,
    val split50mSeconds: Int,
)

data class CssResult(
    val speedMetersPerSecond: Double,
    val pacePer100mSeconds: Int,
    val zones: List<TrainingZone>,
)

object SwimPaceCalculator {

    /**
     * Critical Swim Speed (CSS) = (400m - 200m) / (T400 - T200).
     * Requires T400 > T200 > 0.
     */
    fun calculateCss(time400mSeconds: Int, time200mSeconds: Int): CssResult {
        require(time200mSeconds > 0) { "200m time must be positive" }
        require(time400mSeconds > time200mSeconds) { "400m time must be greater than 200m time" }

        val deltaSeconds = (time400mSeconds - time200mSeconds).toDouble()
        val speedMps = 200.0 / deltaSeconds
        val pace100 = (100.0 / speedMps).roundToInt()

        val zones = listOf(
            TrainingZone("Recovery", "Easy technique & loosen", pace100 + 16, ((pace100 + 16) / 2.0).roundToInt()),
            TrainingZone("Aerobic EN1", "Base endurance", pace100 + 8, ((pace100 + 8) / 2.0).roundToInt()),
            TrainingZone("CSS Threshold", "Race-pace sustainability", pace100, (pace100 / 2.0).roundToInt()),
            TrainingZone("VO2 Max EN3", "High intensity intervals", (pace100 - 5).coerceAtLeast(35), ((pace100 - 5).coerceAtLeast(35) / 2.0).roundToInt()),
            TrainingZone("Sprint / Rescue", "Maximal speed & manikin tow", (pace100 - 11).coerceAtLeast(30), ((pace100 - 11).coerceAtLeast(30) / 2.0).roundToInt()),
        )

        return CssResult(
            speedMetersPerSecond = speedMps,
            pacePer100mSeconds = pace100,
            zones = zones,
        )
    }

    fun pacePer100mSeconds(distanceMeters: Int, durationMillis: Long): Int {
        if (distanceMeters <= 0 || durationMillis <= 0L) return 0
        val seconds = durationMillis / 1000.0
        return ((seconds / distanceMeters) * 100.0).roundToInt()
    }

    fun formatMillis(millis: Long): String {
        val clamped = millis.coerceAtLeast(0L)
        val totalSeconds = clamped / 1000L
        val tenths = (clamped % 1000L) / 100L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return "%02d:%02d.%d".format(minutes, seconds, tenths)
    }

    fun formatSeconds(totalSeconds: Int): String {
        val clamped = totalSeconds.coerceAtLeast(0)
        val minutes = clamped / 60
        val seconds = clamped % 60
        return "%d:%02d".format(minutes, seconds)
    }
}
