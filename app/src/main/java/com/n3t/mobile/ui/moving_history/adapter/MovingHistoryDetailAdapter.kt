package com.n3t.mobile.ui.moving_history.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.n3t.mobile.R
import com.n3t.mobile.data.model.tracking.TrackingHistoryInformation
import java.text.SimpleDateFormat
import java.util.Date

/** Mo ta vai tro cua MovingHistoryDetailAdapter trong module hien tai. */
class MovingHistoryDetailAdapter(
    private val listTracking: List<ArrayList<TrackingHistoryInformation>>,
    private val onClick: (ArrayList<TrackingHistoryInformation>) -> Unit
): Adapter<MovingHistoryDetailAdapter.MovingHistoryDetailViewHolder>() {
    /** Mo ta vai tro cua MovingHistoryDetailViewHolder trong module hien tai. */
    class MovingHistoryDetailViewHolder(itemView: View) : ViewHolder(itemView) {
        val rootView: LinearLayout = itemView.findViewById(R.id.llContainer)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvStartPlace: TextView = itemView.findViewById(R.id.tvStartPlace)
        val tvEndPlace: TextView = itemView.findViewById(R.id.tvEndPlace)
    }

    /** Xu ly nghiep vu cua ham onCreateViewHolder. */
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MovingHistoryDetailViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_moving_history_detail, parent, false)
        return MovingHistoryDetailViewHolder(view)
    }

    /** Xu ly nghiep vu cua ham getItemCount. */
    override fun getItemCount(): Int {
        return listTracking.size
    }

    /** Xu ly nghiep vu cua ham onBindViewHolder. */
    override fun onBindViewHolder(holder: MovingHistoryDetailViewHolder, position: Int) {
        val data = listTracking[position]
        if (data.first().name == "unnamed"){
            holder.tvStartPlace.setText(R.string.road_unnamed)
        }else{
            holder.tvStartPlace.text = data.first().name
        }
        if (data.last().name == "unnamed"){
            holder.tvStartPlace.setText(R.string.road_unnamed)
        }else{
            holder.tvEndPlace.text = data.last().name
        }
        holder.tvTime.text = convertTimestampToHour(data.first().timestamp)

        holder.rootView.setOnClickListener {
            onClick(data)
        }
    }

    /** Xu ly nghiep vu cua ham convertTimestampToHour. */
    private fun convertTimestampToHour(timestamp: Long): String {
        val date = Date(timestamp)
        val sdf = SimpleDateFormat("HH:mm")
        return sdf.format(date)
    }
}
