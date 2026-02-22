package com.fit.track

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(private val items: List<HistoryItem>) :
    RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val date: TextView = view.findViewById(R.id.tvDate)
        val steps: TextView = view.findViewById(R.id.tvSteps)
        val distance: TextView = view.findViewById(R.id.tvDistance)
        val calories: TextView = view.findViewById(R.id.tvCalories)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = items[position]
        holder.date.text = item.date
        holder.steps.text = "${item.steps} steps"
        holder.distance.text = String.format("%.2f km", item.distanceKm)
        holder.calories.text = String.format("%.0f kcal", item.calories)
    }

    override fun getItemCount() = items.size
}