package dev.marinweis.splashtempo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SwimPaceCalculatorTest {

    @Test
    fun `calculateCss computes expected speed, 100m pace, and five zones`() {
        // 400m in 5:40 (340s), 200m in 2:40 (160s) -> delta = 180s -> 200/180 = 1.111 m/s -> 90s/100m
        val result = SwimPaceCalculator.calculateCss(time400mSeconds = 340, time200mSeconds = 160)

        assertEquals(90, result.pacePer100mSeconds)
        assertEquals(1.111, result.speedMetersPerSecond, 0.005)
        assertEquals(5, result.zones.size)
        assertEquals(90, result.zones[2].pacePer100mSeconds) // CSS Threshold
    }

    @Test
    fun `calculateCss rejects invalid times`() {
        assertThrows(IllegalArgumentException::class.java) {
            SwimPaceCalculator.calculateCss(time400mSeconds = 160, time200mSeconds = 160)
        }
        assertThrows(IllegalArgumentException::class.java) {
            SwimPaceCalculator.calculateCss(time400mSeconds = 300, time200mSeconds = 0)
        }
    }

    @Test
    fun `pacePer100mSeconds and formatters work accurately`() {
        assertEquals(76, SwimPaceCalculator.pacePer100mSeconds(distanceMeters = 50, durationMillis = 38_000L))
        assertEquals("01:16.4", SwimPaceCalculator.formatMillis(76_450L))
        assertEquals("1:30", SwimPaceCalculator.formatSeconds(90))
    }
}
