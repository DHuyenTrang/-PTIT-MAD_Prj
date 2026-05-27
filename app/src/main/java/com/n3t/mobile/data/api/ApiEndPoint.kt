package com.n3t.mobile.data.api

/**
 * Tập hợp tất cả các endpoint URL của hệ thống backend và các dịch vụ bên ngoài.
 *
 * Các hằng số được nhóm theo chức năng và sử dụng trực tiếp trong [N3TApiService]
 * thông qua annotation Retrofit (`@GET`, `@POST`, v.v.).
 *
 * **Quy ước URL**:
 * - Endpoint nội bộ (backend của dự án): Bắt đầu bằng `/v5/` (API version 5).
 * - Endpoint bên ngoài (Goong, dịch vụ tra cứu): Không có `/v5/` prefix.
 *
 * **Bảo mật**: Tất cả endpoint yêu cầu JWT Bearer token (trừ nhóm AUTH).
 * Token được tự động inject vào header bởi `AuthInterceptor` trong OkHttpClient.
 */
object ApiEndPoint {
    // ====== AUTH ======
    const val LOGIN = "/v5/auth/login"
    const val VERIFY_OTP = "/v5/auth/verify-otp-code"
    const val RESEND_OTP = "/v5/auth/resend-otp-code"
    const val INFORMATION = "/v5/auth/information"
    const val REFRESH_TOKEN = "/v5/auth/refresh-token-new"
    const val REGISTER = "/v5/auth/register"
    const val PASSWORD_FORGOT = "/v5/auth/forgot-password"
    const val PASSWORD_UPDATE = "/v5/auth/update-password"
    const val CHECK_EMAIL_EXIST = "/v5/auth/get-account-status"
    const val LOGIN_WITH_PASSWORD = "/v5/auth/login-with-password"
    const val LOGOUT = "/v5/auth/logout"

    // ====== PROFILE ======
    const val USER_PROFILE_APP = "/v5/api/user/profile-app"
    const val CHANGE_PASSWORD = "/v5/api/user/change-password"
    const val DELETE_ACCOUNT = "/v5/api/user/account"

    // ====== LICENSE PLATE – Quản lý biển số xe và tra cứu phạt nguội ======
    // POST: Tra cứu thông tin phạt nguội theo danh sách biển số (dịch vụ bên ngoài / Cục CSGT).
    // Request: LookupLicensePlateRequest | Response: List<TrafficInfoModel>
    const val LICENSE_PLATE_QUERY = "/api/license-plate/query"

    // GET: Lấy danh sách biển số đã đăng ký của user hiện tại.
    // Response: ApiResponse<List<String>>
    const val GET_LICENSE_PLATES = "/v5/api/car/listLicensePlate"

    // POST: Xóa một hoặc nhiều biển số khỏi tài khoản user (hỗ trợ batch delete).
    // Request: RequestDeleteLicensePlate | Response: JsonElement
    const val DELETE_LICENSE_PLATE = "/v5/api/car/deleteLicensePlate"

    // POST: Thêm một biển số mới vào tài khoản user.
    // Request: AddLicensePlateRequest | Response: JsonElement
    const val CAR_ADD = "/v5/api/car/add"

    // ====== LOCATION – Quản lý địa điểm yêu thích và lịch sử tìm kiếm ======
    // GET: Lấy danh sách địa điểm yêu thích của user hiện tại.
    // POST: Thêm một địa điểm mới vào danh sách yêu thích.
    // Request (POST): LocationRequest | Response: ApiResponse<List<LocationResponse>> (GET) / JsonElement (POST)
    const val LOCATION_FAVORITE = "/v5/api/location/favorite"

    // POST: Lưu một địa điểm vào lịch sử tìm kiếm của user.
    // Request: LocationRequest | Response: JsonElement
    const val LOCATION_HISTORY = "/v5/api/location/history"

    // GET: Lấy danh sách địa điểm đã tìm kiếm gần đây (sắp xếp theo thời gian mới nhất).
    // Response: ApiResponse<List<LocationResponse>>
    const val LOCATION_RECENT = "/v5/api/location/recent"

    // ====== TRACKING / HISTORY ======
    const val TRACKING_MOVEMENT = "/v5/api/tracking/movement"
    const val TRACKING_HISTORY = "/v5/api/tracking/history"

    // ====== REVERSE GEOCODING ======
    const val REVERSE_LOCATION = "/gateway/nominatim-v3/reverse"

    // ====== AI (ChatGPT / LLM) ======
    const val GPT_PATH = "/v1/chat/completions"
    const val STT_PATH = "/ws/stt"
    const val TTS_PATH = "/ws/tts"
    const val LLM_PATH = "/ws/llm"

    // ====== MEDIA ======
    const val SEARCH_MEDIA = "/search"

    // ====== STATION ======
    const val GET_POIS_STATION = "api/stations"

    // ====== GOONG ======
    const val GOONG_AUTOCOMPLETE = "v2/place/autocomplete"
    const val GOONG_DETAIL = "v2/place/detail"
    const val GOONG_DIRECTION = "v2/direction"
    const val GOONG_GEOCODE_STREET = "v2/geocode/street"
}
