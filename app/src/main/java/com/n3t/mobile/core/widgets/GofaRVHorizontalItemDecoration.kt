package com.n3t.mobile.core.widgets

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/** Mo ta vai tro cua GofaRVHorizontalItemDecoration trong module hien tai. */
class GofaRVHorizontalItemDecoration(
    private val space: Int = 0,
    private val margin: Int = 0,
    private val ignoreMarginTop: Boolean = false,
    private val ignoreMarginBottom: Boolean = false,
    private val ignoreMarginStart: Boolean = false,
    private val ignoreMarginEnd: Boolean = false,
) : RecyclerView.ItemDecoration() {
    /** Xu ly nghiep vu cua ham getItemOffsets. */
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        super.getItemOffsets(outRect, view, parent, state)
        val position = parent.getChildAdapterPosition(view)

        if (position == 0 && !ignoreMarginStart) {
            outRect.left = margin
        } else if (position > 0)  {
            outRect.left = space
        }

        if ((position == parent.adapter!!.itemCount - 1) && !ignoreMarginEnd) {
            outRect.right = margin
        }

        if (!ignoreMarginTop) {
            outRect.top = margin
        }

        if (!ignoreMarginBottom) {
            outRect.bottom = margin
        }
    }
}
