package com.n3t.mobile.ui.map.widgets

import android.app.Dialog
import android.content.Context
import android.text.Editable
import android.text.InputFilter
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.n3t.mobile.R
import android.text.TextWatcher
import com.n3t.mobile.data.model.api_util.whenLeftRight
import com.n3t.mobile.databinding.BottomSheetAddLicensePlateBinding
import com.n3t.mobile.databinding.BottomSheetSearchFineDetailBinding
import com.n3t.mobile.databinding.WidgetSearchFineBinding
import com.n3t.mobile.ui.map.adapter.CallBackBottomSheet
import com.n3t.mobile.ui.map.adapter.CallBackDeleteLicensePlate
import com.n3t.mobile.ui.map.adapter.LicensePlateAdapter
import com.n3t.mobile.ui.map.adapter.SearchFineAdapter
import com.n3t.mobile.ui.map.adapter.SearchFineDetailAdapter
import com.n3t.mobile.view_model.license_plate.LicensePlateViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.java.KoinJavaComponent.inject

/** Mo ta vai tro cua SearchFineWidget trong module hien tai. */
class SearchFineWidget(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayoutCompat(context, attrs), CallBackBottomSheet, CallBackDeleteLicensePlate {

    var binding: WidgetSearchFineBinding =
        WidgetSearchFineBinding.inflate(LayoutInflater.from(context), this, true)
    private val licensePlateViewModel by inject<LicensePlateViewModel>(LicensePlateViewModel::class.java)
    
    private var searchFineAdapter = SearchFineAdapter(this, emptyList())
    private var licensePlateAdapter = LicensePlateAdapter(emptyList(), this)
    private var searchFineDetailAdapter = SearchFineDetailAdapter(emptyList())
    
    private val owner get() = context as? LifecycleOwner
    var bindingDialog: BottomSheetAddLicensePlateBinding = BottomSheetAddLicensePlateBinding.inflate(LayoutInflater.from(context))
    private var currentDialog: BottomSheetDialog? = null

    init {
        bindingDialog.tvError.visibility = View.GONE
    }

    /** Xu ly nghiep vu cua ham setUpData. */
    fun setUpData() {
        listenLiveData()
        listenAppEvent()
    }

    /** Xu ly nghiep vu cua ham listenLiveData. */
    private fun listenLiveData() {
        owner?.lifecycleScope?.launch {
            licensePlateViewModel.licensePlates.collectLatest { plates ->
                updateViewVisibility(plates)
                licensePlateAdapter = LicensePlateAdapter(plates, this@SearchFineWidget)
                binding.widgetSessionAddSearchFine.rycAddLicensePlate.adapter = licensePlateAdapter
                searchFineAdapter = SearchFineAdapter(this@SearchFineWidget, plates)
                binding.widgetSessionSearchFine.rycSearchFine.adapter = searchFineAdapter
            }
        }

        owner?.lifecycleScope?.launch {
            licensePlateViewModel.responseAddLicensePlateResult.collectLatest { response ->
                response?.whenLeftRight(
                    { failure ->
                        bindingDialog.tvError.text = failure.message ?: "Có lỗi xảy ra"
                        bindingDialog.tvError.visibility = View.VISIBLE
                    }, {
                        bindingDialog.tvError.text = context.getString(R.string.success)
                        bindingDialog.tvError.visibility = View.VISIBLE
                        licensePlateViewModel.resetAddResult()
                        
                        binding.widgetSessionAddSearchFine.root.visibility = View.GONE
                        binding.widgetSessionSearchFine.root.visibility = View.VISIBLE
                        bindingDialog.edtAddLicensePlate.text?.clear()
                        binding.widgetSessionSearchFineBlank.root.visibility = View.GONE
                        
                        currentDialog?.dismiss()
                    }
                )
            }
        }

        owner?.lifecycleScope?.launch {
            licensePlateViewModel.message.collectLatest { msg ->
                msg?.let {
                    Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                    licensePlateViewModel.clearMessage()
                }
            }
        }

        owner?.lifecycleScope?.launch {
            licensePlateViewModel.responseDeleteLicensePlate.collectLatest { result ->
                result?.whenLeftRight(
                    {
                        Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                    }, {
                        licensePlateViewModel.resetDeleteResult()
                    }
                )
            }
        }
    }

    /** Xu ly nghiep vu cua ham listenAppEvent. */
    private fun listenAppEvent() {
        val widgetSessionSearchFine = binding.widgetSessionSearchFine
        val widgetSessionAddSearchFine = binding.widgetSessionAddSearchFine
        val widgetSessionSearchFineBlank = binding.widgetSessionSearchFineBlank

        widgetSessionAddSearchFine.btnDone.setOnClickListener {
            widgetSessionSearchFine.root.visibility = View.VISIBLE
            widgetSessionAddSearchFine.root.visibility = View.GONE
            searchFineAdapter = SearchFineAdapter(this, licensePlateViewModel.licensePlates.value)
            widgetSessionSearchFine.rycSearchFine.adapter = searchFineAdapter

            if (licensePlateViewModel.licensePlates.value.isEmpty()) {
                widgetSessionSearchFineBlank.root.visibility = View.VISIBLE
                widgetSessionSearchFine.root.visibility = View.GONE
            }
        }

        val dialog = BottomSheetDialog(context)
        currentDialog = dialog
        dialog.setCancelable(true)
        if (bindingDialog.root.parent != null) {
            (bindingDialog.root.parent as? android.view.ViewGroup)?.removeView(bindingDialog.root)
        }
        dialog.setContentView(bindingDialog.root)
        val bottomSheetDialog = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        val dialogBehavior = bottomSheetDialog?.let { BottomSheetBehavior.from(it) }

        bindingDialog.edtAddLicensePlate.post {
            bindingDialog.edtAddLicensePlate.requestFocus()
            val imm = bindingDialog.edtAddLicensePlate.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showSoftInput(bindingDialog.edtAddLicensePlate, InputMethodManager.SHOW_IMPLICIT)
        }

        val customTextEightChar = object : TextWatcher {
            /** Xu ly nghiep vu cua ham beforeTextChanged. */
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            /** Xu ly nghiep vu cua ham onTextChanged. */
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) {
                val textStr = bindingDialog.edtAddLicensePlate.text.toString()
                val regex = ".*[a-z].*".toRegex()
                if (textStr.matches(regex)) {
                    bindingDialog.edtAddLicensePlate.setText(textStr.uppercase())
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }
                if (text?.length == 4 && text[3].isDigit()) {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 3) + "-" + text.substring(3)))
                    bindingDialog.edtAddLicensePlate.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(10))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                } else if (text?.length == 5 && text[3].isLetter() && text[4] != '-' && text[3] != '-' && text[2] != '-') {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 4) + "-" + text.substring(4)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                } else if (text?.length == 10 && text[3].isLetter() && text[8] != '.' && text[7] != '.' && text[6] != '.' && text[5] != '.') {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 8) + "." + text.substring(8)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                } else if (text?.length == 9 && text[4].isDigit() && text[7] != '.' && text[6] != '.' && text[5] != '.') {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 7) + "." + text.substring(7)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                } else if (text?.length == 9 && text[7] == '.' && text[4].isDigit()) {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 7) + text.substring(8)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                } else if (text?.length == 10 && text[8] == '.' && text[3].isLetter()) {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 8) + text.substring(9)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }
            }
            /** Xu ly nghiep vu cua ham afterTextChanged. */
            override fun afterTextChanged(s: Editable?) {}
        }

        dialog.setOnDismissListener {
            bindingDialog.edtAddLicensePlate.text?.clear()
            bindingDialog.tvError.visibility = View.GONE
        }

        bindingDialog.edtAddLicensePlate.addTextChangedListener(customTextEightChar)

        bindingDialog.ivCloseBottomSheetAdd.setOnClickListener {
            dialog.dismiss()
            if (licensePlateViewModel.licensePlates.value.isEmpty()) {
                widgetSessionSearchFineBlank.root.visibility = View.VISIBLE
            }
        }

        bindingDialog.btnAddLicensePlateBottom.setOnClickListener {
            if (bindingDialog.edtAddLicensePlate.length() == 0) {
                bindingDialog.tvError.setText(R.string.no_blank_license_plate)
                bindingDialog.tvError.visibility = View.VISIBLE
            } else if (!bindingDialog.edtAddLicensePlate.text.toString().matches(licensePlateViewModel.regexPattern)
                && !bindingDialog.edtAddLicensePlate.text.toString().matches(licensePlateViewModel.regexPattern2)
                && !bindingDialog.edtAddLicensePlate.text.toString().matches(licensePlateViewModel.regexPattern3)
                && !bindingDialog.edtAddLicensePlate.text.toString().matches(licensePlateViewModel.regexPattern4)
            ) {
                bindingDialog.tvError.setText(R.string.incorrect_format)
                bindingDialog.tvError.visibility = View.VISIBLE
            } else {
                bindingDialog.tvError.visibility = View.GONE
                licensePlateViewModel.addLicensePlate(bindingDialog.edtAddLicensePlate.text.toString())
            }
        }

        widgetSessionSearchFineBlank.btnAddLicensePlateBlank.setOnClickListener {
            dialogBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
            dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            dialog.show()
        }
        
        widgetSessionAddSearchFine.btnAddLicensePlate.setOnClickListener {
            dialogBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
            dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            dialog.show()
        }

        widgetSessionAddSearchFine.btnClearLicensePlate.setOnClickListener {
            val d = Dialog(context)
            d.setContentView(R.layout.dialog_clear_license_plate)
            d.window?.setBackgroundDrawableResource(R.drawable.bg_dialog_delete_saved_location)
            val btnCancel = d.findViewById<Button>(R.id.btnCancel)
            val btnDelete = d.findViewById<Button>(R.id.btnDelete)

            btnCancel.setOnClickListener { d.dismiss() }
            btnDelete.setOnClickListener {
                licensePlateViewModel.deleteLicensePlate(licensePlateViewModel.licensePlates.value.toList())
                d.dismiss()
            }
            d.show()
        }

        widgetSessionSearchFine.btnEdit.setOnClickListener {
            widgetSessionSearchFine.root.visibility = View.GONE
            widgetSessionAddSearchFine.root.visibility = View.VISIBLE
        }
    }

    /** Xu ly nghiep vu cua ham onClickGetFail. */
    override fun onClickGetFail(position: Int) {
        val dialog = BottomSheetDialog(context)
        val detailBinding = BottomSheetSearchFineDetailBinding.inflate(LayoutInflater.from(context), this, false)
        dialog.setContentView(detailBinding.root)
        dialog.window?.setBackgroundDrawableResource(R.drawable.rounded_bottom_sheet_dialog)
        val bottomSheetDialog = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        val dialogBehavior = bottomSheetDialog?.let { BottomSheetBehavior.from(it) }

        val plate = licensePlateViewModel.licensePlates.value.getOrNull(position) ?: ""
        licensePlateViewModel.licensePlatesQuery(plate)
        dialogBehavior?.state = BottomSheetBehavior.STATE_EXPANDED

        owner?.lifecycleScope?.launch {
            licensePlateViewModel.isLoading.collectLatest { loading ->
                if (loading) {
                    detailBinding.pgLoading.visibility = View.VISIBLE
                    detailBinding.rycFineDetail.visibility = View.GONE
                    detailBinding.llNoHaveFine.visibility = View.GONE
                    detailBinding.llNoViolationRecords.visibility = View.GONE
                } else {
                    val haveFine = licensePlateViewModel.haveFine.value
                    if (!haveFine) {
                        detailBinding.llNoHaveFine.visibility = View.VISIBLE
                        detailBinding.pgLoading.visibility = View.GONE
                        detailBinding.rycFineDetail.visibility = View.GONE
                        detailBinding.llNoViolationRecords.visibility = View.GONE
                    } else {
                        val queryList = licensePlateViewModel.licensePlatesQuery.value
                        if (queryList.isEmpty()) {
                            detailBinding.pgLoading.visibility = View.GONE
                            detailBinding.rycFineDetail.visibility = View.GONE
                            detailBinding.llNoHaveFine.visibility = View.GONE
                            detailBinding.llNoViolationRecords.visibility = View.VISIBLE
                        } else {
                            detailBinding.pgLoading.visibility = View.GONE
                            detailBinding.rycFineDetail.visibility = View.VISIBLE
                            detailBinding.llNoHaveFine.visibility = View.GONE
                            detailBinding.llNoViolationRecords.visibility = View.GONE
                        }
                    }
                }
            }
        }

        owner?.lifecycleScope?.launch {
            licensePlateViewModel.licensePlatesQuery.collectLatest {
                it?.let { model ->
                    searchFineDetailAdapter = SearchFineDetailAdapter(model)
                    detailBinding.rycFineDetail.adapter = searchFineDetailAdapter
                }
            }
        }

        detailBinding.tvLicensePlate.text = plate
        detailBinding.btnCloseBottom.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    /** Xu ly nghiep vu cua ham clickDelete. */
    override fun clickDelete(position: Int) {
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.dialog_delete_license_plate)
        dialog.window?.setBackgroundDrawableResource(R.drawable.bg_dialog_delete_saved_location)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnDelete = dialog.findViewById<Button>(R.id.btnDelete)

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnDelete.setOnClickListener {
            val plate = licensePlateViewModel.licensePlates.value.getOrNull(position)
            if (plate != null) {
                licensePlateViewModel.deleteLicensePlate(listOf(plate))
            }
            dialog.dismiss()
        }
        dialog.show()
    }

    /** Xu ly nghiep vu cua ham updateViewVisibility. */
    private fun updateViewVisibility(data: List<String>?) {
        bindingDialog.tvError.visibility = View.GONE

        if (data.isNullOrEmpty()) {
            binding.widgetSessionSearchFineBlank.root.visibility = View.VISIBLE
            binding.widgetSessionSearchFine.root.visibility = View.GONE
            binding.widgetSessionAddSearchFine.root.visibility = View.GONE
        } else {
            binding.widgetSessionSearchFineBlank.root.visibility = View.GONE
            binding.widgetSessionSearchFine.root.visibility = View.VISIBLE
            binding.widgetSessionAddSearchFine.root.visibility = View.GONE
        }
    }
}
