package com.n3t.mobile.ui.moving_history.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.RecyclerView
import com.n3t.mobile.core.widgets.getBorderType
import com.n3t.mobile.databinding.ItemSelectChangeSpeedBinding
import com.n3t.mobile.utils.Constants
import com.n3t.mobile.utils.extensions.toKmCount

/** Mo ta vai tro cua ItemSelectChangeSpeedAdapter trong module hien tai. */
class ItemSelectChangeSpeedAdapter(
    val changeSpeedLiveData: MutableLiveData<Int>,
) : RecyclerView.Adapter<ItemSelectChangeSpeedAdapter.ItemSelectChangeSpeedViewHolder>() {
    /** Xu ly nghiep vu cua ham onCreateViewHolder. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemSelectChangeSpeedViewHolder {
        val binding =
            ItemSelectChangeSpeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return ItemSelectChangeSpeedViewHolder(binding)
    }

    /** Xu ly nghiep vu cua ham onBindViewHolder. */
    override fun onBindViewHolder(holder: ItemSelectChangeSpeedViewHolder, position: Int) {
        holder.bind()
    }

    /** Xu ly nghiep vu cua ham getItemCount. */
    override fun getItemCount(): Int {
        return Constants.PLAYBACK_CHANGE_SPEED.size
    }

    inner class ItemSelectChangeSpeedViewHolder(private val binding: ItemSelectChangeSpeedBinding) :
        RecyclerView.ViewHolder(binding.root) {
        /** Xu ly nghiep vu cua ham bind. */
        fun bind() {
            val item = Constants.PLAYBACK_CHANGE_SPEED[adapterPosition]

            binding.root.setTitle("${item}x")
            val borderType = getBorderType(adapterPosition, Constants.PLAYBACK_CHANGE_SPEED.size)
            binding.root.setBorderType(borderType)

            val isCheck = changeSpeedLiveData.value == item
            binding.root.setArrowIconEnable(isCheck)

            binding.root.setOnClickListener {
                changeSpeedLiveData.value = item
                notifyDataSetChanged()
            }
        }
    }
}
