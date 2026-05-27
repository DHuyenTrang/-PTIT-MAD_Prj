package com.n3t.mobile.view_model.save_place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.datasources.local.AppStore
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel
import com.n3t.mobile.data.model.place_flow.CoordinateModel
import com.n3t.mobile.data.model.location.LocationRequest
import com.n3t.mobile.data.repositories.LocationRepository
import com.n3t.mobile.data.model.api_util.whenLeftRight
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Enum phân loại địa điểm người dùng muốn lưu.
 *
 * Được sử dụng trong [SearchToSavedLocationFragment] để xác định user muốn lưu
 * địa điểm vừa chọn vào nhóm nào:
 * - [HOME]     → Lưu vào SharedPreferences dưới khóa "home" (qua [AppStore]).
 * - [OFFICE]   → Lưu vào SharedPreferences dưới khóa "office" (qua [AppStore]).
 * - [FAVORITE] → Lưu vào SharedPreferences VÀ đồng bộ lên backend qua API.
 */
enum class PlaceCategory {
    HOME, OFFICE, FAVORITE
}

/**
 * Trạng thái UI của màn hình quản lý địa điểm đã lưu.
 *
 * Được quan sát bởi [SavedLocationFragment] thông qua StateFlow.
 * Bất kỳ thay đổi nào (thêm, xóa, tải từ server) đều được phản ánh qua đây.
 *
 * @property savedPlaces  Danh sách địa điểm yêu thích (loại [PlaceCategory.FAVORITE]).
 *                        Hiển thị trong RecyclerView của [SavedLocationFragment].
 * @property homePlace    Địa điểm được gắn nhãn "Nhà". Null nếu user chưa thiết lập.
 * @property officePlace  Địa điểm được gắn nhãn "Cơ quan". Null nếu user chưa thiết lập.
 * @property isLoading    `true` khi đang đồng bộ dữ liệu từ backend (hiển thị loading indicator).
 */
data class SavePlaceUiState(
    val savedPlaces: List<PlaceDetailUiModel> = emptyList(),
    val homePlace: PlaceDetailUiModel? = null,
    val officePlace: PlaceDetailUiModel? = null,
    val isLoading: Boolean = false
)

/**
 * ViewModel quản lý trạng thái và nghiệp vụ của màn hình địa điểm đã lưu.
 *
 * **Phạm vi**: Được tạo ở cấp Activity (`activityViewModel()`) và chia sẻ giữa
 * [SavedLocationFragment] và [SearchToSavedLocationFragment], đảm bảo cả hai màn hình
 * luôn thấy trạng thái nhất quán.
 *
 * **Chiến lược dữ liệu (Offline-first)**:
 * 1. Hiển thị ngay dữ liệu từ [AppStore] (SharedPreferences) – nhanh, không cần mạng.
 * 2. Đồng bộ ngầm với backend qua [LocationRepository] – cập nhật UI khi có dữ liệu mới.
 *
 * **Mapping dữ liệu**:
 * - [AppStore] lưu trữ [PlaceDetailUiModel] trực tiếp (Home, Office).
 * - Backend trả về [LocationResponse] → ViewModel chuyển đổi sang [PlaceDetailUiModel].
 *
 * @property appStore            Local storage (SharedPreferences wrapper) để lưu/đọc
 *                               địa điểm Home, Office, và danh sách Favorites.
 * @property locationRepository  Repository gọi API địa điểm lên backend.
 */
