package com.n3t.mobile.ui.moving_history.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.n3t.mobile.R
import com.n3t.mobile.data.model.license_plate.MovingHistory

/** Mo ta vai tro cua MovingHistoryAdapter trong module hien tai. */
class MovingHistoryAdapter(private val listMovingHistory: ArrayList<MovingHistory>) :
    Adapter<MovingHistoryAdapter.MovingHistoryViewHolder>() {
    /** Mo ta vai tro cua MovingHistoryViewHolder trong module hien tai. */
    class MovingHistoryViewHolder(itemView: View) : ViewHolder(itemView) {
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvStartPlace: TextView = itemView.findViewById(R.id.tvStartPlace)
        val tvEndPlace: TextView = itemView.findViewById(R.id.tvEndPalce)
        val tvDistance: TextView = itemView.findViewById(R.id.tvDistace)
        val tvTimeCount: TextView = itemView.findViewById(R.id.tvTimeCount)
        val tvOverSpeed: TextView = itemView.findViewById(R.id.tvOverSpeed)
    }

    /** Xu ly nghiep vu cua ham onCreateViewHolder. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovingHistoryViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_moving_history, parent, false)
        return MovingHistoryViewHolder(view)
    }

    /** Xu ly nghiep vu cua ham getItemCount. */
    override fun getItemCount(): Int {
        return listMovingHistory.size
    }

    /** Xu ly nghiep vu cua ham onBindViewHolder. */
    override fun onBindViewHolder(holder: MovingHistoryViewHolder, position: Int) {
        val data = listMovingHistory[position]
        holder.tvTime.text = data.time + ","
        holder.tvDate.text = data.date
        holder.tvStartPlace.text = data.startPlace
        holder.tvEndPlace.text = data.endPlace
        holder.tvDistance.text = data.distance
        holder.tvTimeCount.text = data.timeCount
        holder.tvOverSpeed.text = data.overSpeed
    }
}
