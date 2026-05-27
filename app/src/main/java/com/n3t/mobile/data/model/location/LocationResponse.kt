package com.n3t.mobile.data.model.location

import com.google.gson.annotations.SerializedName

/**
 * Model ánh xạ dữ liệu địa điểm trả về từ backend.
 *
 * Được sử dụng khi parse response của hai endpoint:
 * - `GET /v5/api/location/favorite` – Danh sách địa điểm yêu thích.
 * - `GET /v5/api/location/recent`   – Danh sách địa điểm đã tìm kiếm gần đây.
 *
 * Response từ server có dạng `ApiResponse<List<LocationResponse>>`,
 * trong đó trường `data` chứa danh sách các đối tượng này.
 *
 * Tất cả các trường (trừ [id]) có thể nullable vì backend có thể trả về
 * bản ghi chưa đầy đủ thông tin (ví dụ: địa điểm cũ chưa có tọa độ).
 *
 * @property id        ID duy nhất của bản ghi trong CSDL (bảng `favorite_location` hoặc `search_history`).
 *                     Dùng để xác định bản ghi khi cần xóa hoặc cập nhật.
 * @property name      Tên hiển thị của địa điểm; có thể null nếu chưa được lưu.
 * @property address   Địa chỉ đầy đủ dạng text; có thể null nếu chưa được geocode.
 * @property latitude  Vĩ độ (WGS84); null nếu tọa độ chưa được lưu.
 * @property longitude Kinh độ (WGS84); null nếu tọa độ chưa được lưu.
 */
data class LocationResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?
)
