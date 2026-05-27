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

/**
 * Custom View hiển thị giao diện quản lý biển số xe và tra cứu phạt nguội.
 *
 * Widget này được nhúng trực tiếp vào layout màn hình bản đồ và quản lý
 * toàn bộ luồng tương tác liên quan đến biển số xe, bao gồm:
 *
 * **Ba trạng thái giao diện chính** (hiển thị lần lượt trong `binding`):
 * 1. **Blank state** (`widgetSessionSearchFineBlank`): Hiển thị khi user chưa có biển số nào.
 *    Chứa nút "Thêm biển số" để mở bottom sheet nhập biển.
 * 2. **Search Fine state** (`widgetSessionSearchFine`): Hiển thị danh sách biển số dưới dạng
 *    thẻ để tra cứu phạt nguội. Có nút "Sửa" để chuyển sang chế độ quản lý.
 * 3. **Manage state** (`widgetSessionAddSearchFine`): Chế độ quản lý biển số – hiển thị
 *    danh sách với nút xóa từng biển và nút "Xóa tất cả".
 *
 * **Quan hệ ViewModel**: [LicensePlateViewModel] được inject qua Koin (không phải
 * truyền qua constructor) để Widget có thể tự quản lý state mà không cần Activity/Fragment
 * làm trung gian.
 *
 * **Vòng đời**: Widget lấy [LifecycleOwner] từ Context (Activity/Fragment chứa Widget)
 * để collect StateFlow một cách an toàn với vòng đời.
 *
 * **Cách sử dụng**:
 * ```kotlin
 * // Trong Fragment hoặc Activity:
 * binding.searchFineWidget.setUpData()
 * ```
 *
 * @param context Context của Activity/Fragment chứa Widget.
 * @param attrs   AttributeSet từ XML layout (nếu khai báo trong XML).
 */
