package com.n3t.mobile.data.repositories

import com.n3t.mobile.core.services.NetworkService
import com.n3t.mobile.data.api.HandleApiResponse
import com.n3t.mobile.data.datasources.remote.N3TApiService
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.ErrorType
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.location.LocationRequest
import com.n3t.mobile.data.model.location.LocationResponse
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Interface định nghĩa contract cho các thao tác liên quan đến địa điểm đã lưu.
 *
 * Bao gồm hai nhóm chức năng:
 * 1. **Địa điểm yêu thích**: thêm và lấy danh sách địa điểm yêu thích của user.
 * 2. **Lịch sử tìm kiếm**: lưu và lấy danh sách địa điểm đã tìm kiếm gần đây.
 *
 * Tất cả các hàm đều trả về [Either]<[Failure], T>:
 * - `Either.failure(Failure)` khi gặp lỗi mạng hoặc lỗi server.
 * - `Either.success(T)` khi thành công.
 *
 * Implementation mặc định: [LocationRepositoryImpl].
 * Đăng ký DI: xem `AppModule` hoặc `NetworkModule` trong package `di`.
 */
interface LocationRepository {
    /**
     * Thêm một địa điểm vào danh sách yêu thích của user hiện tại.
     *
     * Endpoint: `POST /v5/api/location/favorite`
     * Auth: Yêu cầu JWT Bearer token trong header Authorization.
     *
     * @param request Thông tin địa điểm cần lưu (tên, địa chỉ, tọa độ).
     * @return [Either.success] với [JsonElement] (thường là `{"message": "success"}`)
     *         khi lưu thành công; [Either.failure] khi gặp lỗi mạng hoặc server.
     */
    suspend fun addFavoriteLocation(request: LocationRequest): Either<Failure, JsonElement?>

    /**
     * Lấy toàn bộ danh sách địa điểm yêu thích của user hiện tại từ backend.
     *
     * Endpoint: `GET /v5/api/location/favorite`
     * Auth: Yêu cầu JWT Bearer token trong header Authorization.
     *
     * Backend trả về dạng `ApiResponse<List<LocationResponse>>`;
     * repository tự bóc tách trường `data` trước khi trả ra.
     *
     * @return [Either.success] với danh sách [LocationResponse] (có thể rỗng nếu user chưa lưu gì);
     *         [Either.failure] khi gặp lỗi mạng hoặc server.
     */
    suspend fun getFavoriteLocations(): Either<Failure, List<LocationResponse>>

    /**
     * Lưu một địa điểm vào lịch sử tìm kiếm của user.
     *
     * Endpoint: `POST /v5/api/location/history`
     * Auth: Yêu cầu JWT Bearer token trong header Authorization.
     *
     * Hàm này được gọi đồng thời với [addFavoriteLocation] khi người dùng lưu địa điểm
     * yêu thích, nhằm đảm bảo địa điểm cũng xuất hiện trong lịch sử tìm kiếm.
     *
     * @param request Thông tin địa điểm cần lưu vào lịch sử.
     * @return [Either.success] với [JsonElement] khi lưu thành công;
     *         [Either.failure] khi gặp lỗi mạng hoặc server.
     */
    suspend fun saveSearchHistory(request: LocationRequest): Either<Failure, JsonElement?>

    /**
     * Lấy danh sách địa điểm đã tìm kiếm gần đây của user.
     *
     * Endpoint: `GET /v5/api/location/recent`
     * Auth: Yêu cầu JWT Bearer token trong header Authorization.
     *
     * Backend thường giới hạn số lượng kết quả trả về (ví dụ: 20 bản ghi gần nhất)
     * và sắp xếp theo thời gian tìm kiếm mới nhất.
     *
     * @return [Either.success] với danh sách [LocationResponse];
     *         [Either.failure] khi gặp lỗi mạng hoặc server.
     */
    suspend fun getRecentLocations(): Either<Failure, List<LocationResponse>>
}

/**
 * Triển khai [LocationRepository] sử dụng Retrofit ([N3TApiService]) để gọi REST API.
 *
 * Mọi lời gọi mạng đều được thực thi trên [Dispatchers.IO] để tránh block main thread.
 * Trước khi gọi API, kiểm tra kết nối mạng qua [HandleApiResponse.whenInternetError];
 * nếu không có mạng, trả về [Failure] ngay lập tức mà không thực hiện HTTP request.
 *
 * @property remoteDataSource Interface Retrofit để thực hiện HTTP call.
 * @property networkService   Service kiểm tra trạng thái kết nối mạng.
 */
class LocationRepositoryImpl(
    private val remoteDataSource: N3TApiService,
    private val networkService: NetworkService
) : LocationRepository {

    /**
     * Gọi `POST /v5/api/location/favorite` để thêm địa điểm yêu thích.
     *
     * Luồng xử lý:
     * 1. Kiểm tra mạng → nếu không có mạng, trả về [Failure] ngay.
     * 2. Gọi API đồng bộ bằng `.execute()` trong [Dispatchers.IO].
     * 3. Nếu HTTP 200–299 → trả về [Either.success] với body JSON.
     * 4. Nếu HTTP lỗi → trả về [Either.failure] với [ErrorType.SERVER_RESPONSE_ERROR].
     * 5. Nếu exception (timeout, network error...) → trả về [ErrorType.SERVER_ERROR].
     */
    override suspend fun addFavoriteLocation(request: LocationRequest): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.addFavoriteLocation(request).execute()
                if (response.isSuccessful) return@withContext Either.success(response.body())
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /**
     * Gọi `GET /v5/api/location/favorite` để lấy danh sách địa điểm yêu thích.
     *
     * Luồng xử lý:
     * 1. Kiểm tra mạng → nếu không có mạng, trả về [Failure] ngay.
     * 2. Gọi API và bóc tách trường `data` từ `ApiResponse<List<LocationResponse>>`.
     * 3. Nếu `data` null → trả về danh sách rỗng thay vì lỗi (tránh crash UI).
     * 4. Nếu HTTP lỗi hoặc exception → trả về [Either.failure] tương ứng.
     */
    override suspend fun getFavoriteLocations(): Either<Failure, List<LocationResponse>> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.getFavoriteLocations().execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    val data = body?.data ?: emptyList()
                    return@withContext Either.success(data)
                }
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /**
     * Gọi `POST /v5/api/location/history` để lưu lịch sử tìm kiếm.
     *
     * Luồng xử lý tương tự [addFavoriteLocation].
     * Backend tự động gắn timestamp và user ID từ JWT token vào bản ghi.
     */
    override suspend fun saveSearchHistory(request: LocationRequest): Either<Failure, JsonElement?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.saveSearchHistory(request).execute()
                if (response.isSuccessful) return@withContext Either.success(response.body())
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /**
     * Gọi `GET /v5/api/location/recent` để lấy danh sách địa điểm tìm kiếm gần đây.
     *
     * Luồng xử lý tương tự [getFavoriteLocations]:
     * - Bóc tách trường `data` từ `ApiResponse<List<LocationResponse>>`.
     * - Trả về danh sách rỗng nếu `data` null, tránh crash khi user chưa có lịch sử.
     */
    override suspend fun getRecentLocations(): Either<Failure, List<LocationResponse>> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.getRecentLocations().execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    val data = body?.data ?: emptyList()
                    return@withContext Either.success(data)
                }
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }
}
