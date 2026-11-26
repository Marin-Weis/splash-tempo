package dev.marinweis.splashtempo.data

import dev.marinweis.splashtempo.domain.IntervalPreset
import dev.marinweis.splashtempo.domain.SwimCategory
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(private val dao: WorkoutDao) {

    val sessions: Flow<List<WorkoutSessionEntity>> = dao.observeAllSessions()

    suspend fun saveSession(session: WorkoutSessionEntity) {
        dao.insertSession(session)
    }

    suspend fun deleteSession(id: Long) {
        dao.deleteById(id)
    }

    companion object {
        val defaultPresets: List<IntervalPreset> = listOf(
            IntervalPreset(
                id = "free_8x50",
                name = "8 × 50m Aerobic",
                reps = 8,
                distanceMeters = 50,
                sendoffSeconds = 55,
                category = SwimCategory.FREESTYLE,
            ),
            IntervalPreset(
                id = "rescue_4x100",
                name = "4 × 100m Manikin Tow",
                reps = 4,
                distanceMeters = 100,
                sendoffSeconds = 110,
                category = SwimCategory.RESCUE,
            ),
            IntervalPreset(
                id = "sprint_10x25",
                name = "10 × 25m Max Sprint",
                reps = 10,
                distanceMeters = 25,
                sendoffSeconds = 35,
                category = SwimCategory.SPRINT,
            ),
            IntervalPreset(
                id = "threshold_5x200",
                name = "5 × 200m CSS Pace",
                reps = 5,
                distanceMeters = 200,
                sendoffSeconds = 195,
                category = SwimCategory.FREESTYLE,
            ),
        )
    }
}