class SearchFineWidget(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayoutCompat(context, attrs), CallBackBottomSheet, CallBackDeleteLicensePlate {

    /** Binding của layout chính của Widget (`widget_search_fine.xml`). */
    var binding: WidgetSearchFineBinding =
        WidgetSearchFineBinding.inflate(LayoutInflater.from(context), this, true)

    /** ViewModel quản lý biển số và phạt nguội, inject qua Koin. */
    private val licensePlateViewModel by inject<LicensePlateViewModel>(LicensePlateViewModel::class.java)

    /** Adapter hiển thị danh sách biển số ở chế độ tra cứu (search fine mode). */
    private var searchFineAdapter = SearchFineAdapter(this, emptyList())

    /** Adapter hiển thị danh sách biển số ở chế độ quản lý (với nút xóa từng biển). */
    private var licensePlateAdapter = LicensePlateAdapter(emptyList(), this)

    /** Adapter hiển thị chi tiết vi phạm trong bottom sheet kết quả tra cứu. */
    private var searchFineDetailAdapter = SearchFineDetailAdapter(emptyList())

    /**
     * LifecycleOwner lấy từ Context của Widget.
     * Dùng để collect StateFlow đúng vòng đời, tránh leak khi Activity/Fragment bị destroy.
     */
    private val owner get() = context as? LifecycleOwner

    /** Binding của bottom sheet nhập biển số mới (`bottom_sheet_add_license_plate.xml`). */
    var bindingDialog: BottomSheetAddLicensePlateBinding =
        BottomSheetAddLicensePlateBinding.inflate(LayoutInflater.from(context))

    /** Tham chiếu đến bottom sheet nhập biển số đang mở (null nếu chưa mở). */
    private var currentDialog: BottomSheetDialog? = null

    init {
        // Ẩn thông báo lỗi ban đầu trong bottom sheet nhập biển số
        bindingDialog.tvError.visibility = View.GONE
    }

    /**
     * Khởi tạo Widget bằng cách bắt đầu observe LiveData và gắn sự kiện cho các nút.
     *
     * Phải được gọi từ Activity/Fragment sau khi Widget được attach vào cây View:
     * ```kotlin
     * binding.searchFineWidget.setUpData()
     * ```
     *
     * Gọi [listenLiveData] để bắt đầu observe StateFlow từ ViewModel,
     * và [listenAppEvent] để gắn tất cả sự kiện click/dismiss.
     */
    fun setUpData() {
        listenLiveData()
        listenAppEvent()
    }

    /**
     * Bắt đầu observe các StateFlow từ [LicensePlateViewModel] và cập nhật UI tương ứng.
     *
     * Bốn luồng được collect song song trong [LifecycleOwner.lifecycleScope]:
     *
     * 1. **[licensePlates]**: Khi danh sách biển số thay đổi →
     *    - Cập nhật trạng thái hiển thị (blank / search / manage) qua [updateViewVisibility].
     *    - Tạo lại [LicensePlateAdapter] và [SearchFineAdapter] với dữ liệu mới.
     *    - Gán adapter mới cho các RecyclerView tương ứng.
     *
     * 2. **[responseAddLicensePlateResult]**: Khi kết quả thêm biển số trả về →
     *    - Thất bại: Hiển thị thông báo lỗi trong `tvError` của bottom sheet.
     *    - Thành công: Hiển thị "Thêm thành công" → đóng bottom sheet → chuyển về chế độ xem.
     *
     * 3. **[message]**: Khi có thông báo cần hiển thị Toast → hiển thị và xóa thông báo.
     *
     * 4. **[responseDeleteLicensePlate]**: Khi kết quả xóa biển số trả về →
     *    - Thất bại: Hiển thị Toast lỗi.
     *    - Thành công: Reset state xóa (danh sách đã được cập nhật local trong ViewModel).
     */
    private fun listenLiveData() {
        // Observe danh sách biển số – cập nhật toàn bộ UI khi có thay đổi
        owner?.lifecycleScope?.launch {
            licensePlateViewModel.licensePlates.collectLatest { plates ->
                updateViewVisibility(plates)
                licensePlateAdapter = LicensePlateAdapter(plates, this@SearchFineWidget)
                binding.widgetSessionAddSearchFine.rycAddLicensePlate.adapter = licensePlateAdapter
                searchFineAdapter = SearchFineAdapter(this@SearchFineWidget, plates)
                binding.widgetSessionSearchFine.rycSearchFine.adapter = searchFineAdapter
            }
        }

        // Observe kết quả thêm biển số từ API POST /v5/api/car/add
        owner?.lifecycleScope?.launch {
            licensePlateViewModel.responseAddLicensePlateResult.collectLatest { response ->
                response?.whenLeftRight(
                    { failure ->
                        // Thất bại: Hiển thị thông báo lỗi ngay trong bottom sheet
                        bindingDialog.tvError.text = failure.message ?: "Có lỗi xảy ra"
                        bindingDialog.tvError.visibility = View.VISIBLE
                    }, {
                        // Thành công: Thông báo, đóng bottom sheet, chuyển về chế độ xem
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

        // Observe thông báo Toast từ ViewModel
        owner?.lifecycleScope?.launch {
            licensePlateViewModel.message.collectLatest { msg ->
                msg?.let {
                    Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                    licensePlateViewModel.clearMessage()
                }
            }
        }

        // Observe kết quả xóa biển số từ API POST /v5/api/car/deleteLicensePlate
        owner?.lifecycleScope?.launch {
            licensePlateViewModel.responseDeleteLicensePlate.collectLatest { result ->
                result?.whenLeftRight(
                    {
                        // Thất bại: Hiển thị thông báo lỗi
                        Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                    }, {
                        // Thành công: Danh sách local đã được cập nhật trong ViewModel
                        licensePlateViewModel.resetDeleteResult()
                    }
                )
            }
        }
    }

    /**
     * Gắn tất cả sự kiện click và xử lý tương tác người dùng cho các nút trong Widget.
     *
     * **Sự kiện được xử lý**:
     *
     * - **btnDone** (Xong trong chế độ quản lý): Ẩn manage view, hiện search fine view.
     *   Nếu danh sách rỗng sau khi xóa, hiện blank state.
     *
     * - **Bottom sheet thêm biển số** (BottomSheetDialog):
     *   - Tự động chuyển chữ thường → hoa trong input.
     *   - Auto format biển số khi nhập (tự thêm dấu `-` và `.` đúng vị trí).
     *   - Xóa nội dung và ẩn lỗi khi dismiss.
     *
     * - **btnAddLicensePlateBottom** (Xác nhận thêm biển số):
     *   - Validate biển số rỗng → hiển thị lỗi.
     *   - Validate định dạng biển số theo bốn regex pattern trong ViewModel.
     *   - Nếu hợp lệ: gọi [LicensePlateViewModel.addLicensePlate] → API POST /v5/api/car/add.
     *
     * - **btnAddLicensePlateBlank / btnAddLicensePlate**: Mở bottom sheet nhập biển số.
     *
     * - **btnClearLicensePlate** (Xóa tất cả): Hiển thị dialog xác nhận →
     *   nếu xác nhận: gọi [LicensePlateViewModel.deleteLicensePlate] với toàn bộ danh sách.
     *
     * - **btnEdit** (chuyển sang chế độ quản lý): Ẩn search fine view, hiện manage view.
     */
    private fun listenAppEvent() {
        val widgetSessionSearchFine = binding.widgetSessionSearchFine
        val widgetSessionAddSearchFine = binding.widgetSessionAddSearchFine
        val widgetSessionSearchFineBlank = binding.widgetSessionSearchFineBlank

        // Nút "Xong" trong chế độ quản lý: quay về chế độ xem danh sách biển số
        widgetSessionAddSearchFine.btnDone.setOnClickListener {
            widgetSessionSearchFine.root.visibility = View.VISIBLE
            widgetSessionAddSearchFine.root.visibility = View.GONE
            searchFineAdapter = SearchFineAdapter(this, licensePlateViewModel.licensePlates.value)
            widgetSessionSearchFine.rycSearchFine.adapter = searchFineAdapter

            // Nếu đã xóa hết biển số, chuyển về blank state
            if (licensePlateViewModel.licensePlates.value.isEmpty()) {
                widgetSessionSearchFineBlank.root.visibility = View.VISIBLE
                widgetSessionSearchFine.root.visibility = View.GONE
            }
        }

        // Khởi tạo bottom sheet nhập biển số mới
        val dialog = BottomSheetDialog(context)
        currentDialog = dialog
        dialog.setCancelable(true)

        // Đảm bảo bindingDialog chưa được attach vào ViewGroup khác
        if (bindingDialog.root.parent != null) {
            (bindingDialog.root.parent as? android.view.ViewGroup)?.removeView(bindingDialog.root)
        }
        dialog.setContentView(bindingDialog.root)

        val bottomSheetDialog = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        val dialogBehavior = bottomSheetDialog?.let { BottomSheetBehavior.from(it) }

        // Tự động hiển thị bàn phím khi bottom sheet mở
        bindingDialog.edtAddLicensePlate.post {
            bindingDialog.edtAddLicensePlate.requestFocus()
            val imm = bindingDialog.edtAddLicensePlate.context
                .getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showSoftInput(bindingDialog.edtAddLicensePlate, InputMethodManager.SHOW_IMPLICIT)
        }

        /**
         * TextWatcher tự động định dạng biển số khi user nhập.
         *
         * **Logic định dạng** (áp dụng theo từng độ dài chuỗi):
         * - Tự động chuyển chữ thường → hoa (biển số Việt Nam dùng chữ in hoa).
         * - Vị trí 4 (ký tự thứ 4 là số): Thêm dấu `-` tách mã tỉnh khỏi số biển.
         *   Ví dụ: "30A1" → "30A-1" (biển dạng cũ).
         * - Vị trí 5 (ký tự thứ 5 là chữ cái, không phải `-`): Thêm dấu `-` tách mã tỉnh.
         *   Ví dụ: "30AB1" → "30AB-1" (biển dạng mới).
         * - Vị trí 10 (biển dạng mới 5 số): Thêm dấu `.` phân cách nhóm số cuối.
         *   Ví dụ: "30AB-1234" → "30AB-123.4" → xử lý tiếp.
         * - Vị trí 9 (biển dạng cũ 5 số): Thêm dấu `.` tương tự.
         * - Xử lý trường hợp user xóa dấu `.` vừa được thêm tự động.
         */
        val customTextEightChar = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            /**
             * Xử lý auto-format biển số theo từng trạng thái độ dài chuỗi.
             * Tự động thêm dấu `-` và `.` đúng vị trí định dạng biển số Việt Nam.
             */
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) {
                val textStr = bindingDialog.edtAddLicensePlate.text.toString()

                // Chuyển tất cả chữ thường thành hoa (biển số Việt Nam in hoa)
                val regex = ".*[a-z].*".toRegex()
                if (textStr.matches(regex)) {
                    bindingDialog.edtAddLicensePlate.setText(textStr.uppercase())
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }

                // Vị trí 4: Ký tự thứ 4 là số → thêm dấu '-' (biển dạng cũ: "30A-")
                if (text?.length == 4 && text[3].isDigit()) {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 3) + "-" + text.substring(3)))
                    bindingDialog.edtAddLicensePlate.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(10))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }
                // Vị trí 5: Ký tự thứ 5 là chữ cái (không phải '-') → thêm dấu '-' (biển dạng mới: "30AB-")
                else if (text?.length == 5 && text[3].isLetter() && text[4] != '-' && text[3] != '-' && text[2] != '-') {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 4) + "-" + text.substring(4)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }
                // Vị trí 10: Biển dạng mới 5 số chưa có dấu '.' → thêm dấu '.' (ví dụ: "30AB-123.45")
                else if (text?.length == 10 && text[3].isLetter() && text[8] != '.' && text[7] != '.' && text[6] != '.' && text[5] != '.') {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 8) + "." + text.substring(8)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }
                // Vị trí 9: Biển dạng cũ 5 số chưa có dấu '.' → thêm dấu '.' (ví dụ: "30A-123.45")
                else if (text?.length == 9 && text[4].isDigit() && text[7] != '.' && text[6] != '.' && text[5] != '.') {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 7) + "." + text.substring(7)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }
                // Xử lý khi user xóa dấu '.' vừa được auto-insert (biển dạng cũ)
                else if (text?.length == 9 && text[7] == '.' && text[4].isDigit()) {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 7) + text.substring(8)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }
                // Xử lý khi user xóa dấu '.' vừa được auto-insert (biển dạng mới)
                else if (text?.length == 10 && text[8] == '.' && text[3].isLetter()) {
                    bindingDialog.edtAddLicensePlate.setText((text.substring(0, 8) + text.substring(9)))
                    bindingDialog.edtAddLicensePlate.setSelection(bindingDialog.edtAddLicensePlate.length())
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        // Xóa nội dung input và ẩn lỗi khi bottom sheet bị đóng
        dialog.setOnDismissListener {
            bindingDialog.edtAddLicensePlate.text?.clear()
            bindingDialog.tvError.visibility = View.GONE
        }

        bindingDialog.edtAddLicensePlate.addTextChangedListener(customTextEightChar)

        // Nút đóng bottom sheet (X icon) – không thêm biển số
        bindingDialog.ivCloseBottomSheetAdd.setOnClickListener {
            dialog.dismiss()
            if (licensePlateViewModel.licensePlates.value.isEmpty()) {
                widgetSessionSearchFineBlank.root.visibility = View.VISIBLE
            }
        }

        // Nút "Thêm biển số" trong bottom sheet – validate và gọi API thêm
        bindingDialog.btnAddLicensePlateBottom.setOnClickListener {
            if (bindingDialog.edtAddLicensePlate.length() == 0) {
                // Lỗi: Biển số không được để trống
                bindingDialog.tvError.setText(R.string.no_blank_license_plate)
                bindingDialog.tvError.visibility = View.VISIBLE
            } else if (
                !bindingDialog.edtAddLicensePlate.text.toString().matches(licensePlateViewModel.regexPattern) &&
                !bindingDialog.edtAddLicensePlate.text.toString().matches(licensePlateViewModel.regexPattern2) &&
                !bindingDialog.edtAddLicensePlate.text.toString().matches(licensePlateViewModel.regexPattern3) &&
                !bindingDialog.edtAddLicensePlate.text.toString().matches(licensePlateViewModel.regexPattern4)
            ) {
                // Lỗi: Định dạng biển số không hợp lệ (không khớp bất kỳ pattern nào)
                bindingDialog.tvError.setText(R.string.incorrect_format)
                bindingDialog.tvError.visibility = View.VISIBLE
            } else {
                // Hợp lệ: Ẩn lỗi và gọi API POST /v5/api/car/add
                bindingDialog.tvError.visibility = View.GONE
                licensePlateViewModel.addLicensePlate(bindingDialog.edtAddLicensePlate.text.toString())
            }
        }

        // Nút "Thêm biển số" trong blank state (khi chưa có biển số nào)
        widgetSessionSearchFineBlank.btnAddLicensePlateBlank.setOnClickListener {
            dialogBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
            dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            dialog.show()
        }

        // Nút "Thêm biển số" trong chế độ quản lý (manage mode)
        widgetSessionAddSearchFine.btnAddLicensePlate.setOnClickListener {
            dialogBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
            dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            dialog.show()
        }

        // Nút "Xóa tất cả biển số" – hiển thị dialog xác nhận trước khi xóa
        widgetSessionAddSearchFine.btnClearLicensePlate.setOnClickListener {
            val d = Dialog(context)
            d.setContentView(R.layout.dialog_clear_license_plate)
            d.window?.setBackgroundDrawableResource(R.drawable.bg_dialog_delete_saved_location)
            val btnCancel = d.findViewById<Button>(R.id.btnCancel)
            val btnDelete = d.findViewById<Button>(R.id.btnDelete)

            btnCancel.setOnClickListener { d.dismiss() }
            btnDelete.setOnClickListener {
                // Xóa toàn bộ biển số qua API POST /v5/api/car/deleteLicensePlate
                licensePlateViewModel.deleteLicensePlate(licensePlateViewModel.licensePlates.value.toList())
                d.dismiss()
            }
            d.show()
        }

        // Nút "Sửa" trong chế độ xem – chuyển sang chế độ quản lý biển số
        widgetSessionSearchFine.btnEdit.setOnClickListener {
            widgetSessionSearchFine.root.visibility = View.GONE
            widgetSessionAddSearchFine.root.visibility = View.VISIBLE
        }
    }

    /**
     * Xử lý khi user nhấn vào một biển số để xem kết quả tra cứu phạt nguội.
     *
     * Implement [CallBackBottomSheet.onClickGetFail].
     *
     * **Luồng**:
     * 1. Mở BottomSheetDialog hiển thị biển số đang tra cứu.
     * 2. Gọi [LicensePlateViewModel.licensePlatesQuery] để tra cứu phạt nguội.
     * 3. Observe [LicensePlateViewModel.isLoading] để điều khiển hiển thị ProgressBar.
     * 4. Khi kết quả trả về, phân nhánh hiển thị dựa trên [LicensePlateViewModel.haveFine]
     *    và [LicensePlateViewModel.licensePlatesQuery]:
     *    - `haveFine = false`: Hiển thị "Không tìm thấy biển số".
     *    - `haveFine = true` + danh sách rỗng: Hiển thị "Không có vi phạm".
     *    - `haveFine = true` + danh sách có phần tử: Hiển thị RecyclerView chi tiết vi phạm.
     *
     * **Lưu ý**: Hiện tại [licensePlatesQuery] đang dùng mock data. Khi tích hợp API thật,
     * chỉ cần cập nhật ViewModel – Widget không cần thay đổi.
     *
     * @param position Vị trí biển số trong danh sách [LicensePlateViewModel.licensePlates].
     */
    override fun onClickGetFail(position: Int) {
        val dialog = BottomSheetDialog(context)
        val detailBinding = BottomSheetSearchFineDetailBinding.inflate(LayoutInflater.from(context), this, false)
        dialog.setContentView(detailBinding.root)
        dialog.window?.setBackgroundDrawableResource(R.drawable.rounded_bottom_sheet_dialog)
        val bottomSheetDialog = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        val dialogBehavior = bottomSheetDialog?.let { BottomSheetBehavior.from(it) }

        val plate = licensePlateViewModel.licensePlates.value.getOrNull(position) ?: ""

        // Kích hoạt tra cứu phạt nguội cho biển số tại vị trí này
        licensePlateViewModel.licensePlatesQuery(plate)
        dialogBehavior?.state = BottomSheetBehavior.STATE_EXPANDED

        // Observe trạng thái loading và kết quả tra cứu để cập nhật UI bottom sheet
        owner?.lifecycleScope?.launch {
            licensePlateViewModel.isLoading.collectLatest { loading ->
                if (loading) {
                    // Đang tra cứu: hiện loading spinner
                    detailBinding.pgLoading.visibility = View.VISIBLE
                    detailBinding.rycFineDetail.visibility = View.GONE
                    detailBinding.llNoHaveFine.visibility = View.GONE
                    detailBinding.llNoViolationRecords.visibility = View.GONE
                } else {
                    val haveFine = licensePlateViewModel.haveFine.value
                    if (!haveFine) {
                        // Không tìm thấy biển số trong hệ thống
                        detailBinding.llNoHaveFine.visibility = View.VISIBLE
                        detailBinding.pgLoading.visibility = View.GONE
                        detailBinding.rycFineDetail.visibility = View.GONE
                        detailBinding.llNoViolationRecords.visibility = View.GONE
                    } else {
                        val queryList = licensePlateViewModel.licensePlatesQuery.value
                        if (queryList.isEmpty()) {
                            // Tìm thấy biển số nhưng không có vi phạm nào
                            detailBinding.pgLoading.visibility = View.GONE
                            detailBinding.rycFineDetail.visibility = View.GONE
                            detailBinding.llNoHaveFine.visibility = View.GONE
                            detailBinding.llNoViolationRecords.visibility = View.VISIBLE
                        } else {
                            // Có vi phạm: hiển thị danh sách chi tiết
                            detailBinding.pgLoading.visibility = View.GONE
                            detailBinding.rycFineDetail.visibility = View.VISIBLE
                            detailBinding.llNoHaveFine.visibility = View.GONE
                            detailBinding.llNoViolationRecords.visibility = View.GONE
                        }
                    }
                }
            }
        }

        // Observe danh sách vi phạm và cập nhật RecyclerView chi tiết
        owner?.lifecycleScope?.launch {
            licensePlateViewModel.licensePlatesQuery.collectLatest {
                it?.let { model ->
                    searchFineDetailAdapter = SearchFineDetailAdapter(model)
                    detailBinding.rycFineDetail.adapter = searchFineDetailAdapter
                }
            }
        }

        // Hiển thị biển số đang tra cứu trong tiêu đề bottom sheet
        detailBinding.tvLicensePlate.text = plate
        detailBinding.btnCloseBottom.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    /**
     * Xử lý yêu cầu xóa một biển số tại vị trí [position] trong danh sách.
     *
     * Implement [CallBackDeleteLicensePlate.clickDelete].
     *
     * Hiển thị dialog xác nhận trước khi xóa để tránh xóa nhầm. Sau khi user xác nhận:
     * - Lấy biển số tại [position] từ [LicensePlateViewModel.licensePlates].
     * - Gọi [LicensePlateViewModel.deleteLicensePlate] → API POST /v5/api/car/deleteLicensePlate.
     *
     * @param position Vị trí biển số trong danh sách cần xóa.
     */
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
                // Gọi API xóa biển số này khỏi tài khoản user
                licensePlateViewModel.deleteLicensePlate(listOf(plate))
            }
            dialog.dismiss()
        }
        dialog.show()
    }

    /**
     * Cập nhật trạng thái hiển thị của Widget dựa trên độ dài danh sách biển số.
     *
     * Đồng thời reset thông báo lỗi trong bottom sheet (ẩn `tvError`) để
     * tránh hiển thị lỗi cũ khi user mở lại bottom sheet sau khi đã thêm/xóa biển số.
     *
     * **Logic hiển thị**:
     * - Danh sách rỗng (`data == null || data.isEmpty()`):
     *   → Hiển thị blank state (`widgetSessionSearchFineBlank`).
     *   → Ẩn search fine và manage state.
     * - Danh sách có phần tử:
     *   → Hiển thị search fine state (`widgetSessionSearchFine`).
     *   → Ẩn blank và manage state.
     *
     * @param data Danh sách biển số hiện tại. Null hoặc rỗng → blank state.
     */
    private fun updateViewVisibility(data: List<String>?) {
        // Reset lỗi trong bottom sheet khi dữ liệu thay đổi
        bindingDialog.tvError.visibility = View.GONE

        if (data.isNullOrEmpty()) {
            // Chưa có biển số → hiển thị hướng dẫn thêm biển số
            binding.widgetSessionSearchFineBlank.root.visibility = View.VISIBLE
            binding.widgetSessionSearchFine.root.visibility = View.GONE
            binding.widgetSessionAddSearchFine.root.visibility = View.GONE
        } else {
            // Đã có biển số → hiển thị danh sách để tra cứu phạt nguội
            binding.widgetSessionSearchFineBlank.root.visibility = View.GONE
            binding.widgetSessionSearchFine.root.visibility = View.VISIBLE
            binding.widgetSessionAddSearchFine.root.visibility = View.GONE
        }
    }
}
