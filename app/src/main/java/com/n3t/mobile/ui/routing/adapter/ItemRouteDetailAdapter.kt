package com.n3t.mobile.ui.routing.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.n3t.mobile.R
import com.n3t.mobile.data.model.place_flow.RouteOptionUiModel
import com.n3t.mobile.databinding.ItemRoutingDetailBinding
import com.n3t.mobile.utils.extensions.setSafeOnClickListener

/** Mo ta vai tro cua ItemRouteDetailAdapter trong module hien tai. */
class ItemRouteDetailAdapter(
    private val onRouteSelected: (RouteOptionUiModel) -> Unit,
) : RecyclerView.Adapter<ItemRouteDetailAdapter.ViewHolder>() {

    private val items = mutableListOf<RouteOptionUiModel>()

    /** Xu ly nghiep vu cua ham submitList. */
    fun submitList(routes: List<RouteOptionUiModel>) {
        items.clear()
        items.addAll(routes)
        notifyDataSetChanged()
    }

    /** Xu ly nghiep vu cua ham onCreateViewHolder. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRoutingDetailBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ViewHolder(binding)
    }

    /** Xu ly nghiep vu cua ham onBindViewHolder. */
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    /** Xu ly nghiep vu cua ham getItemCount. */
    override fun getItemCount(): Int = items.size

    inner class ViewHolder(
        private val binding: ItemRoutingDetailBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        /** Xu ly nghiep vu cua ham bind. */
        fun bind(item: RouteOptionUiModel) {
            binding.txtDuration.text = "${item.durationText} (${item.distanceText})"
            binding.txtDistance.text = item.label
            val backgroundRes = if (item.isSelected) {
                R.drawable.bg_route_card_selected
            } else {
                R.drawable.bg_route_card_unselected
            }
            binding.layoutRootView.setBackgroundResource(backgroundRes)
            val titleColor = if (item.isSelected) R.color.onPrimaryContainer else R.color.primary
            val bodyColor = if (item.isSelected) R.color.onPrimaryContainer else R.color.onSurfaceVariant
            binding.txtDuration.setTextColor(ContextCompat.getColor(binding.root.context, titleColor))
            binding.txtDistance.setTextColor(ContextCompat.getColor(binding.root.context, bodyColor))
            binding.layoutRootView.setSafeOnClickListener {
                onRouteSelected(item)
            }
        }
    }
}
