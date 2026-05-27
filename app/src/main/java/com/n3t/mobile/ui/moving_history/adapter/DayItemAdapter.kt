package com.n3t.mobile.ui.moving_history.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.n3t.mobile.R
import com.n3t.mobile.utils.TimeUtils
import com.n3t.mobile.view_model.moving_history.MovingHistoryViewModel
import java.util.Date
import java.util.Locale

/** Mo ta vai tro cua DayItemAdapter trong module hien tai. */
class DayItemAdapter(
    private val movingHistoryViewModel: MovingHistoryViewModel,
): RecyclerView.Adapter<DayItemAdapter.DayItemViewHolder>() {
    // List of date in week from current date
    private val dateInWeek = TimeUtils.getDatesOfWeek(System.currentTimeMillis())

    /** Xu ly nghiep vu cua ham onCreateViewHolder. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayItemViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val view = layoutInflater.inflate(R.layout.gofa_day_item, parent, false)

        val parentWidth = parent.measuredWidth
        var parentPadding = parent.paddingLeft + parent.paddingRight
        view.layoutParams.width = (parentWidth - parentPadding) / dateInWeek.count()

        return DayItemViewHolder(view)
    }

    /** Xu ly nghiep vu cua ham getItemCount. */
    override fun getItemCount(): Int {
        return dateInWeek.count()
    }

    /** Xu ly nghiep vu cua ham onBindViewHolder. */
    override fun onBindViewHolder(holder: DayItemViewHolder, position: Int) {
        val date = dateInWeek[position]

        holder.dayItem.setOnClickListener {
            movingHistoryViewModel.setDateSelected(TimeUtils.dateToTimeInMillis(date))
        }

        holder.txtDayInWeek.text = convertDayInWeek(date)
        holder.txtDay.text = TimeUtils.formatDate(date, "dd")

        val itemDate = TimeUtils.formatDate(date, "dd/MM/yyyy")
        val dateSelected = movingHistoryViewModel.dateSelected.value ?: System.currentTimeMillis()
        val itemSelected = TimeUtils.formatDate(dateSelected, "dd/MM/yyyy")
        val currentDate = TimeUtils.formatDate(System.currentTimeMillis(), "dd/MM/yyyy")

        when (itemDate) {
            itemSelected -> {
                holder.txtDay.setTextColor(holder.itemView.context.getColor(R.color.onPrimary))
                holder.txtDay.background = holder.itemView.context.getDrawable(R.drawable.bg_selected_date)
            }
            currentDate -> {
                holder.txtDay.setTextColor(holder.itemView.context.getColor(R.color.primary))
                holder.txtDay.background = holder.itemView.context.getDrawable(R.drawable.bg_current_date)
            }
            else -> {
                holder.txtDay.setTextColor(holder.itemView.context.getColor(R.color.onSurface))
                holder.txtDay.background = null
            }
        }
    }

    /** Xu ly nghiep vu cua ham convertDayInWeek. */
    private fun convertDayInWeek(date: Date): String {
        return when (TimeUtils.formatDateWithLocale(date, "EEE", Locale.US)) {
            "Mon" -> "T2"
            "Tue" -> "T3"
            "Wed" -> "T4"
            "Thu" -> "T5"
            "Fri" -> "T6"
            "Sat" -> "T7"
            "Sun" -> "CN"
            else -> ""
        }
    }

    inner class DayItemViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
        val dayItem: View = itemView.findViewById(R.id.dayItem)
        val txtDayInWeek: TextView = itemView.findViewById(R.id.txtDayInWeek)
        val txtDay: TextView = itemView.findViewById(R.id.txtDay)
    }
}
