package com.n3t.mobile.data.model.car

import com.google.gson.annotations.SerializedName

/**
 * Model chứa chi tiết một lần xử phạt vi phạm giao thông từ dữ liệu phạt nguội.
 *
 * Khác với [TrafficInfoModel] (dùng cho kết quả tra cứu theo biển số tổng hợp),
 * [PenaltyModel] phản ánh cấu trúc dữ liệu của một quyết định xử phạt cụ thể,
 * bao gồm thông tin nơi xử lý và nơi nộp phạt.
 *
 * Tất cả các trường đều nullable do dữ liệu đến từ hệ thống bên ngoài (Cục CSGT),
 * nơi không đảm bảo tính đầy đủ của từng bản ghi.
 *
 * @property time              Thời điểm vi phạm (ví dụ: "15/03/2025 08:30").
 * @property address           Địa điểm xảy ra vi phạm (ví dụ: "Phố Láng Hạ, Đống Đa, Hà Nội").
 * @property action            Hành vi vi phạm (ví dụ: "Vượt đèn đỏ", "Không đội mũ bảo hiểm").
 * @property status            Trạng thái xử lý (ví dụ: "Chưa xử lý", "Đã nộp phạt").
 * @property addrPenalty       Địa chỉ nơi ra quyết định xử phạt
 *                             (ví dụ: "Đội CSGT số 6, Hà Nội").
 * @property addrProcessPenalty Địa chỉ nơi nộp phạt / giải quyết thủ tục
 *                              (ví dụ: "Kho bạc Nhà nước quận Đống Đa").
 */
data class PenaltyModel(
    @SerializedName("time") val time: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("action") val action: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("addrPenalty") val addrPenalty: String?,
    @SerializedName("addrProcessPenalty") val addrProcessPenalty: String?,
)
