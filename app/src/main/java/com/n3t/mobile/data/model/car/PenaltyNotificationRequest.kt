package com.n3t.mobile.data.model.car

import com.google.gson.annotations.SerializedName

/**
 * Request body dùng để bật/tắt tính năng thông báo phạt nguội cho người dùng.
 *
 * Khi [enablePenaltyNotification] = `true`, hệ thống backend sẽ định kỳ tra cứu
 * danh sách biển số của user (bảng `user_license_plate`) và gửi push notification
 * nếu phát hiện vi phạm mới chưa được thông báo trước đó.
 *
 * Khi [enablePenaltyNotification] = `false`, tính năng thông báo bị tắt và backend
 * sẽ không thực hiện tra cứu tự động cho user đó nữa.
 *
 * **Lưu ý bảo mật**: Dữ liệu biển số xe là thông tin cá nhân nhạy cảm.
 * Không ghi log request/response này ra console hoặc file log trong môi trường production.
 *
 * @property enablePenaltyNotification `true` để bật thông báo phạt nguội;
 *                                     `false` để tắt thông báo phạt nguội.
 */
data class PenaltyNotificationRequest(
    @SerializedName("enable_penalty_notification") val enablePenaltyNotification: Boolean,
)
