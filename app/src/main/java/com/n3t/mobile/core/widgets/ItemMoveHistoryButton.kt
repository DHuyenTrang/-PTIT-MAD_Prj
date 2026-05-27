package com.n3t.mobile.core.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.content.res.ResourcesCompat
import com.n3t.mobile.R
import com.n3t.mobile.databinding.ItemMoveHistoryButtonBinding

/** Mo ta vai tro cua ItemMoveHistoryButton trong module hien tai. */
class ItemMoveHistoryButton(
    context : Context,
    attrs : AttributeSet? = null,
): LinearLayoutCompat(context, attrs) {
    private var binding: ItemMoveHistoryButtonBinding? = null
    private var itemType = 0

    init {
        binding = ItemMoveHistoryButtonBinding.inflate(LayoutInflater.from(context), this, true)

        val attributes = context.obtainStyledAttributes(attrs, R.styleable.GofaItemMoveHistoryButton)

        try {
            val title = attributes.getString(R.styleable.GofaItemMoveHistoryButton_title)
            itemType = attributes.getInt(R.styleable.GofaItemMoveHistoryButton_itemType, 0)

            setupUI(title ?: "")
        } finally {
            attributes.recycle()
        }
    }

    /** Xu ly nghiep vu cua ham setupUI. */
    private fun setupUI(title: String) {
        when (itemType) {
            0 -> {
                binding?.let {
                    it.ivIcon.setImageResource(R.drawable.ic_distance)
                    it.tvTitle.text = title
                    it.tvSubtitle.text = resources.getString(R.string.distance)
                }
            }
            1 -> {
                binding?.let {
                    it.ivIcon.setImageResource(R.drawable.ic_history)
                    it.tvTitle.text = title
                    it.tvSubtitle.text = resources.getString(R.string.duration)
                }
            }
            2 -> {
                binding?.let {
                    it.ivIcon.setImageResource(R.drawable.ic_car)
                    it.tvTitle.text = "$title km/h"
                    it.tvSubtitle.text = resources.getString(R.string.speed)
                }
            }
            3 -> {
                binding?.let {
                    val isWaring = title.toInt() > 0
                    it.ivIcon.setImageResource(R.drawable.ic_warning)
                    it.ivIcon.imageTintList = ResourcesCompat.getColorStateList(resources, if (isWaring) R.color.error else R.color.onSurface, null)
                    it.tvTitle.text = "$title ${resources.getString(R.string.time)}"
                    it.tvTitle.setTextColor(ResourcesCompat.getColorStateList(resources, if (isWaring) R.color.error else R.color.onSurface, null))
                    it.tvSubtitle.text = resources.getString(R.string.over_speed)
                }
            }
        }
    }

    /** Xu ly nghiep vu cua ham setTitle. */
    fun setTitle(title: String) {
        setupUI(title)
    }
}
