package com.n3t.mobile.ui.routing.widgets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/** Mo ta vai tro cua BottomSheetSearchWaypoint trong module hien tai. */
class BottomSheetSearchWaypoint : BottomSheetDialogFragment() {
    /** Xu ly nghiep vu cua ham onCreateView. */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return View(inflater.context)
    }
}
