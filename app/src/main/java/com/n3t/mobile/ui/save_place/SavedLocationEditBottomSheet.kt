package com.n3t.mobile.ui.save_place

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel
import com.n3t.mobile.databinding.BottomSheetEditSavedLocationBinding

/**
 * Bottom Sheet hiển thị các tùy chọn quản lý cho một địa điểm đã lưu.
 *
 * Được mở từ [SavedLocationFragment] khi user nhấn vào một địa điểm trong chế độ chỉnh sửa
 * (edit mode). Hiển thị tên địa điểm và hai hành động:
 * - **Chỉnh sửa**: Mở [SearchToSavedLocationFragment] để chọn địa điểm khác thay thế.
 * - **Xóa**: Xóa địa điểm khỏi danh sách và cập nhật local storage.
 *
 * Sử dụng callback pattern (lambda) thay vì ViewModel trực tiếp để tái sử dụng
 * component linh hoạt hơn; logic xử lý được để ở [SavedLocationFragment].
 *
 * **Hiển thị**:
 * ```kotlin
 * SavedLocationEditBottomSheet(
 *     place = selectedPlace,
 *     onEdit = { (activity as SavePlaceActivity).openSearchToSave() },
 *     onDelete = { viewModel.deletePlace(it) }
 * ).show(childFragmentManager, SavedLocationEditBottomSheet.TAG)
 * ```
 *
 * @property place    Địa điểm đang được thao tác. Tên sẽ hiển thị trong tiêu đề bottom sheet.
 * @property onEdit   Callback được gọi khi user nhấn nút "Chỉnh sửa". Nhận [PlaceDetailUiModel]
 *                    của địa điểm hiện tại làm tham số.
 * @property onDelete Callback được gọi khi user nhấn nút "Xóa". Nhận [PlaceDetailUiModel]
 *                    cần xóa làm tham số.
 */
class SavedLocationEditBottomSheet(
    private val place: PlaceDetailUiModel,
    private val onEdit: (PlaceDetailUiModel) -> Unit,
    private val onDelete: (PlaceDetailUiModel) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetEditSavedLocationBinding? = null

    /** Binding an toàn, chỉ truy cập khi View đang tồn tại. */
    private val binding get() = _binding!!

    /** Inflate layout bottom sheet. */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetEditSavedLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Cấu hình nội dung và các nút hành động của bottom sheet sau khi View được tạo.
     *
     * Các sự kiện:
     * - **Tiêu đề**: Hiển thị tên địa điểm. Fallback về "Địa điểm" nếu tên null.
     * - **Đóng (btnClose / btnDone)**: Đóng bottom sheet, không thực hiện hành động.
     * - **Chỉnh sửa (btnEditLocation)**: Gọi callback [onEdit] với [place], sau đó đóng sheet.
     * - **Xóa (btnDeleteLocation)**: Gọi callback [onDelete] với [place], sau đó đóng sheet.
     *   [SavedLocationFragment] sẽ xử lý xóa và hiển thị Toast xác nhận.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hiển thị tên địa điểm làm tiêu đề bottom sheet
        binding.tvTitle.text = place.name ?: "Địa điểm"

        // Nút đóng không thực hiện hành động nào
        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnDone.setOnClickListener { dismiss() }

        // Nút chỉnh sửa: mở màn hình tìm kiếm để thay thế địa điểm này
        binding.btnEditLocation.setOnClickListener {
            onEdit(place)
            dismiss()
        }

        // Nút xóa: xóa địa điểm và đóng bottom sheet
        binding.btnDeleteLocation.setOnClickListener {
            onDelete(place)
            dismiss()
        }
    }

    /**
     * Hủy binding khi View bị destroy để tránh memory leak.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /** Tag dùng để nhận dạng bottom sheet trong FragmentManager. */
        const val TAG = "SavedLocationEditBottomSheet"
    }
}
