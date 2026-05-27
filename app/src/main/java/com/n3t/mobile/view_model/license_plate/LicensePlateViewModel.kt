package com.n3t.mobile.view_model.license_plate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.api_util.whenLeftRight
import com.n3t.mobile.data.model.car.AddLicensePlateRequest
import com.n3t.mobile.data.model.car.LookupLicensePlateRequest
import com.n3t.mobile.data.model.car.RequestDeleteLicensePlate
import com.n3t.mobile.data.model.car.TrafficInfoModel
import com.n3t.mobile.data.repositories.LicensePlateRepository
import com.google.gson.JsonElement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý trạng thái và nghiệp vụ của màn hình biển số xe và tra cứu phạt nguội.
 *
 * Được inject vào [SearchFineWidget] qua Koin (`inject<LicensePlateViewModel>`).
 * Vòng đời ViewModel gắn với màn hình sử dụng Widget (thường là MapFragment/MapActivity).
 *
 * **Các nhóm chức năng chính**:
 * 1. **Quản lý danh sách biển số**: lấy, thêm, xóa biển số của user qua backend.
 * 2. **Tra cứu phạt nguội**: gửi biển số lên backend để tra cứu thông tin vi phạm.
 * 3. **Validate định dạng**: kiểm tra biển số nhập vào theo chuẩn biển số Việt Nam.
 *
 * **Pattern định dạng biển số Việt Nam** (4 dạng được hỗ trợ):
 * - [regexPattern]  → `99XX-999.99`  (biển 5 số dạng mới, ví dụ: `30AB-123.45`)
 * - [regexPattern2] → `99XX-9999`    (biển 4 số dạng mới, ví dụ: `30AB-1234`)
 * - [regexPattern3] → `99X-9999`     (biển 4 số dạng cũ, ví dụ: `30A-1234`)
 * - [regexPattern4] → `99X-999.99`   (biển 5 số dạng cũ, ví dụ: `30A-123.45`)
 *
 * @property licensePlateRepository Repository thực hiện các lời gọi API biển số và phạt nguội.
 */
class LicensePlateViewModel(private val licensePlateRepository: LicensePlateRepository) : ViewModel() {

    /**
     * Regex khớp biển số 5 số dạng mới: 2 chữ số + 2 chữ cái + dấu `-` + 3 số + dấu `.` + 2 số.
     * Ví dụ: `30AB-123.45`, `51CD-567.89`
     */
    val regexPattern = Regex("^\\d{2}[a-zA-Z]{2}-\\d{3}\\.\\d{2}\$")

    /**
     * Regex khớp biển số 4 số dạng mới: 2 chữ số + 2 chữ cái + dấu `-` + 4 số.
     * Ví dụ: `30AB-1234`, `51CD-5678`
     */
    val regexPattern2 = Regex("^\\d{2}[a-zA-Z]{2}-\\d{4}\$")

    /**
     * Regex khớp biển số 4 số dạng cũ: 2 chữ số + 1 chữ cái + dấu `-` + 4 số.
     * Ví dụ: `30A-1234`, `51B-5678`
     */
    val regexPattern3 = Regex("^\\d{2}[a-zA-Z]-\\d{4}\$")

    /**
     * Regex khớp biển số 5 số dạng cũ: 2 chữ số + 1 chữ cái + dấu `-` + 3 số + dấu `.` + 2 số.
     * Ví dụ: `30A-123.45`, `51B-567.89`
     */
    val regexPattern4 = Regex("^\\d{2}[a-zA-Z]-\\d{3}\\.\\d{2}\$")

    private val _licensePlates = MutableStateFlow<List<String>>(emptyList())

    /**
     * Danh sách biển số xe hiện tại của user (lấy từ backend).
     * Được quan sát bởi [SearchFineWidget] để cập nhật RecyclerView hiển thị biển số.
     */
    val licensePlates: StateFlow<List<String>> = _licensePlates.asStateFlow()

    private val _licensePlatesQuery = MutableStateFlow<List<TrafficInfoModel>>(emptyList())

