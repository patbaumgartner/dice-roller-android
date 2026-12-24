package com.patbaumgartner.android.diceroller.domain.algorithm

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Pure JVM shake detection algorithm, testable without Android.
 * Uses low-pass filter to separate gravity from motion, then requires
 * ≥2 sign reversals on any axis within a ~300ms window to confirm a shake.
 */
class ShakeAlgorithm(
    private val threshold: Float = 12f,
    private val cooldownMs: Long = 500L,
    private val windowMs: Long = 300L,
) {

    private var lastShakeTime: Long = 0
    private val samples: MutableList<Sample> = mutableListOf()
    private val gravityEstimate = FloatArray(3) { 0f }
    private var lastTimestamp: Long = 0
    private var isInitialized = false

    fun update(timestampMs: Long, x: Float, y: Float, z: Float): Boolean {
        if (!isInitialized) {
            lastTimestamp = timestampMs
            gravityEstimate[0] = x
            gravityEstimate[1] = y
            gravityEstimate[2] = z
            isInitialized = true
            return false
        }

        val dt = (timestampMs - lastTimestamp).coerceAtLeast(1L).toFloat()
        lastTimestamp = timestampMs

        // Low-pass filter: gravity changes slowly, acceleration changes quickly
        // alpha close to 0 gives slow adaptation; 0.05 means ~2 second time constant at 30Hz
        val alpha = 0.05f
        gravityEstimate[0] = gravityEstimate[0] + alpha * (x - gravityEstimate[0])
        gravityEstimate[1] = gravityEstimate[1] + alpha * (y - gravityEstimate[1])
        gravityEstimate[2] = gravityEstimate[2] + alpha * (z - gravityEstimate[2])

        // High-pass: remove gravity to get linear acceleration
        val ax = x - gravityEstimate[0]
        val ay = y - gravityEstimate[1]
        val az = z - gravityEstimate[2]

        // Magnitude of linear acceleration
        val magnitude = sqrt(ax * ax + ay * ay + az * az)

        // Store sample for reversal detection
        samples.add(Sample(timestampMs, ax, ay, az))
        // Keep only recent samples (up to ~300ms at 30Hz = ~10 samples)
        while (samples.size > 10) {
            samples.removeAt(0)
        }

        // Check if this exceeds the shake threshold
        if (magnitude > threshold) {
            val now = timestampMs
            if (now - lastShakeTime > cooldownMs) {
                // Count sign reversals on each axis within the window
                if (countReversals() >= 2) {
                    lastShakeTime = now
                    return true
                }
            }
        }

        return false
    }

    private fun countReversals(): Int {
        // Need at least a few samples to detect oscillations
        if (samples.size < 6) return 0

        var reversals = 0
        for (axis in 0..2) {
            val signs = samples.map { sample ->
                when (axis) {
                    0 -> sample.x
                    1 -> sample.y
                    2 -> sample.z
                    else -> 0f
                }
            }
            var lastSign = 0
            for (value in signs) {
                val sign = if (abs(value) > 0.5f) if (value >= 0) 1 else -1 else 0
                if (sign * lastSign < 0) {
                    reversals++
                }
                if (sign != 0) lastSign = sign
            }
        }
        return reversals
    }

    fun reset() {
        lastShakeTime = 0
        lastTimestamp = 0
        isInitialized = false
        samples.clear()
        gravityEstimate[0] = 0f
        gravityEstimate[1] = 0f
        gravityEstimate[2] = 0f
    }

    private data class Sample(val timestamp: Long, val x: Float, val y: Float, val z: Float)
}