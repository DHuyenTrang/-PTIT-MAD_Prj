package com.n3t.mobile.ui.moving_history.widget

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.MutableLiveData
import com.n3t.mobile.ui.moving_history.adapter.ItemSelectChangeSpeedAdapter
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.n3t.mobile.databinding.BottomSheetChangeSpeedBinding

/** Mo ta vai tro cua BottomSheetChangeSpeed trong module hien tai. */
class BottomSheetChangeSpeed(
    private val currentSpeed: Int,
    private val onSelectedSpeed: (Int) -> Unit
) : BottomSheetDialogFragment() {
    private var _binding: BottomSheetChangeSpeedBinding? = null
    private lateinit var changeSpeedLiveData: MutableLiveData<Int>

    /** Xu ly nghiep vu cua ham onCreateView. */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = BottomSheetChangeSpeedBinding.inflate(inflater, container, false)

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

        changeSpeedLiveData = MutableLiveData(currentSpeed)
        setupUI()
        listenAppEvent()
    }

    /** Xu ly nghiep vu cua ham setupUI. */
    private fun setupUI() {
        val itemSelectChangeSpeedAdapter = ItemSelectChangeSpeedAdapter(changeSpeedLiveData)
        _binding?.let { binding ->
            binding.rvChangeSpeed.adapter = itemSelectChangeSpeedAdapter
        }
    }

    /** Xu ly nghiep vu cua ham listenAppEvent. */
    private fun listenAppEvent() {
        _binding?.let { binding ->
            binding.btnClose.setOnClickListener {
                dismiss()
            }

            binding.btnDone.setOnClickListener {
                onSelectedSpeed(changeSpeedLiveData.value ?: 1)
                dismiss()
            }
        }
    }
}
