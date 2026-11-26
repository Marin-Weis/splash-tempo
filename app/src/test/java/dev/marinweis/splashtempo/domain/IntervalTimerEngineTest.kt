package dev.marinweis.splashtempo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntervalTimerEngineTest {

    private val preset = IntervalPreset(
        id = "test_2x50",
        name = "2 × 50m",
        reps = 2,
        distanceMeters = 50,
        sendoffSeconds = 50,
        category = SwimCategory.FREESTYLE,
    )

    @Test
    fun `start enters 3 second countdown then starts rep 1`() {
        val engine = IntervalTimerEngine(preset)

        val startCues = engine.start()
        assertEquals(listOf(TimerCue.CountdownTick(3)), startCues)
        assertEquals(TimerPhase.COUNTDOWN, engine.snapshot.phase)

        assertEquals(listOf(TimerCue.CountdownTick(2)), engine.advance(1000L))
        assertEquals(listOf(TimerCue.CountdownTick(1)), engine.advance(1000L))
        assertEquals(listOf(TimerCue.RepStart), engine.advance(1000L))

        assertEquals(TimerPhase.ACTIVE_REP, engine.snapshot.phase)
        assertEquals(1, engine.snapshot.currentRep)
    }

    @Test
    fun `wall touch logs swim and rest splits and finishes on final rep`() {
        val engine = IntervalTimerEngine(preset)
        engine.start()
        engine.advance(3000L) // enter rep 1

        // Swim 36.5s then tap wall
        engine.advance(36_500L)
        assertTrue(engine.recordTouch().isEmpty())
        assertEquals(1, engine.snapshot.splits.size)
        assertEquals(36_500L, engine.snapshot.splits[0].swimDurationMillis)
        assertEquals(13_500L, engine.snapshot.splits[0].restDurationMillis)

        // Advance remaining 13.5s to start rep 2
        val cues = engine.advance(13_500L)
        assertEquals(listOf(TimerCue.RepStart), cues)
        assertEquals(2, engine.snapshot.currentRep)

        // Swim 35.0s on final rep and tap wall -> workout finishes immediately
        engine.advance(35_000L)
        val finishCues = engine.recordTouch()
        assertEquals(listOf(TimerCue.WorkoutFinished), finishCues)
        assertEquals(TimerPhase.FINISHED, engine.snapshot.phase)
        assertFalse(engine.snapshot.isRunning)
        assertEquals(2, engine.snapshot.splits.size)
    }

    @Test
    fun `reset restores idle state with same preset`() {
        val engine = IntervalTimerEngine(preset)
        engine.start()
        engine.advance(4000L)
        engine.reset()

        assertEquals(TimerPhase.IDLE, engine.snapshot.phase)
        assertFalse(engine.snapshot.isRunning)
        assertEquals(1, engine.snapshot.currentRep)
        assertEquals(0L, engine.snapshot.totalElapsedMillis)
    }
}
