package com.n3t.mobile.ui.save_place

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.n3t.mobile.R
import com.n3t.mobile.data.model.place_flow.CoordinateModel
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel
import com.n3t.mobile.data.model.place_flow.PlaceSuggestionUiModel
import com.n3t.mobile.databinding.FragmentSearchToSavedLocationBinding
import com.n3t.mobile.ui.search.adapter.SearchResultAdapter
import com.n3t.mobile.utils.location.LocationPermissionHelper
import com.n3t.mobile.utils.location.MyLocationManager
import com.n3t.mobile.view_model.save_place.PlaceCategory
import com.n3t.mobile.view_model.save_place.SavePlaceViewModel
import com.n3t.mobile.view_model.search.DetailPlaceViewModel
import com.n3t.mobile.view_model.search.SearchViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * Fragment cho phép người dùng tìm kiếm địa điểm và lưu vào danh sách cá nhân.
 *
 * **Luồng hoạt động**:
 * 1. User nhập tên địa điểm vào thanh tìm kiếm.
 * 2. [SearchViewModel] gọi Goong Autocomplete API, hiển thị gợi ý trong RecyclerView.
 * 3. User chọn một gợi ý → [DetailPlaceViewModel] gọi Goong Detail API để lấy tọa độ đầy đủ.
 * 4. Hiển thị [AlertDialog] để user chọn loại địa điểm: Nhà / Cơ quan / Yêu thích.
 * 5. Hiển thị dialog xác nhận → user xác nhận → [SavePlaceViewModel.savePlace] được gọi.
 * 6. Quay lại [SavedLocationFragment] sau khi lưu thành công.
 *
 * **ViewModels sử dụng**:
 * - [SearchViewModel]: Phạm vi Fragment – tìm kiếm gợi ý địa điểm (Goong Autocomplete).
 * - [DetailPlaceViewModel]: Phạm vi Fragment – lấy chi tiết địa điểm (Goong Detail).
 * - [SavePlaceViewModel]: Phạm vi Activity – lưu địa điểm (chia sẻ với [SavedLocationFragment]).
 *
 * **Vị trí hiện tại** ([currentLocation]) được lấy từ GPS để cải thiện độ chính xác
 * của kết quả gợi ý tìm kiếm (location bias).
 */
class SearchToSavedLocationFragment : Fragment() {

    private var _binding: FragmentSearchToSavedLocationBinding? = null

    /** Binding an toàn, chỉ truy cập khi View đang tồn tại. */
    private val binding get() = _binding!!

    /** ViewModel tìm kiếm gợi ý địa điểm (phạm vi Fragment). */
    private val searchViewModel: SearchViewModel by viewModel()

    /** ViewModel lấy chi tiết địa điểm sau khi user chọn gợi ý (phạm vi Fragment). */
    private val detailViewModel: DetailPlaceViewModel by viewModel()

    /**
     * ViewModel lưu địa điểm (phạm vi Activity, chia sẻ với [SavedLocationFragment]).
     * Khi Fragment này gọi [SavePlaceViewModel.savePlace], [SavedLocationFragment]
     * sẽ tự động cập nhật danh sách hiển thị.
     */
    private val saveViewModel: SavePlaceViewModel by activityViewModel()

    /** Adapter hiển thị gợi ý tìm kiếm trong RecyclerView. */
    private lateinit var searchResultAdapter: SearchResultAdapter

    /**
     * Vị trí GPS hiện tại của user, dùng làm location bias khi gọi Goong Autocomplete.
     * Null nếu user chưa cấp quyền hoặc GPS chưa fix được vị trí.
     */
    private var currentLocation: CoordinateModel? = null

