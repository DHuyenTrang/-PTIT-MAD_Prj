package com.n3t.mobile.data.model.car

/**
 * Model biểu diễn trạng thái nhập biển số trong màn hình tra cứu phạt nguội.
 *
 * Dùng để theo dõi giá trị và tính hợp lệ của biển số người dùng đang nhập
 * trước khi gửi request tra cứu lên backend.
 *
 * @property licensePlate       Chuỗi biển số hiện tại người dùng đang nhập
 *                              (ví dụ: "30A-12345"). Chưa được validate.
 * @property isLicensePlateValid Kết quả validate biển số theo các regex trong
 *                              [LicensePlateViewModel]. `true` nếu khớp ít nhất một
 *                              trong bốn pattern định dạng biển số Việt Nam;
 *                              `false` nếu định dạng sai hoặc chuỗi rỗng.
 */
data class FinePenaltyState(
    val licensePlate: String,
    val isLicensePlateValid: Boolean,
)
