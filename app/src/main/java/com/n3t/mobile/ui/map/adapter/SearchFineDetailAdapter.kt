package com.n3t.mobile.ui.map.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.n3t.mobile.R
import com.n3t.mobile.data.model.car.TrafficInfoModel

/** Mo ta vai tro cua SearchFineDetailAdapter trong module hien tai. */
class SearchFineDetailAdapter(private val trafficInfoModels: List<TrafficInfoModel>) :
    RecyclerView.Adapter<SearchFineDetailAdapter.SearchFineDetailViewHolder>() {

    /** Mo ta vai tro cua SearchFineDetailViewHolder trong module hien tai. */
    class SearchFineDetailViewHolder(itemView: View) : ViewHolder(itemView) {
        val tvLicensePlateColor: TextView = itemView.findViewById(R.id.tvLicenseColor)
        val tvAddressPenalty: TextView = itemView.findViewById(R.id.tvAddressPenalty)
        val tvAction: TextView = itemView.findViewById(R.id.tvAction)
        val tvAddrProcessPenalty: TextView = itemView.findViewById(R.id.tvAddrProcessPenalty)
        val btnStatusNotFined: Button = itemView.findViewById(R.id.btnStatusNotFined)
        val btnStatusFined: Button = itemView.findViewById(R.id.btnStatusFined)
        val btnIconStatus: Button = itemView.findViewById(R.id.btnIconStatus)
        val btnIconStatusChecked: Button = itemView.findViewById(R.id.btnIconStatusChecked)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val phone: TextView = itemView.findViewById(R.id.tvPhone)
        val processPenalty: TextView = itemView.findViewById(R.id.tvProcessPenalty)
    }

    /** Xu ly nghiep vu cua ham onCreateViewHolder. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchFineDetailViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_fine_detail, parent, false)
        return SearchFineDetailViewHolder(view)
    }

    /** Xu ly nghiep vu cua ham getItemCount. */
    override fun getItemCount(): Int {
        return trafficInfoModels.size
    }

    /** Xu ly nghiep vu cua ham onBindViewHolder. */
    override fun onBindViewHolder(holder: SearchFineDetailViewHolder, position: Int) {
        val data = trafficInfoModels[position]
        
        holder.tvLicensePlateColor.text = "" 
        
        holder.tvAction.text = data.violationType ?: ""
        holder.tvAddressPenalty.text = data.violationLocation ?: ""
        holder.tvAddrProcessPenalty.text = data.resolutionAgency ?: ""
        holder.processPenalty.text = data.resolutionAgency ?: ""
        holder.phone.setText(R.string.no_phone_number)

        holder.tvDate.text = data.violationTime ?: ""
        
        val isFined = data.status != "Chưa xử phạt"

        if (!isFined) {
            holder.btnStatusNotFined.visibility = View.VISIBLE
            holder.btnStatusFined.visibility = View.GONE
            holder.btnIconStatus.visibility = View.VISIBLE
            holder.btnIconStatusChecked.visibility = View.GONE
        } else {
            holder.btnStatusNotFined.visibility = View.GONE
            holder.btnStatusFined.visibility = View.VISIBLE
            holder.btnIconStatus.visibility = View.GONE
            holder.btnIconStatusChecked.visibility = View.VISIBLE
        }
    }
}
