package com.n3t.mobile.ui.moving_history.widget

import android.content.Context
import android.content.Intent
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.PagerSnapHelper
import com.n3t.mobile.R
import com.n3t.mobile.core.widgets.GofaRVHorizontalItemDecoration
import com.n3t.mobile.databinding.WidgetSessionMovingHistoryBinding
import com.n3t.mobile.databinding.WidgetSessionPlaceTypeBinding
import com.n3t.mobile.ui.moving_history.MoveHistoryActivity
import com.n3t.mobile.utils.extensions.dpToPx
import com.n3t.mobile.utils.extensions.setSafeOnClickListener
import com.n3t.mobile.view_model.moving_history.MoveHistoryListenViewModel
import org.koin.java.KoinJavaComponent.inject

/** Mo ta vai tro cua MoveHistory trong module hien tai. */
class MoveHistory(
    context: Context,
    attrs: AttributeSet
) : ConstraintLayout(context, attrs) {
    var binding: WidgetSessionMovingHistoryBinding
    private val snapHelper = PagerSnapHelper()
    private val moveHistoryListenViewModel by inject<MoveHistoryListenViewModel>(
        MoveHistoryListenViewModel::class.java
    )

    init {
        binding =
            WidgetSessionMovingHistoryBinding.inflate(LayoutInflater.from(context), this, true)
    }

    /** Xu ly nghiep vu cua ham setUpData. */
    fun setUpData() {
        snapHelper.attachToRecyclerView(binding.rycMovingHistory)
        val itemDecoration = GofaRVHorizontalItemDecoration(
            8.dpToPx(),
            resources.getDimensionPixelSize(R.dimen.activity_padding_horizontal),
            ignoreMarginTop = true,
            ignoreMarginBottom = true
        )
        binding.rycMovingHistory.addItemDecoration(itemDecoration)

        listenAppEvent()
    }

    /** Xu ly nghiep vu cua ham listenAppEvent. */
    private fun listenAppEvent() {
        binding.ctTitle.setSafeOnClickListener {
            if (moveHistoryListenViewModel.isClick.value == true) {
                val intent = Intent(context, MoveHistoryActivity::class.java)
                context.startActivity(intent)
                moveHistoryListenViewModel.isClick.value = false
            }
        }
        binding.btnMoveHistory.setSafeOnClickListener {
            if (moveHistoryListenViewModel.isClick.value == true) {
                val intent = Intent(context, MoveHistoryActivity::class.java)
                context.startActivity(intent)
                moveHistoryListenViewModel.isClick.value = false
            }
        }
    }

    /** Xu ly nghiep vu cua ham refreshTheme. */
    fun refreshTheme() {
        val currentAdapter = binding.rycMovingHistory.adapter
        snapHelper.attachToRecyclerView(null)
        this.removeAllViews()
        binding = WidgetSessionMovingHistoryBinding.inflate(LayoutInflater.from(context), this, true)

        setUpData()
        if (currentAdapter != null) {
            binding.rycMovingHistory.adapter = currentAdapter
            currentAdapter.notifyDataSetChanged()
        }
    }
}
