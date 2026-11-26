package dev.marinweis.splashtempo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WorkoutSessionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SplashTempoDatabase : RoomDatabase() {

    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var instance: SplashTempoDatabase? = null

        fun getInstance(context: Context): SplashTempoDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SplashTempoDatabase::class.java,
                    "splash_tempo.db",
                ).build().also { instance = it }
            }
    }
}
