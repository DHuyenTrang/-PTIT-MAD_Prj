package com.n3t.mobile.ui.search.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.n3t.mobile.core.widgets.GofaCellCustom
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel
import com.n3t.mobile.databinding.ItemSearchPlaceRecentBinding

/** Mo ta vai tro cua RecentSearchAdapter trong module hien tai. */
class RecentSearchAdapter(
    private val onItemClick: (PlaceDetailUiModel) -> Unit
) : ListAdapter<PlaceDetailUiModel, RecentSearchAdapter.ViewHolder>(DiffCallback()) {

    /** Xu ly nghiep vu cua ham onCreateViewHolder. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSearchPlaceRecentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    /** Xu ly nghiep vu cua ham onBindViewHolder. */
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemSearchPlaceRecentBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        /** Xu ly nghiep vu cua ham bind. */
        fun bind(item: PlaceDetailUiModel) {
            val cell = binding.root as? GofaCellCustom
            cell?.apply {
                setTitle(item.name)
                setSubtitle(item.formattedAddress)
                setOnClickListener { onItemClick(item) }
            }
        }
    }

    /** Mo ta vai tro cua DiffCallback trong module hien tai. */
    class DiffCallback : DiffUtil.ItemCallback<PlaceDetailUiModel>() {
        /** Xu ly nghiep vu cua ham areItemsTheSame. */
        override fun areItemsTheSame(oldItem: PlaceDetailUiModel, newItem: PlaceDetailUiModel): Boolean {
            return oldItem.placeId == newItem.placeId
        }

        /** Xu ly nghiep vu cua ham areContentsTheSame. */
        override fun areContentsTheSame(oldItem: PlaceDetailUiModel, newItem: PlaceDetailUiModel): Boolean {
            return oldItem == newItem
        }
    }
}
