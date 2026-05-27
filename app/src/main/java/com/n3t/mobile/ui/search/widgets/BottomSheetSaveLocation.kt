package com.n3t.mobile.ui.search.widgets

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.n3t.mobile.databinding.BottomSheetSaveLocationBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/** Mo ta vai tro cua BottomSheetSaveLocation trong module hien tai. */
class BottomSheetSaveLocation : BottomSheetDialogFragment() {
    private var _binding: BottomSheetSaveLocationBinding? = null

    /** Xu ly nghiep vu cua ham onCreateView. */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = BottomSheetSaveLocationBinding.inflate(inflater, container, false)
        return _binding!!.root
    }

    /** Xu ly nghiep vu cua ham onCreateDialog. */
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        return dialog
    }

    /** Xu ly nghiep vu cua ham onViewCreated. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }
}
