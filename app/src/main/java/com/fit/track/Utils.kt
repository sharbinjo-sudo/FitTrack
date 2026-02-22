package com.fit.track

object Utils {
    private const val STEP_LENGTH_METERS = 0.6
    private const val CALORIES_PER_STEP = 0.04

    fun stepsToMeters(steps: Int): Double = steps * STEP_LENGTH_METERS

    fun stepsToCalories(steps: Int): Double = steps * CALORIES_PER_STEP
}