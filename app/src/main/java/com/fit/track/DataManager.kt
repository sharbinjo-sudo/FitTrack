package com.fit.track

import android.content.Context
import android.content.SharedPreferences

class DataManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("fitness_data", Context.MODE_PRIVATE)

    fun saveSteps(date: String, steps: Int) {
        prefs.edit().putInt("steps_$date", steps).apply()
    }

    fun getSteps(date: String): Int {
        return prefs.getInt("steps_$date", 0)
    }

    fun saveStepOffset(date: String, offset: Float) {
        prefs.edit().putFloat("offset_$date", offset).apply()
    }

    fun getStepOffset(date: String): Float {
        return prefs.getFloat("offset_$date", 0f)
    }
    fun getAllSteps(): Map<String, Int> {
    val allEntries = prefs.all
    val stepData = mutableMapOf<String, Int>()
    for ((key, value) in allEntries) {
        if (key.startsWith("steps_") && value is Int) {
            val date = key.removePrefix("steps_")
            stepData[date] = value
        }
    }
    return stepData
}
}