package dev.marinweis.splashtempo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val presetName: String,
    val category: String,
    val reps: Int,
    val distancePerRepMeters: Int,
    val totalDistanceMeters: Int,
    val sendoffSeconds: Int,
    val totalDurationMillis: Long,
    val averageSwimSplitMillis: Long,
    val bestSplitMillis: Long,
    val pacePer100mSeconds: Int,
    val completedAtEpochMillis: Long,
)
