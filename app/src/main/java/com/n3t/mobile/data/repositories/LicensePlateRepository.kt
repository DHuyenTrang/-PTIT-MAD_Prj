package com.n3t.mobile.data.repositories

import com.n3t.mobile.core.services.NetworkService
import com.n3t.mobile.data.api.HandleApiResponse
import com.n3t.mobile.data.datasources.remote.N3TApiService
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.ErrorType
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.api_util.toApiResponseFail
import com.n3t.mobile.data.model.car.AddLicensePlateRequest
import com.n3t.mobile.data.model.car.LookupLicensePlateRequest
import com.n3t.mobile.data.model.car.RequestDeleteLicensePlate
import com.n3t.mobile.data.model.car.TrafficInfoModel
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Interface định nghĩa contract cho các thao tác quản lý biển số xe và tra cứu phạt nguội.
 *
 * Bao gồm bốn nhóm chức năng:
 * 1. **Tra cứu phạt nguội**: gửi danh sách biển số, nhận về kết quả vi phạm.
 * 2. **Lấy danh sách biển số**: lấy tất cả biển số đã đăng ký của user.
 * 3. **Thêm biển số**: thêm biển số mới vào tài khoản user.
 * 4. **Xóa biển số**: xóa một hoặc nhiều biển số khỏi tài khoản user.
 *
 * Tất cả các hàm đều trả về [Either]<[Failure], T>:
 * - `Either.failure(Failure)` khi gặp lỗi mạng hoặc lỗi server.
 * - `Either.success(T)` khi thành công.
 *
 * **Lưu ý bảo mật**: Biển số xe là dữ liệu cá nhân. Không log dữ liệu
 * request/response trong môi trường production.
 *
 * Implementation mặc định: [LicensePlateRepositoryImpl].
 */
interface LicensePlateRepository {
    /**
     * Tra cứu thông tin phạt nguội cho danh sách biển số xe.
     *
     * Endpoint: `POST /api/license-plate/query`
     * Auth: Yêu cầu JWT Bearer token.
     * Nguồn dữ liệu: Hệ thống tra cứu phạt nguội của Cục CSGT (qua service trung gian).
     *
     * **Lưu ý**: Endpoint này có thể timeout hoặc trả về dữ liệu không đầy đủ
     * do phụ thuộc vào service bên ngoài. Cần xử lý trường hợp [Either.failure].
     *
     * @param request Danh sách biển số cần tra cứu (xem [LookupLicensePlateRequest]).
     * @return [Either.success] với danh sách [TrafficInfoModel] (mỗi phần tử là một vi phạm);
     *         danh sách rỗng nghĩa là không tìm thấy vi phạm nào.
     *         [Either.failure] khi lỗi mạng, timeout, hoặc service bên ngoài không phản hồi.
     */
    suspend fun licensePlateQuery(request: LookupLicensePlateRequest): Either<Failure, List<TrafficInfoModel>>

    /**
     * Lấy danh sách tất cả biển số xe đã đăng ký của user hiện tại.
     *
     * Endpoint: `GET /v5/api/car/listLicensePlate`
     * Auth: Yêu cầu JWT Bearer token.
     *
     * Backend trả về dạng `ApiResponse<List<String>>` với trường `success` và `data`.
     * Repository kiểm tra cả `isSuccessful` (HTTP) lẫn `body.success` (application-level)
     * trước khi trả kết quả.
     *
     * @return [Either.success] với danh sách biển số dạng String (ví dụ: `["30A-12345", "51B1-234.56"]`);
     *         danh sách rỗng nếu user chưa đăng ký biển số nào.
     *         [Either.failure] khi lỗi mạng hoặc server.
     */
    suspend fun getLicensePlates(): Either<Failure, List<String>>

    /**
     * Thêm một biển số xe mới vào tài khoản user.
     *
     * Endpoint: `POST /v5/api/car/add`
     * Auth: Yêu cầu JWT Bearer token.
     *
     * Biển số phải được validate đúng định dạng Việt Nam tại [LicensePlateViewModel]
     * trước khi gọi hàm này. Backend có thể từ chối nếu biển số đã tồn tại.
     *
     * @param request Biển số cần thêm (xem [AddLicensePlateRequest]).
     * @return [Either.success] với [JsonElement] (phản hồi thành công từ server);
     *         [Either.failure] khi biển số đã tồn tại, lỗi mạng, hoặc server lỗi.
     */
    suspend fun addLicensePlate(request: AddLicensePlateRequest): Either<Failure, JsonElement?>

    /**
     * Xóa một hoặc nhiều biển số xe khỏi tài khoản user.
     *
     * Endpoint: `POST /v5/api/car/deleteLicensePlate`
     * Auth: Yêu cầu JWT Bearer token.
     *
     * Hỗ trợ xóa hàng loạt (batch delete). Backend chỉ xóa các biển số
     * thuộc về user hiện tại, bỏ qua biển số không tồn tại hoặc thuộc user khác.
     *
     * @param request Danh sách biển số cần xóa (xem [RequestDeleteLicensePlate]).
     * @return [Either.success] khi xóa thành công;
     *         [Either.failure] khi lỗi mạng hoặc server.
     */
    suspend fun deleteLicensePlate(request: RequestDeleteLicensePlate): Either<Failure, JsonElement?>
}