    /**
     * Kết quả tra cứu phạt nguội (danh sách vi phạm) sau khi gọi [licensePlatesQuery].
     * Danh sách rỗng nghĩa là biển số không có vi phạm nào.
     * Được quan sát bởi [SearchFineWidget] để hiển thị chi tiết trong bottom sheet.
     */
    val licensePlatesQuery: StateFlow<List<TrafficInfoModel>> = _licensePlatesQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)

    /**
     * Trạng thái loading khi đang tra cứu phạt nguội.
     * `true` → hiển thị ProgressBar; `false` → hiển thị kết quả hoặc thông báo không có vi phạm.
     */
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)

    /**
     * Thông báo lỗi hoặc thành công cần hiển thị cho user (dạng Toast).
     * Null khi không có thông báo. Sau khi hiển thị cần gọi [clearMessage] để reset.
     */
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _haveFine = MutableStateFlow(false)

    /**
     * Cờ báo hiệu kết quả tra cứu phạt nguội:
     * - `false`: Hệ thống không tìm thấy biển số / tra cứu thất bại (hiển thị "Không tìm thấy").
     * - `true`:  Tìm thấy biển số; xem [licensePlatesQuery] để biết có vi phạm không.
     *   (Danh sách rỗng = không vi phạm; danh sách có phần tử = có vi phạm)
     */
    val haveFine: StateFlow<Boolean> = _haveFine.asStateFlow()

    private val _responseAddLicensePlateResult = MutableStateFlow<Either<Failure, JsonElement?>?>(null)

    /**
     * Kết quả sau khi gọi [addLicensePlate].
     * Được quan sát bởi [SearchFineWidget] để hiển thị thông báo thành công/thất bại
     * và đóng bottom sheet nhập biển số.
     * Null khi chưa có hành động thêm hoặc đã được reset bằng [resetAddResult].
     */
    val responseAddLicensePlateResult: StateFlow<Either<Failure, JsonElement?>?> = _responseAddLicensePlateResult.asStateFlow()

    private val _responseDeleteLicensePlate = MutableStateFlow<Either<Failure, JsonElement?>?>(null)

    /**
     * Kết quả sau khi gọi [deleteLicensePlate].
     * Được quan sát bởi [SearchFineWidget] để hiển thị thông báo lỗi nếu xóa thất bại.
     * Null khi chưa có hành động xóa hoặc đã được reset bằng [resetDeleteResult].
     */
    val responseDeleteLicensePlate: StateFlow<Either<Failure, JsonElement?>?> = _responseDeleteLicensePlate.asStateFlow()

    init {
        // Tải danh sách biển số của user ngay khi ViewModel được khởi tạo
        getLicensePlates()
    }

    /**
     * Lấy danh sách biển số xe của user từ backend và cập nhật [licensePlates].
     *
     * Gọi `GET /v5/api/car/listLicensePlate` qua [LicensePlateRepository.getLicensePlates].
     * - Thành công: cập nhật [_licensePlates] với danh sách từ server.
     * - Thất bại: xử lý im lặng (silent fail), giữ nguyên danh sách hiện tại.
     *
     * Được gọi tự động trong `init` và sau khi thêm biển số thành công.
     */
    fun getLicensePlates() = viewModelScope.launch {
        val response = licensePlateRepository.getLicensePlates()
        response.whenLeftRight(
            {
                // Lỗi: xử lý im lặng, không làm gián đoạn UI
            },
            { listResults ->
                _licensePlates.value = listResults
            }
        )
    }

    /**
     * Tra cứu thông tin phạt nguội cho một biển số xe.
     *
     * Hiện tại đang dùng **MOCK data** (giả lập delay 1 giây) do backend tra cứu
     * phạt nguội chưa tích hợp hoàn chỉnh. Kết quả trả về luôn là danh sách rỗng
     * (không vi phạm) và cờ [_haveFine] = `true` (đã tìm thấy biển số).
     *
     * **TODO**: Khi backend sẵn sàng, thay thế mock bằng:
     * ```kotlin
     * val request = LookupLicensePlateRequest(listOf(licensePlate))
     * val response = licensePlateRepository.licensePlateQuery(request)
     * response.whenLeftRight(
     *     { _haveFine.value = false },
     *     { results ->
     *         _haveFine.value = true
     *         _licensePlatesQuery.value = results
     *     }
     * )
     * ```
     *
     * @param licensePlate Biển số cần tra cứu (ví dụ: "30A-12345").
     *                     Phải đã được validate trước khi gọi hàm này.
     */
    fun licensePlatesQuery(licensePlate: String) = viewModelScope.launch {
        _isLoading.value = true

        // MOCK: Backend tra cứu phạt nguội chưa sẵn sàng. Giả lập delay network.
        kotlinx.coroutines.delay(1000)

        // Giả định tìm thấy biển số nhưng không có vi phạm nào
        _haveFine.value = true
        _licensePlatesQuery.value = emptyList()

        _isLoading.value = false
    }

    /**
     * Thêm một biển số xe mới vào tài khoản user.
     *
     * Gọi `POST /v5/api/car/add` qua [LicensePlateRepository.addLicensePlate].
     * - Thành công: cập nhật [_responseAddLicensePlateResult] với kết quả thành công,
     *   sau đó tự động gọi [getLicensePlates] để refresh danh sách.
     * - Thất bại: cập nhật [_responseAddLicensePlateResult] với kết quả lỗi;
     *   [SearchFineWidget] sẽ hiển thị thông báo lỗi cho user.
     *
     * [SearchFineWidget] quan sát [responseAddLicensePlateResult] để:
     * - Hiển thị thông báo lỗi trong `tvError` của bottom sheet.
     * - Đóng bottom sheet và chuyển về danh sách khi thành công.
     *
     * @param licensePlate Biển số đã được validate theo [regexPattern] hoặc các pattern khác.
     */
    fun addLicensePlate(licensePlate: String) = viewModelScope.launch {
        val request = AddLicensePlateRequest(licensePlate = licensePlate)
        val response = licensePlateRepository.addLicensePlate(request)
        _responseAddLicensePlateResult.value = response
        response.whenLeftRight(
            {
                // Thất bại: kết quả đã được set vào _responseAddLicensePlateResult
                // để Widget xử lý hiển thị lỗi
            },
            {
                // Thành công: refresh danh sách biển số từ server
                getLicensePlates()
            }
        )
    }

    /**
     * Xóa một hoặc nhiều biển số xe khỏi tài khoản user.
     *
     * Gọi `POST /v5/api/car/deleteLicensePlate` qua [LicensePlateRepository.deleteLicensePlate].
     * - Thành công: cập nhật [_licensePlates] local ngay lập tức bằng cách loại bỏ các
     *   biển số trong [arrayLicensePlate] khỏi danh sách hiện tại (tránh gọi thêm API).
     * - Thất bại: hiển thị thông báo lỗi qua [_responseDeleteLicensePlate].
     *
     * Được gọi khi:
     * - User nhấn nút xóa một biển số trong chế độ quản lý.
     * - User xác nhận "Xóa tất cả biển số" trong dialog xác nhận.
     *
     * @param arrayLicensePlate Danh sách biển số cần xóa.
     *                          Truyền `licensePlates.value.toList()` để xóa tất cả.
     */
    fun deleteLicensePlate(arrayLicensePlate: List<String>) = viewModelScope.launch {
        val request = RequestDeleteLicensePlate(licensePlates = arrayLicensePlate)
        val response = licensePlateRepository.deleteLicensePlate(request)
        _responseDeleteLicensePlate.value = response
        response.whenLeftRight(
            {
                // Thất bại: Widget sẽ hiển thị Toast lỗi
            },
            {
                // Thành công: cập nhật local list ngay, không cần gọi thêm API
                val currentList = _licensePlates.value.toMutableList()
                currentList.removeAll(arrayLicensePlate)
                _licensePlates.value = currentList
            }
        )
    }

    /**
     * Xóa thông báo hiện tại khỏi [message] sau khi đã hiển thị Toast.
     *
     * Cần gọi sau khi Widget đã hiển thị thông báo để tránh hiển thị lại
     * khi Fragment được recreate (ví dụ: xoay màn hình).
     */
    fun clearMessage() {
        _message.value = null
    }

    /**
     * Reset kết quả thêm biển số về null sau khi Widget đã xử lý.
     *
     * Cần gọi sau khi đóng bottom sheet thêm biển số để tránh trigger lại
     * observer khi Widget được attach lại vào cửa sổ.
     */
    fun resetAddResult() {
        _responseAddLicensePlateResult.value = null
    }

    /**
     * Reset kết quả xóa biển số về null sau khi Widget đã xử lý.
     *
     * Cần gọi sau khi Toast lỗi đã hiển thị để tránh hiển thị lại
     * khi Fragment bị recreate.
     */
    fun resetDeleteResult() {
        _responseDeleteLicensePlate.value = null
    }
}