class SavePlaceViewModel(
    private val appStore: AppStore,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavePlaceUiState(isLoading = true))

    /**
     * StateFlow phát ra trạng thái UI hiện tại.
     * [SavedLocationFragment] quan sát flow này trong vòng đời [Lifecycle.State.STARTED].
     */
    val uiState: StateFlow<SavePlaceUiState> = _uiState.asStateFlow()

    init {
        // Tải dữ liệu ngay khi ViewModel được tạo (lần đầu mở màn hình)
        loadData()
    }

    /**
     * Tải dữ liệu địa điểm theo chiến lược Offline-first:
     *
     * **Bước 1 – Hiển thị local ngay lập tức**: Đọc dữ liệu từ [AppStore] (SharedPreferences)
     * và cập nhật UI ngay để tránh màn hình trắng. Đồng thời bật cờ `isLoading = true`.
     *
     * **Bước 2 – Đồng bộ với backend (background coroutine)**:
     * Gọi `GET /v5/api/location/favorite` qua [LocationRepository.getFavoriteLocations].
     * - Nếu thành công: chuyển đổi [LocationResponse] → [PlaceDetailUiModel],
     *   ghi đè danh sách local bằng [AppStore.setFavoritesPlacesList],
     *   và cập nhật UI với dữ liệu mới nhất từ server.
     * - Nếu thất bại: chỉ tắt cờ loading, giữ nguyên dữ liệu local (degraded mode).
     *
     * Địa điểm Home và Office không đồng bộ với backend mà chỉ lưu local.
     */
    fun loadData() {
        // Bước 1: Cập nhật UI với dữ liệu local ngay lập tức
        _uiState.value = _uiState.value.copy(
            savedPlaces = appStore.getFavoritesPlacesList(),
            homePlace = appStore.getHomePlaceDetail(),
            officePlace = appStore.getOfficePlaceDetail(),
            isLoading = true
        )

        // Bước 2: Đồng bộ Favorites với backend trong background
        viewModelScope.launch {
            val response = locationRepository.getFavoriteLocations()
            response.whenLeftRight(
                // Thất bại: tắt loading, giữ dữ liệu local
                { _uiState.value = _uiState.value.copy(isLoading = false) },
                // Thành công: chuyển đổi dữ liệu và cập nhật UI
                { locations ->
                    val apiPlaces = locations.map {
                        PlaceDetailUiModel(
                            placeId = it.id.toString(),
                            name = it.name ?: "",
                            formattedAddress = it.address ?: "",
                            latitude = it.latitude ?: 0.0,
                            longitude = it.longitude ?: 0.0
                        )
                    }

                    // Ghi đè local storage bằng dữ liệu từ server (server là nguồn chân lý)
                    appStore.setFavoritesPlacesList(apiPlaces)

                    _uiState.value = _uiState.value.copy(
                        savedPlaces = apiPlaces,
                        homePlace = appStore.getHomePlaceDetail(),
                        officePlace = appStore.getOfficePlaceDetail(),
                        isLoading = false
                    )
                }
            )
        }
    }

    /**
     * Lưu một địa điểm vào nhóm tương ứng với [category].
     *
     * - **HOME / OFFICE**: Lưu vào [AppStore] local ngay lập tức. Không gọi API.
     *   Home/Office là dữ liệu cá nhân chỉ lưu trên thiết bị.
     *
     * - **FAVORITE**: Lưu vào [AppStore] local → gọi hai API song song:
     *   1. `POST /v5/api/location/favorite` – Thêm vào danh sách yêu thích trên server.
     *   2. `POST /v5/api/location/history`  – Đồng thời lưu vào lịch sử tìm kiếm.
     *   Sau khi API hoàn thành, gọi [loadData] để đồng bộ lại UI từ server.
     *
     * [loadData] cuối hàm được gọi thêm một lần để cập nhật UI local nhanh
     * (trước khi API trả về) nhờ chiến lược Offline-first.
     *
     * @param place    Thông tin địa điểm người dùng muốn lưu.
     * @param category Phân loại địa điểm: [PlaceCategory.HOME], [PlaceCategory.OFFICE],
     *                 hoặc [PlaceCategory.FAVORITE].
     */
    fun savePlace(place: PlaceDetailUiModel, category: PlaceCategory) {
        when (category) {
            PlaceCategory.HOME -> appStore.setHomePlaceDetail(place)
            PlaceCategory.OFFICE -> appStore.setOfficePlaceDetail(place)
            PlaceCategory.FAVORITE -> {
                // Lưu local ngay để UI phản hồi tức thì
                appStore.addFavoritePlace(place)
                viewModelScope.launch {
                    val request = LocationRequest(
                        name = place.name,
                        address = place.formattedAddress,
                        latitude = place.latitude,
                        longitude = place.longitude
                    )
                    // Gọi API thêm vào Favorites
                    locationRepository.addFavoriteLocation(request)
                    // Đồng thời lưu vào lịch sử tìm kiếm để đồng bộ hai luồng dữ liệu
                    locationRepository.saveSearchHistory(request)
                    // Đồng bộ lại UI sau khi API hoàn thành
                    loadData()
                }
            }
        }
        // Cập nhật UI local ngay (trước khi API trả về) – chiến lược Offline-first
        loadData()
    }

    /**
     * Xóa một địa điểm yêu thích khỏi [AppStore] local theo [placeId].
     *
     * **Lưu ý**: Hiện tại chỉ xóa khỏi local storage, chưa gọi API xóa trên server.
     * Sau khi xóa, gọi [loadData] để đồng bộ lại UI.
     *
     * @param placeId ID của địa điểm cần xóa (lấy từ [PlaceDetailUiModel.placeId]).
     */
    fun deleteFavoritePlace(placeId: String) {
        appStore.removeFavoritePlace(placeId)
        loadData()
    }

    /**
     * Xóa địa điểm "Nhà" khỏi [AppStore] local và cập nhật UI.
     *
     * Sau khi xóa, [SavedLocationFragment] sẽ hiển thị text mặc định "Thiết lập địa điểm"
     * thay vì tên địa chỉ.
     */
    fun deleteHome() {
        appStore.clearHomePlace()
        loadData()
    }

    /**
     * Xóa địa điểm "Cơ quan" khỏi [AppStore] local và cập nhật UI.
     *
     * Sau khi xóa, [SavedLocationFragment] sẽ hiển thị text mặc định "Thiết lập địa điểm"
     * thay vì tên địa chỉ.
     */
    fun deleteOffice() {
        appStore.clearOfficePlace()
        loadData()
    }

    /**
     * Xóa một địa điểm bất kỳ (Home, Office, hoặc Favorite) dựa trên [PlaceDetailUiModel].
     *
     * Được gọi từ [SavedLocationEditBottomSheet] khi người dùng nhấn nút xóa.
     * Logic xác định loại địa điểm bằng cách so sánh [PlaceDetailUiModel.placeId]:
     * - Nếu khớp với Home → gọi [deleteHome].
     * - Nếu khớp với Office → gọi [deleteOffice].
     * - Còn lại → gọi [deleteFavoritePlace].
     *
     * @param place Địa điểm cần xóa; hàm tự phát hiện loại dựa trên state hiện tại.
     */
    fun deletePlace(place: PlaceDetailUiModel) {
        val home = uiState.value.homePlace
        val office = uiState.value.officePlace

        when {
            place.placeId == home?.placeId -> deleteHome()
            place.placeId == office?.placeId -> deleteOffice()
            else -> deleteFavoritePlace(place.placeId)
        }
    }
}
