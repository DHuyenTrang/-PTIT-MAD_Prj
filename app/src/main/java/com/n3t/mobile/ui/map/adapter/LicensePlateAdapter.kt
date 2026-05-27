package com.n3t.mobile.ui.map.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.n3t.mobile.R

/**
 * Adapter hiển thị danh sách biển số xe trong chế độ quản lý (edit mode) của [SearchFineWidget].
 *
 * Được dùng trong section `widgetSessionAddSearchFine` – khi user nhấn nút "Sửa" để
 * chuyển từ chế độ xem sang chế độ quản lý biển số. Mỗi item hiển thị:
 * - Biển số xe (ví dụ: "30A-12345").
 * - Nút "Xóa" để xóa từng biển số riêng lẻ.
 *
 * Sự kiện xóa được truyền về [SearchFineWidget] qua interface [CallBackDeleteLicensePlate].
 * [SearchFineWidget] implement interface này và gọi [LicensePlateViewModel.deleteLicensePlate].
 *
 * **Lưu ý**: Adapter này không dùng [androidx.recyclerview.widget.ListAdapter] (không có DiffUtil)
 * vì danh sách biển số thường ngắn (< 10 item) và được thay mới hoàn toàn sau mỗi cập nhật.
 *
 * @param listLicensePlate Danh sách biển số xe hiện tại của user (dạng String).
 * @param callback         Interface callback để thông báo sự kiện xóa về [SearchFineWidget].
 */
class LicensePlateAdapter(
    private val listLicensePlate: List<String>,
    private val callback: CallBackDeleteLicensePlate
) : Adapter<LicensePlateAdapter.LicensePlateViewHolder>() {

    /**
     * ViewHolder chứa các View của một item biển số xe trong chế độ quản lý.
     *
     * @property tvEditLicensePlate  TextView hiển thị biển số xe (ví dụ: "30A-12345").
     * @property btnDeleteLicensePlate Button "Xóa" để xóa biển số tại vị trí này.
     */
    class LicensePlateViewHolder(itemView: View) : ViewHolder(itemView) {
        val tvEditLicensePlate: TextView = itemView.findViewById(R.id.tvDeleteLicensePlate)
        val btnDeleteLicensePlate: Button = itemView.findViewById(R.id.btnDeleteLicensePlate)
    }

    /**
     * Inflate layout `item_add_license_plate` và tạo ViewHolder mới.
     * Layout này có TextView cho biển số và Button xóa.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LicensePlateViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_add_license_plate, parent, false)
        return LicensePlateViewHolder(view)
    }

    /**
     * Trả về số lượng biển số trong danh sách để RecyclerView biết cần render bao nhiêu item.
     */
    override fun getItemCount(): Int {
        return listLicensePlate.size
    }

    /**
     * Bind dữ liệu biển số tại [position] vào ViewHolder.
     *
     * - Hiển thị chuỗi biển số (ví dụ: "30A-12345") lên TextView.
     * - Gắn sự kiện click cho nút "Xóa": gọi [CallBackDeleteLicensePlate.clickDelete]
     *   với vị trí hiện tại. [SearchFineWidget] sẽ hiển thị dialog xác nhận xóa trước
     *   khi thực sự gọi API xóa.
     *
     * @param holder   ViewHolder cần được bind dữ liệu.
     * @param position Vị trí của item trong danh sách.
     */
    override fun onBindViewHolder(holder: LicensePlateViewHolder, position: Int) {
        val data: String = listLicensePlate[position]
        holder.tvEditLicensePlate.text = data
        holder.btnDeleteLicensePlate.setOnClickListener {
            // Thông báo cho Widget về yêu cầu xóa tại vị trí này
            callback.clickDelete(position)
        }
    }
}

/**
 * Interface callback để [LicensePlateAdapter] thông báo sự kiện xóa biển số về caller.
 *
 * Được implement bởi [SearchFineWidget]. Khi user nhấn nút "Xóa" trên một item,
 * Widget nhận callback này, hiển thị dialog xác nhận, và sau khi user xác nhận
 * mới gọi [LicensePlateViewModel.deleteLicensePlate].
 */
interface CallBackDeleteLicensePlate {

    /**
     * Được gọi khi user nhấn nút "Xóa" trên một item biển số.
     *
     * @param position Vị trí trong [LicensePlateAdapter.listLicensePlate] của biển số cần xóa.
     *                 Dùng vị trí này để lấy biển số tương ứng:
     *                 `licensePlates.value.getOrNull(position)`.
     */
    fun clickDelete(position: Int)
}