    /** Inflate layout Fragment. */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchToSavedLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Khởi tạo giao diện và bắt đầu quan sát sau khi View được tạo.
     * Tải vị trí GPS trước để sẵn sàng khi user bắt đầu tìm kiếm.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadCurrentLocation()
        setupViews()
        observeViewModels()
    }

    /**
     * Cấu hình thanh tìm kiếm và RecyclerView gợi ý.
     *
     * - **Nút Back** (start icon của search bar): Quay lại [SavedLocationFragment]
     *   bằng cách pop Fragment khỏi back stack.
     * - **Text change listener**: Mỗi lần user nhập ký tự, gọi [SearchViewModel.onQueryChanged]
     *   với query hiện tại và [currentLocation] để cập nhật danh sách gợi ý.
     * - **RecyclerView**: Sử dụng [SearchResultAdapter] với callback [onSuggestionClicked].
     */
    private fun setupViews() {
        binding.searchBar.setStartIconOnClickListener {
            parentFragmentManager.popBackStack()
        }

        searchResultAdapter = SearchResultAdapter { suggestion ->
            onSuggestionClicked(suggestion)
        }

        binding.rvSearchResult.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = searchResultAdapter
        }

        // Trigger tìm kiếm sau mỗi lần user thay đổi nội dung ô nhập
        binding.etSearch.doAfterTextChanged { text ->
            searchViewModel.onQueryChanged(text?.toString().orEmpty(), currentLocation)
        }
    }

    /**
     * Quan sát các ViewModel và cập nhật UI tương ứng.
     *
     * Sử dụng `repeatOnLifecycle(STARTED)` để tự động hủy collect khi Fragment không visible.
     *
     * Hai luồng được collect song song:
     * - **searchViewModel.uiState**: Cập nhật danh sách gợi ý và trạng thái loading.
     * - **detailViewModel.uiState**: Hiện tại chưa xử lý trực tiếp (xử lý trong callback
     *   [onSuggestionClicked] thông qua `collectLatest`).
     */
    private fun observeViewModels() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Quan sát kết quả tìm kiếm gợi ý
                launch {
                    searchViewModel.uiState.collect { state ->
                        searchResultAdapter.submitList(state.suggestions)
                        binding.pgLoading.isVisible = state.isLoading
                    }
                }

                // Quan sát chi tiết địa điểm (xử lý chính trong onSuggestionClicked)
                launch {
                    detailViewModel.uiState.collect { state ->
                        state.placeDetail?.let { detail ->
                            // Chi tiết địa điểm đã được xử lý qua collectLatest trong onSuggestionClicked
                        }
                    }
                }
            }
        }
    }

    /**
     * Xử lý khi user chọn một gợi ý từ danh sách kết quả tìm kiếm.
     *
     * **Luồng**:
     * 1. Hiển thị ProgressBar loading.
     * 2. Gọi [DetailPlaceViewModel.loadPlaceDetail] với `placeId` của gợi ý.
     *    - Goong Detail API được gọi để lấy tọa độ chính xác và địa chỉ đầy đủ.
     *    - `sessionToken = "save_session"` để nhóm các request trong cùng phiên làm việc.
     * 3. Dùng `collectLatest` để nhận kết quả chi tiết ngay khi API trả về.
     * 4. Khi có detail: ẩn loading và mở [showCategorySelection] để user chọn loại địa điểm.
     *
     * **Lưu ý**: Dùng `collectLatest` thay vì `collect` để tự động hủy coroutine cũ
     * nếu user chọn gợi ý mới trước khi API trả về.
     *
     * @param suggestion Gợi ý địa điểm user vừa chọn (chứa placeId, tên hiển thị, địa chỉ phụ).
     */
    private fun onSuggestionClicked(suggestion: PlaceSuggestionUiModel) {
        binding.pgLoading.isVisible = true

        // Gọi Goong Place Detail API để lấy tọa độ chính xác của địa điểm đã chọn
        detailViewModel.loadPlaceDetail(
            placeId = suggestion.placeId,
            sessionToken = "save_session",
            fallbackTitle = suggestion.title,
            fallbackSubtitle = suggestion.subtitle,
            currentLocation = currentLocation
        )

        // Chờ kết quả chi tiết, sau đó hiển thị dialog chọn loại địa điểm
        viewLifecycleOwner.lifecycleScope.launch {
            detailViewModel.uiState.collectLatest { state ->
                if (!state.isLoading && state.placeDetail != null) {
                    binding.pgLoading.isVisible = false
                    showCategorySelection(state.placeDetail)
                }
            }
        }
    }

    /**
     * Hiển thị AlertDialog để user chọn loại địa điểm muốn lưu.
     *
     * Cung cấp ba lựa chọn tương ứng với [PlaceCategory]:
     * - **Nhà** → [PlaceCategory.HOME]
     * - **Cơ quan** → [PlaceCategory.OFFICE]
     * - **Yêu thích** → [PlaceCategory.FAVORITE]
     *
     * Sau khi user chọn, gọi [showConfirmationDialog] để xác nhận trước khi lưu.
     *
     * @param detail Thông tin chi tiết địa điểm đã được lấy từ Goong Detail API.
     */
    private fun showCategorySelection(detail: PlaceDetailUiModel) {
        val categories = arrayOf(
            getString(R.string.house),
            getString(R.string.co_quan),
            getString(R.string.favorites)
        )

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.choose_category)
            .setItems(categories) { _, which ->
                val category = when (which) {
                    0 -> PlaceCategory.HOME
                    1 -> PlaceCategory.OFFICE
                    else -> PlaceCategory.FAVORITE
                }
                showConfirmationDialog(detail, category)
            }
            .show()
    }

    /**
     * Hiển thị dialog xác nhận lưu địa điểm.
     *
     * Sử dụng layout tùy chỉnh `dialog_confirmation_save` với style trong suốt.
     * Dialog hiển thị tên loại địa điểm (Nhà/Cơ quan/Yêu thích) trong thông điệp xác nhận.
     *
     * - **Hủy**: Đóng dialog, không lưu gì.
     * - **Xác nhận**: Gọi [SavePlaceViewModel.savePlace] → hiển thị Toast thành công
     *   → đóng dialog → quay lại [SavedLocationFragment].
     *
     * @param detail   Thông tin chi tiết địa điểm cần lưu.
     * @param category Loại địa điểm user đã chọn ở bước trước.
     */
    private fun showConfirmationDialog(detail: PlaceDetailUiModel, category: PlaceCategory) {
        val categoryName = when (category) {
            PlaceCategory.HOME -> getString(R.string.house)
            PlaceCategory.OFFICE -> getString(R.string.co_quan)
            PlaceCategory.FAVORITE -> getString(R.string.favorites)
        }

        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirmation_save, null)
        val dialog = AlertDialog.Builder(requireContext(), R.style.Gofa_Dialog_Transparent)
            .setView(dialogView)
            .create()

        val tvMessage = dialogView.findViewById<android.widget.TextView>(R.id.tvMessage)
        val btnCancel = dialogView.findViewById<android.widget.Button>(R.id.btnCancel)
        val btnConfirm = dialogView.findViewById<android.widget.Button>(R.id.btnConfirm)

        // Hiển thị tên loại trong thông điệp xác nhận (ví dụ: "Lưu vào Yêu thích?")
        tvMessage.text = getString(R.string.msg_confirm_save_place, categoryName)

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnConfirm.setOnClickListener {
            // Gọi ViewModel lưu địa điểm (local + API nếu là FAVORITE)
            saveViewModel.savePlace(detail, category)
            Toast.makeText(requireContext(), R.string.save_success, Toast.LENGTH_SHORT).show()
            dialog.dismiss()
            // Quay lại SavedLocationFragment sau khi lưu thành công
            parentFragmentManager.popBackStack()
        }

        dialog.show()
    }

    /**
     * Lấy vị trí GPS hiện tại của user để dùng làm location bias khi tìm kiếm.
     *
     * Chỉ thực hiện nếu user đã cấp quyền vị trí ([LocationPermissionHelper.isLocationPermissionGranted]).
     * Kết quả được lưu vào [currentLocation] và sẽ được truyền vào mỗi lần gọi
     * [SearchViewModel.onQueryChanged] để cải thiện độ chính xác gợi ý.
     *
     * Không hiển thị thông báo lỗi nếu vị trí không lấy được (GPS chưa fix);
     * tìm kiếm vẫn hoạt động bình thường nhưng không có location bias.
     */
    private fun loadCurrentLocation() {
        val permissionHelper = LocationPermissionHelper(requireContext())
        if (permissionHelper.isLocationPermissionGranted()) {
            MyLocationManager(requireContext()).getLastKnownLocation { location ->
                currentLocation = location?.let { CoordinateModel(it.latitude, it.longitude) }
            }
        }
    }

    /**
     * Hủy binding khi View bị destroy để tránh memory leak.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
