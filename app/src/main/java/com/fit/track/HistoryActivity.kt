package com.fit.track

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.fit.track.databinding.ActivityHistoryBinding

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val dataManager by lazy { DataManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        val allData = dataManager.getAllSteps()
        val list = allData.map { (date, steps) ->
            val distance = Utils.stepsToMeters(steps) / 1000
            val calories = Utils.stepsToCalories(steps)
            HistoryItem(date, steps, distance, calories)
        }.sortedByDescending { it.date }

        binding.recyclerView.adapter = HistoryAdapter(list)
    }
}
