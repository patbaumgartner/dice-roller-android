package com.patbaumgartner.android.diceroller.domain.algorithm

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakeAlgorithmTest {

    @Test
    fun `initialization requires first sample then returns false`() {
        val algo = ShakeAlgorithm()
        assertFalse("first sample should not fire", algo.update(0, 0f, 0f, 9.81f))
    }

    @Test
    fun `flip motion does not trigger shake - gravity moves between axes`() {
        val algo = ShakeAlgorithm(windowMs = 300L, threshold = 12f)
        // Simulate a device flip: gravity shifts smoothly from z to x axis
        // This should NOT trigger because there's no oscillation
        val samples = createFlipTrace()
        for (sample in samples) {
            val fired = algo.update(sample.time, sample.x, sample.y, sample.z)
            assertFalse("flip should not fire at t=${sample.time}", fired)
        }
    }

    @Test
    fun `horizontal shake motion triggers shake - oscillation detected`() {
        val algo = ShakeAlgorithm(windowMs = 300L, threshold = 12f)
        // Simulate a real shake: rapid oscillation back and forth, exceeding threshold
        val samples = createShakeTrace()
        var fired = false
        for (sample in samples) {
            if (algo.update(sample.time, sample.x, sample.y, sample.z)) {
                fired = true
                break
            }
        }
        assertTrue("shake should fire", fired)
    }

    @Test
    fun `cooldown prevents consecutive shakes`() {
        val algo = ShakeAlgorithm(cooldownMs = 500L)
        val samples = createShakeTrace()
        var firstFireTime = 0L
        for (sample in samples) {
            if (algo.update(sample.time, sample.x, sample.y, sample.z)) {
                firstFireTime = sample.time
                break
            }
        }
        // Try to fire again well within the 500ms cooldown
        val secondSamples = createShakeTrace(startOffset = firstFireTime + 50, duration = 350)
        var secondFire = false
        for (sample in secondSamples) {
            if (algo.update(sample.time, sample.x, sample.y, sample.z)) {
                secondFire = true
                break
            }
        }
        assertFalse("second shake should be blocked by cooldown", secondFire)
    }

    @Test
    fun `small motion does not trigger shake`() {
        val algo = ShakeAlgorithm(threshold = 12f)
        // Small random-ish movements below threshold
        val samples = listOf(
            Sample(0, 0f, 0f, 9.81f),
            Sample(16, 0.5f, 0.3f, 9.6f),
            Sample(33, 1.2f, 0.1f, 9.7f),
            Sample(50, 0.8f, 0.4f, 9.5f),
            Sample(67, 0.3f, 0.6f, 9.8f),
        )
        for (sample in samples) {
            assertFalse("small motion should not fire", algo.update(sample.time, sample.x, sample.y, sample.z))
        }
    }

    @Test
    fun `reset clears state and allows fresh detection`() {
        val algo = ShakeAlgorithm()
        // Initialize
        algo.update(0, 0f, 0f, 9.81f)
        algo.reset()
        // After reset, should initialize again without firing
        assertFalse("after reset, first sample should not fire", algo.update(0, 0f, 0f, 9.81f))
    }

    /**
     * Smooth flip: gravity projection moves between axes gradually.
     * Like rotating the device 90 degrees in hand - NO oscillation.
     */
    private fun createFlipTrace(): List<Sample> {
        val samples = mutableListOf<Sample>()
        val duration = 500L
        val points = 20

        for (i in 0..points) {
            val t = i.toFloat() / points
            // Smooth rotation from Z-axis gravity to X-axis gravity
            // cos(t*PI) smoothly transitions, no oscillation
            val time = (t * duration).toLong()
            val x = 9.81f * kotlin.math.cos(t * Math.PI).toFloat()
            val y = 0f
            val z = 9.81f * kotlin.math.sin(t * Math.PI).toFloat()
            samples.add(Sample(time, x, y, z))
        }
        return samples
    }

    /**
     * Real shake: rapid oscillation back and forth, exceeding threshold.
     * Characterised by direction reversals and high acceleration.
     */
    private fun createShakeTrace(startOffset: Long = 0, duration: Long = 600): List<Sample> {
        val samples = mutableListOf<Sample>()
        val points = 30

        for (i in 0..points) {
            val t = i.toFloat() / points
            val time = (t * duration + startOffset).toLong()
            // Oscillating acceleration - typical of a shake; long enough that the
            // ~10-sample reversal window fills and the magnitude exceeds the threshold
            val amp = 15f
            val x = amp * kotlin.math.sin(6 * t * Math.PI).toFloat()
            val y = amp * kotlin.math.cos(8 * t * Math.PI).toFloat()
            val z = 9.81f + amp * 0.5f * kotlin.math.sin(2 * t * Math.PI).toFloat()
            samples.add(Sample(time, x, y, z))
        }
        return samples
    }

    private data class Sample(val time: Long, val x: Float, val y: Float, val z: Float)
}