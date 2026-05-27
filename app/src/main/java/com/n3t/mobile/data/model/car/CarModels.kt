package com.n3t.mobile.data.model.car

import com.google.gson.annotations.SerializedName

/**
 * Request body dùng để tra cứu thông tin phạt nguội theo danh sách biển số xe.
 *
 * Gọi tới endpoint: `POST /api/license-plate/query`
 *
 * Backend (hoặc service trung gian) sẽ dùng danh sách biển số này để truy vấn
 * hệ thống dữ liệu phạt nguội của Cục CSGT và trả về danh sách [TrafficInfoModel].
 *
 * @property licensePlates Danh sách biển số xe cần tra cứu
 *                         (ví dụ: `["30A-12345", "51B1-234.56"]`).
 *                         Có thể tra cứu nhiều biển số trong một lần gọi.
 */
data class LookupLicensePlateRequest(
    @SerializedName("license_plates") val licensePlates: List<String>,
)

/**
 * Model chứa thông tin một vi phạm giao thông (phạt nguội) của một biển số xe.
 *
 * Đây là phần tử trong danh sách trả về từ endpoint `POST /api/license-plate/query`.
 * Mỗi đối tượng tương ứng với một lần vi phạm được ghi nhận.
 *
 * Tất cả các trường đều nullable vì dữ liệu phụ thuộc vào hệ thống bên ngoài;
 * có thể trả về null nếu thông tin chưa được nhập đầy đủ.
 *
 * @property licensePlate      Biển số xe vi phạm (ví dụ: "30A-12345").
 * @property violationType     Loại vi phạm (ví dụ: "Vượt đèn đỏ", "Quá tốc độ").
 * @property violationTime     Thời điểm vi phạm dạng chuỗi (ví dụ: "2025-03-15 08:30:00").
 * @property violationLocation Địa điểm xảy ra vi phạm (ví dụ: "Ngã tư Láng Hạ - Lê Văn Lương").
 * @property status            Trạng thái xử phạt (ví dụ: "Chưa nộp phạt", "Đã nộp phạt").
 * @property resolutionAgency  Đơn vị xử lý vi phạm (ví dụ: "Đội CSGT số 6 - CAQ Đống Đa").
 */
data class TrafficInfoModel(
    @SerializedName("license_plate") val licensePlate: String? = null,
    @SerializedName("violation_type") val violationType: String? = null,
    @SerializedName("violation_time") val violationTime: String? = null,
    @SerializedName("violation_location") val violationLocation: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("resolution_agency") val resolutionAgency: String? = null,
)

/**
 * Request body dùng để thêm một biển số xe mới vào tài khoản người dùng.
 *
 * Gọi tới endpoint: `POST /v5/api/car/add`
 *
 * Backend xác định user qua JWT token trong header Authorization, sau đó
 * liên kết biển số với tài khoản đó trong bảng `user_license_plate`.
 *
 * @property licensePlate Biển số xe cần thêm, đã được validate theo định dạng Việt Nam
 *                        trước khi gửi lên (xem [LicensePlateViewModel.regexPattern]).
 *                        Ví dụ: "30A-12345", "51B1-234.56".
 */
data class AddLicensePlateRequest(
    @SerializedName("license_plate") val licensePlate: String,
)

/**
 * Request body dùng để xóa một hoặc nhiều biển số xe khỏi tài khoản người dùng.
 *
 * Gọi tới endpoint: `POST /v5/api/car/deleteLicensePlate`
 *
 * Hỗ trợ xóa hàng loạt (batch delete) để phục vụ tính năng "Xóa tất cả biển số"
 * trong [SearchFineWidget]. Backend xác định user qua JWT token, chỉ xóa các biển số
 * thuộc về user hiện tại.
 *
 * @property licensePlates Danh sách biển số cần xóa
 *                         (ví dụ: `["30A-12345"]` khi xóa một biển,
 *                          hoặc `["30A-12345", "51B1-234.56"]` khi xóa nhiều biển).
 */
data class RequestDeleteLicensePlate(
    @SerializedName("license_plates") val licensePlates: List<String>,
)
