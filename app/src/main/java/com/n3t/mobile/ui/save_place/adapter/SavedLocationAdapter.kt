package com.n3t.mobile.ui.save_place.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.n3t.mobile.R
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel
import com.n3t.mobile.databinding.ItemSavedLocationBinding

/**
 * Adapter hiển thị danh sách địa điểm yêu thích trong RecyclerView của [SavedLocationFragment].
 *
 * Kế thừa [ListAdapter] với [DiffCallback] để tự động tính toán và animate thay đổi
 * danh sách một cách hiệu quả (chỉ update item thực sự thay đổi).
 *
 * **Hai chế độ hiển thị** (phụ thuộc [isEditMode]):
 * - **View mode** (`isEditMode = false`): Click item → callback [onItemClick] → điều hướng đến [RoutingActivity].
 * - **Edit mode** (`isEditMode = true`): Click item → callback [onItemClick] → mở [SavedLocationEditBottomSheet].
 *   Hành động phân nhánh được xử lý bởi [SavedLocationFragment], không phải adapter.
 *
 * **Divider**: Đường phân cách giữa các item được hiển thị cho tất cả item
 * NGOẠI TRỪ item cuối cùng trong danh sách (tránh đường kẻ thừa ở cuối card).
 *
 * @param onItemClick Callback được gọi khi user nhấn vào một item.
 *                    Nhận [PlaceDetailUiModel] của item đó làm tham số.
 *                    Logic phân nhánh (view/edit) được xử lý bởi Fragment.
 */
class SavedLocationAdapter(
    private val onItemClick: (PlaceDetailUiModel) -> Unit
) : ListAdapter<PlaceDetailUiModel, SavedLocationAdapter.ViewHolder>(DiffCallback()) {

    /**
     * Cờ trạng thái chế độ chỉnh sửa.
     *
     * Khi được gán giá trị mới, tự động gọi [notifyDataSetChanged] để toàn bộ
     * danh sách được redraw với trạng thái mới. Mặc định là `false` (view mode).
     *
     * Được thay đổi từ [SavedLocationFragment.toggleEditMode].
     */
    var isEditMode: Boolean = false
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    /**
     * Tạo ViewHolder mới bằng cách inflate layout `item_saved_location`.
     * Sử dụng [ItemSavedLocationBinding] (ViewBinding) để truy cập View an toàn.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSavedLocationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    /**
     * Bind dữ liệu của item tại [position] vào ViewHolder.
     * Truyền `isLast = true` cho item cuối cùng để ẩn đường divider.
     */
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), position == itemCount - 1)
    }

    /**
     * ViewHolder hiển thị một địa điểm yêu thích trong danh sách.
     *
     * @property binding Binding của layout `item_saved_location`.
     */
    inner class ViewHolder(private val binding: ItemSavedLocationBinding) : RecyclerView.ViewHolder(binding.root) {

        /**
         * Bind dữ liệu [item] vào các View của layout.
         *
         * - Icon bookmark được hiển thị cố định cho tất cả địa điểm yêu thích.
         * - Tên địa điểm và địa chỉ được hiển thị từ [PlaceDetailUiModel].
         * - Divider ẩn cho item cuối cùng ([isLast] = true) để tránh đường kẻ thừa.
         * - Click listener gọi [onItemClick] với item hiện tại;
         *   Fragment quyết định hành động dựa trên [isEditMode].
         *
         * @param item   Dữ liệu địa điểm cần hiển thị.
         * @param isLast `true` nếu đây là item cuối cùng trong danh sách.
         */
        fun bind(item: PlaceDetailUiModel, isLast: Boolean) {
            binding.ivIcon.setImageResource(R.drawable.ic_bookmark)
            binding.tvNamePlace.text = item.name
            binding.tvNameLocation.text = item.formattedAddress

            // Ẩn divider cho item cuối cùng để tránh đường kẻ thừa ở cuối card
            binding.divider.visibility = if (isLast) View.GONE else View.VISIBLE

            // Click action phân nhánh view/edit được xử lý hoàn toàn ở Fragment
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    /**
     * Callback so sánh hiệu quả hai danh sách [PlaceDetailUiModel] trong [ListAdapter].
     *
     * Giúp RecyclerView chỉ redraw những item thực sự thay đổi thay vì redraw toàn bộ list,
     * cải thiện hiệu năng khi thêm/xóa/cập nhật địa điểm.
     */
    class DiffCallback : DiffUtil.ItemCallback<PlaceDetailUiModel>() {

        /**
         * Kiểm tra hai item có đại diện cho cùng một địa điểm hay không.
         * So sánh bằng [PlaceDetailUiModel.placeId] (định danh duy nhất từ backend).
         *
         * @return `true` nếu cùng placeId (cùng địa điểm, dù nội dung có thể khác).
         */
        override fun areItemsTheSame(oldItem: PlaceDetailUiModel, newItem: PlaceDetailUiModel): Boolean {
            return oldItem.placeId == newItem.placeId
        }

        /**
         * Kiểm tra nội dung hiển thị của hai item có giống nhau hay không.
         * Dùng so sánh `equals` của data class (so sánh tất cả các trường).
         *
         * Chỉ được gọi khi [areItemsTheSame] trả về `true`.
         *
         * @return `true` nếu tất cả các trường đều giống nhau (không cần redraw item này).
         */
        override fun areContentsTheSame(oldItem: PlaceDetailUiModel, newItem: PlaceDetailUiModel): Boolean {
            return oldItem == newItem
        }
    }
}
