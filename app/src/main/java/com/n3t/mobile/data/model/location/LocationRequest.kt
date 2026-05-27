package com.n3t.mobile.data.model.location

import com.google.gson.annotations.SerializedName

/**
 * Request body gửi lên backend khi lưu một địa điểm (yêu thích hoặc lịch sử tìm kiếm).
 *
 * Được sử dụng cho hai endpoint:
 * - `POST /v5/api/location/favorite` – Thêm địa điểm vào danh sách yêu thích.
 * - `POST /v5/api/location/history`  – Lưu lịch sử tìm kiếm của người dùng.
 *
 * Tất cả các trường đều bắt buộc; backend sẽ liên kết bản ghi với user hiện tại
 * thông qua JWT token trong header Authorization.
 *
 * @property name     Tên hiển thị của địa điểm (ví dụ: "Học viện Bưu chính Viễn thông").
 * @property address  Địa chỉ đầy đủ dạng text (ví dụ: "122 Hoàng Quốc Việt, Hà Nội").
 * @property latitude Vĩ độ (WGS84), dùng để vẽ marker trên bản đồ và tính khoảng cách.
 * @property longitude Kinh độ (WGS84), dùng để vẽ marker trên bản đồ và tính khoảng cách.
 */
data class LocationRequest(
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)
