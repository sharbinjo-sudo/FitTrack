package com.fit.track

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.fit.track.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sensorManager: SensorManager
    private var stepCounterSensor: Sensor? = null
    private var accelerometer: Sensor? = null

    private var totalStepsSinceBoot = 0f
    private var todaySteps = 0
    private var stepOffset = 0f
    private val goal = 10000

    // Accelerometer vars
    private var accelStepCount = 0
    private var lastAccelMagnitude = 0.0
    private var lastStepTime = 0L
    private val stepThreshold = 10.5
    private val stepDelay = 400L

    private val dataManager by lazy { DataManager(this) }
    private val dateKey by lazy { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    private val PERMISSION_REQUEST_ACTIVITY_RECOGNITION = 1001

    private var usingAccelerometer = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkActivityRecognitionPermission()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (stepCounterSensor != null) {
            usingAccelerometer = false
            binding.tvSensorMode.text = "Sensor Mode: Step Counter"
        } else {
            usingAccelerometer = true
            binding.tvSensorMode.text = "Sensor Mode: Accelerometer"
        }

        stepOffset = dataManager.getStepOffset(dateKey)
        todaySteps = dataManager.getSteps(dateKey)
        updateUI(todaySteps)

        binding.btnReset.setOnClickListener {
            accelStepCount = 0
            stepOffset = totalStepsSinceBoot
            dataManager.saveStepOffset(dateKey, stepOffset)
            dataManager.saveSteps(dateKey, 0)
            updateUI(0)
        }
        binding.btnHistory.setOnClickListener {
    val intent = android.content.Intent(this, HistoryActivity::class.java)
    startActivity(intent)
     }
    }

    private fun checkActivityRecognitionPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val permission = Manifest.permission.ACTIVITY_RECOGNITION
            if (ContextCompat.checkSelfPermission(this, permission)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(permission),
                    PERMISSION_REQUEST_ACTIVITY_RECOGNITION
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> handleStepCounter(event)
            Sensor.TYPE_ACCELEROMETER -> handleAccelerometer(event)
        }
    }

    private fun handleStepCounter(event: SensorEvent) {
        totalStepsSinceBoot = event.values[0]
        if (stepOffset == 0f) {
            stepOffset = totalStepsSinceBoot
            dataManager.saveStepOffset(dateKey, stepOffset)
        }
        todaySteps = (totalStepsSinceBoot - stepOffset).toInt().coerceAtLeast(0)
        dataManager.saveSteps(dateKey, todaySteps)
        updateUI(todaySteps)
    }

    private fun handleAccelerometer(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val magnitude = sqrt((x * x + y * y + z * z).toDouble())
        val delta = abs(magnitude - lastAccelMagnitude)
        lastAccelMagnitude = magnitude

        val currentTime = System.currentTimeMillis()
        if (delta > stepThreshold && (currentTime - lastStepTime) > stepDelay) {
            accelStepCount++
            lastStepTime = currentTime
            todaySteps = accelStepCount
            dataManager.saveSteps(dateKey, todaySteps)
            updateUI(todaySteps)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun updateUI(steps: Int) {
        val distance = Utils.stepsToMeters(steps) / 1000
        val calories = Utils.stepsToCalories(steps)

        binding.tvSteps.text = "$steps"
        binding.tvDistance.text = String.format("%.2f km", distance)
        binding.tvCalories.text = String.format("%.1f kcal", calories)
        binding.progressBar.max = goal
        binding.progressBar.progress = steps.coerceAtMost(goal)
    }
}