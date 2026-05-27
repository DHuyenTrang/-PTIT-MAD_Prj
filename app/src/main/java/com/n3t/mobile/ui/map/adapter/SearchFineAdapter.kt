package com.n3t.mobile.ui.map.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.n3t.mobile.R

class SearchFineAdapter(private val callback : CallBackBottomSheet,private val listLicensePlate : List<String>): Adapter<SearchFineAdapter.SearchFineViewHolder>() {
    class SearchFineViewHolder(itemView: View) : ViewHolder(itemView) {
        val tvLicensePlate: TextView = itemView.findViewById(R.id.tvLicensePlate)
        val btnSearchFine: TextView = itemView.findViewById(R.id.btnSearchFine)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchFineViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_search_fine, parent, false)
        return SearchFineViewHolder(view)
    }

    override fun getItemCount(): Int {
        return listLicensePlate.size
    }

    override fun onBindViewHolder(holder: SearchFineViewHolder, position: Int) {
        val data = listLicensePlate[position]
        holder.tvLicensePlate.text = data

        holder.btnSearchFine.setOnClickListener {
            callback.onClickGetFail(position)
        }
    }
}
interface CallBackBottomSheet{
    fun onClickGetFail(position : Int)
}