/**
 * Triển khai [LicensePlateRepository] sử dụng Retrofit ([N3TApiService]) để gọi REST API.
 *
 * Mọi lời gọi mạng đều được thực thi trên [Dispatchers.IO] để tránh block main thread.
 * Trước khi gọi API, kiểm tra kết nối mạng qua [HandleApiResponse.whenInternetError].
 *
 * @property remoteDataSource Interface Retrofit để thực hiện HTTP call tới backend.
 * @property networkService   Service kiểm tra trạng thái kết nối mạng thiết bị.
 */
class LicensePlateRepositoryImpl(
    private val remoteDataSource: N3TApiService,
    private val networkService: NetworkService,
) : LicensePlateRepository {

    /**
     * Gọi `POST /api/license-plate/query` để tra cứu phạt nguội.
     *
     * Luồng xử lý:
     * 1. Kiểm tra mạng → trả về [Failure] ngay nếu không có kết nối.
     * 2. Gọi API đồng bộ bằng `.execute()` trong [Dispatchers.IO].
     * 3. Nếu HTTP 200–299 và body không null → trả về [Either.success] với danh sách vi phạm.
     * 4. Nếu HTTP lỗi → parse error message từ body bằng [toApiResponseFail],
     *    trả về [Either.failure] với [ErrorType.SERVER_RESPONSE_ERROR].
     * 5. Nếu exception (timeout, service bên ngoài không phản hồi...) →
     *    trả về [Either.failure] với [ErrorType.SERVER_ERROR].
     *
     * **Lưu ý**: Service tra cứu phạt nguội bên ngoài có thể chậm hoặc không ổn định.
     * Cần thiết lập timeout phù hợp trong OkHttpClient và hiển thị trạng thái loading cho user.
     */
    override suspend fun licensePlateQuery(request: LookupLicensePlateRequest): Either<Failure, List<TrafficInfoModel>> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.licensePlateQuery(request).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                // Parse thông điệp lỗi từ server để debug (không log ra production)
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /**
     * Gọi `GET /v5/api/car/listLicensePlate` để lấy danh sách biển số của user.
     *
     * Luồng xử lý:
     * 1. Kiểm tra mạng → trả về [Failure] ngay nếu không có kết nối.
     * 2. Gọi API và kiểm tra hai cấp độ thành công:
     *    - HTTP status code 200–299 (`response.isSuccessful`).
     *    - Application-level flag `body.success == true` (backend convention).
     * 3. Trả về `body.data ?: emptyList()` để tránh null khi user chưa có biển số.
     * 4. Nếu bất kỳ điều kiện nào thất bại → trả về [Either.failure].
     */
    override suspend fun getLicensePlates(): Either<Failure, List<String>> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.getLicensePlates().execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success == true) {
                        return@withContext Either.success(body.data ?: emptyList())
                    }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /**
     * Gọi `POST /v5/api/car/add` để thêm biển số mới.
     *
     * Luồng xử lý:
     * 1. Kiểm tra mạng → trả về [Failure] ngay nếu không có kết nối.
     * 2. Gọi API với body là [AddLicensePlateRequest].
     * 3. Nếu HTTP 200–299 → trả về [Either.success] (body có thể là `{"message": "success"}`).
     * 4. Nếu HTTP lỗi (ví dụ: 409 Conflict khi biển số đã tồn tại) →
     *    trả về [Either.failure] với [ErrorType.SERVER_RESPONSE_ERROR].
     */
    override suspend fun addLicensePlate(request: AddLicensePlateRequest): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.addLicensePlate(request).execute()
                if (response.isSuccessful) {
                    return@withContext Either.success(response.body())
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /**
     * Gọi `POST /v5/api/car/deleteLicensePlate` để xóa biển số.
     *
     * Luồng xử lý:
     * 1. Kiểm tra mạng → trả về [Failure] ngay nếu không có kết nối.
     * 2. Gọi API với body là [RequestDeleteLicensePlate] (hỗ trợ xóa nhiều biển số cùng lúc).
     * 3. Nếu HTTP 200–299 → trả về [Either.success].
     * 4. Nếu HTTP lỗi hoặc exception → trả về [Either.failure] tương ứng.
     *
     * **Lưu ý**: Sau khi xóa thành công, [LicensePlateViewModel] sẽ cập nhật
     * danh sách local ngay lập tức mà không cần gọi lại [getLicensePlates],
     * giúp UI phản hồi nhanh hơn.
     */
    override suspend fun deleteLicensePlate(request: RequestDeleteLicensePlate): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.deleteLicensePlate(request).execute()
                if (response.isSuccessful) {
                    return@withContext Either.success(response.body())
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }
}
