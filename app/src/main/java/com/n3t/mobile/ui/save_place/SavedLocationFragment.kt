package com.n3t.mobile.ui.save_place

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.n3t.mobile.R
import com.n3t.mobile.data.model.place_flow.CoordinateModel
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel
import com.n3t.mobile.databinding.FragmentSavedLocationBinding
import com.n3t.mobile.ui.routing.RoutingActivity
import com.n3t.mobile.ui.save_place.adapter.SavedLocationAdapter
import com.n3t.mobile.utils.location.LocationPermissionHelper
import com.n3t.mobile.utils.location.MyLocationManager
import com.n3t.mobile.view_model.save_place.SavePlaceViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel

/**
 * Fragment hiển thị toàn bộ danh sách địa điểm đã lưu của người dùng.
 *
 * Giao diện bao gồm ba khu vực:
 * 1. **Nhà (Home)**: Ô cố định ở đầu, hiển thị địa chỉ hoặc "Thiết lập địa điểm" nếu chưa có.
 * 2. **Cơ quan (Office)**: Ô cố định thứ hai, tương tự Home.
 * 3. **Yêu thích (Favorites)**: RecyclerView hiển thị danh sách địa điểm yêu thích
 *    thông qua [SavedLocationAdapter]. Ẩn đi khi danh sách rỗng.
 *
 * **Hai chế độ hoạt động**:
 * - **View mode** (`isEditMode = false`): Nhấn item → điều hướng sang [RoutingActivity]
 *   với vị trí GPS hiện tại làm điểm xuất phát và địa điểm đã lưu làm điểm đến.
 * - **Edit mode** (`isEditMode = true`): Nhấn item → mở [SavedLocationEditBottomSheet]
 *   để chọn chỉnh sửa hoặc xóa địa điểm. Kích hoạt bằng nút bút chì (edit icon).
 *
 * **Nguồn dữ liệu**: [SavePlaceViewModel] được chia sẻ với [SearchToSavedLocationFragment]
 * qua `activityViewModel()` (phạm vi Activity), đảm bảo dữ liệu đồng bộ giữa hai màn hình.
 */
class SavedLocationFragment : Fragment() {

    private var _binding: FragmentSavedLocationBinding? = null

    /** Binding an toàn, chỉ truy cập khi View đang tồn tại (giữa onCreateView và onDestroyView). */
    private val binding get() = _binding!!

    /** ViewModel chia sẻ với [SearchToSavedLocationFragment] ở phạm vi Activity. */
    private val viewModel: SavePlaceViewModel by activityViewModel()

    /** Adapter hiển thị danh sách địa điểm yêu thích trong RecyclerView. */
    private lateinit var adapter: SavedLocationAdapter

    /**
     * Trạng thái chế độ chỉnh sửa hiện tại.
     * - `false`: Chế độ xem (click → điều hướng).
     * - `true`:  Chế độ sửa (click → bottom sheet chỉnh sửa/xóa).
     */
    private var isEditMode = false

    /**
     * Tạo và inflate layout Fragment.
     * Binding được khởi tạo ở đây và bị hủy trong [onDestroyView] để tránh memory leak.
     */
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Khởi tạo giao diện và bắt đầu quan sát dữ liệu từ ViewModel sau khi View được tạo.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeViewModel()
    }

    /**
     * Cấu hình RecyclerView, các nút điều hướng và item tĩnh (Home, Office).
     *
     * Khởi tạo [SavedLocationAdapter] với callback `onItemClick` dẫn đến [handleItemClick],
     * nơi logic phân nhánh giữa view mode và edit mode được xử lý.
     */
    private fun setupViews() {
        adapter = SavedLocationAdapter(
            onItemClick = { handleItemClick(it) }
        )

        binding.rycSaveLocation.layoutManager = LinearLayoutManager(requireContext())
        binding.rycSaveLocation.adapter = adapter

        // Nút Back trên toolbar
        binding.ivBack.setOnClickListener {
            requireActivity().onBackPressed()
        }

        // Nút bút chì: bật edit mode
        binding.ivEdit.setOnClickListener {
            toggleEditMode(true)
        }

        // Nút Done: tắt edit mode, quay về view mode
        binding.btnDone.setOnClickListener {
            toggleEditMode(false)
        }

        // Nút "Thêm địa điểm" trên toolbar (khi đã có ít nhất một địa điểm)
        binding.tbAddLocation.setOnClickListener {
            (requireActivity() as? SavePlaceActivity)?.openSearchToSave()
        }

        // Nút "Thêm địa điểm" ở trạng thái rỗng (khi chưa có địa điểm nào)
        binding.btnAddLocation.setOnClickListener {
            (requireActivity() as? SavePlaceActivity)?.openSearchToSave()
        }

        // Cấu hình sự kiện cho các item tĩnh Home và Office
        initStaticItems()
    }

    /**
     * Gắn sự kiện click cho các ô Nhà và Cơ quan (item tĩnh, không nằm trong RecyclerView).
     *
     * Mỗi ô có hai button (toolbar và button thường) đều dẫn đến [handleItemClick]
     * với dữ liệu Home/Office lấy trực tiếp từ state hiện tại của ViewModel.
     * Nếu địa điểm đang null (chưa thiết lập), [handleItemClick] sẽ mở màn hình tìm kiếm.
     */
    private fun initStaticItems() {
        binding.tbEditHome.setOnClickListener {
            handleItemClick(viewModel.uiState.value.homePlace)
        }
        binding.btnEditHome.setOnClickListener {
            handleItemClick(viewModel.uiState.value.homePlace)
        }

        binding.tbEditWorkPlace.setOnClickListener {
            handleItemClick(viewModel.uiState.value.officePlace)
        }
        binding.btnEditWorkPlace.setOnClickListener {
            handleItemClick(viewModel.uiState.value.officePlace)
        }
    }

    /**
     * Bật hoặc tắt chế độ chỉnh sửa (Edit mode).
     *
     * Khi bật edit mode:
     * - Ẩn nút bút chì, hiện nút "Done".
     * - Thông báo cho [SavedLocationAdapter] để thay đổi giao diện item (nếu cần).
     *
     * @param enable `true` để bật edit mode; `false` để quay về view mode.
     */
    private fun toggleEditMode(enable: Boolean) {
        isEditMode = enable
        binding.ivEdit.isVisible = !enable
        binding.btnDone.isVisible = enable
        adapter.isEditMode = enable
    }

    /**
     * Xử lý sự kiện click vào một địa điểm dựa trên chế độ hiện tại.
     *
     * **View mode** (`isEditMode = false`):
     * - Nếu [place] không null → gọi [navigateToRouting] để dẫn đường đến địa điểm đó.
     * - Nếu [place] null (chưa thiết lập) → mở màn hình tìm kiếm để thêm mới.
     *
     * **Edit mode** (`isEditMode = true`):
     * - Nếu [place] không null → mở [SavedLocationEditBottomSheet] để chỉnh sửa/xóa.
     * - Nếu [place] null → mở màn hình tìm kiếm để thiết lập địa điểm.
     *
     * @param place Địa điểm được click. Null nghĩa là ô Home/Office chưa được thiết lập.
     * @param category Phân loại địa điểm (hiện tại chưa sử dụng, để mở rộng sau).
     */
    private fun handleItemClick(place: PlaceDetailUiModel?, category: String? = null) {
        if (isEditMode) {
            if (place != null) {
                showEditBottomSheet(place)
            } else {
                (requireActivity() as? SavePlaceActivity)?.openSearchToSave()
            }
        } else {
            if (place != null) {
                navigateToRouting(place)
            } else {
                (requireActivity() as? SavePlaceActivity)?.openSearchToSave()
            }
        }
    }

    /**
     * Điều hướng sang [RoutingActivity] với vị trí GPS hiện tại là điểm xuất phát
     * và [destination] là điểm đến.
     *
     * **Luồng xử lý**:
     * 1. Kiểm tra quyền vị trí bằng [LocationPermissionHelper].
     * 2. Nếu có quyền: lấy vị trí GPS hiện tại qua [MyLocationManager.getLastKnownLocation].
     *    - Nếu có vị trí: tạo Intent cho [RoutingActivity] và start Activity.
     *    - Nếu không có vị trí (GPS chưa fix): hiển thị Toast yêu cầu chờ.
     * 3. Nếu không có quyền: hiển thị Toast yêu cầu cấp quyền.
     *
     * @param destination Địa điểm đã lưu sẽ được dùng làm điểm đến của lộ trình.
     */
    private fun navigateToRouting(destination: PlaceDetailUiModel) {
        val permissionHelper = LocationPermissionHelper(requireContext())
        if (permissionHelper.isLocationPermissionGranted()) {
            MyLocationManager(requireContext()).getLastKnownLocation { location ->
                if (location != null) {
                    val origin = CoordinateModel(location.latitude, location.longitude)
                    requireContext().startActivity(
                        RoutingActivity.newIntent(
                            context = requireContext(),
                            origin = origin,
                            destination = destination.coordinate,
                            destinationName = destination.name,
                            destinationAddress = destination.formattedAddress
                        )
                    )
                } else {
                    Toast.makeText(requireContext(), R.string.msg_wait_gps, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(requireContext(), "Vui lòng cấp quyền vị trí", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Hiển thị [SavedLocationEditBottomSheet] để user chỉnh sửa hoặc xóa [place].
     *
     * Bottom sheet cung cấp hai hành động:
     * - **Chỉnh sửa**: Mở [SearchToSavedLocationFragment] để chọn địa điểm khác thay thế.
     * - **Xóa**: Gọi [SavePlaceViewModel.deletePlace] để xóa địa điểm khỏi local store,
     *   sau đó hiển thị Toast xác nhận xóa thành công.
     *
     * @param place Địa điểm cần chỉnh sửa hoặc xóa.
     */
    private fun showEditBottomSheet(place: PlaceDetailUiModel) {
        val bottomSheet = SavedLocationEditBottomSheet(
            place = place,
            onEdit = {
                (requireActivity() as? SavePlaceActivity)?.openSearchToSave()
            },
            onDelete = {
                viewModel.deletePlace(it)
                Toast.makeText(requireContext(), R.string.delete_success, Toast.LENGTH_SHORT).show()
            }
        )
        bottomSheet.show(childFragmentManager, SavedLocationEditBottomSheet.TAG)
    }

    /**
     * Quan sát [SavePlaceViewModel.uiState] và cập nhật UI khi có thay đổi.
     *
     * Sử dụng `repeatOnLifecycle(Lifecycle.State.STARTED)` để tự động dừng collect
     * khi Fragment không ở foreground (tránh leak và tránh update không cần thiết).
     *
     * Mỗi lần state thay đổi, ba hàm render được gọi:
     * - [renderHome]: Cập nhật ô Nhà.
     * - [renderOffice]: Cập nhật ô Cơ quan.
     * - [renderFavorites]: Cập nhật danh sách RecyclerView.
     */
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderHome(state.homePlace)
                    renderOffice(state.officePlace)
                    renderFavorites(state.savedPlaces)
                }
            }
        }
    }

    /**
     * Cập nhật giao diện ô Nhà.
     *
     * - Nếu [place] không null: hiển thị địa chỉ với màu onSurfaceVariant (text thường).
     * - Nếu [place] null: hiển thị "Thiết lập địa điểm" với màu primary (màu nhấn mạnh,
     *   gợi ý user hành động).
     *
     * @param place Địa điểm Home hiện tại, hoặc null nếu chưa thiết lập.
     */
    private fun renderHome(place: PlaceDetailUiModel?) {
        binding.tvHomeName.text = place?.formattedAddress ?: getString(R.string.set_up_place)
        val colorObj = if (place != null) R.color.onSurfaceVariant else R.color.primary
        binding.tvHomeName.setTextColor(resources.getColor(colorObj, requireContext().theme))
    }

    /**
     * Cập nhật giao diện ô Cơ quan.
     *
     * Logic tương tự [renderHome]: màu primary khi chưa thiết lập, màu onSurfaceVariant khi có dữ liệu.
     *
     * @param place Địa điểm Office hiện tại, hoặc null nếu chưa thiết lập.
     */
    private fun renderOffice(place: PlaceDetailUiModel?) {
        binding.tvWorkPlaceName.text = place?.formattedAddress ?: getString(R.string.set_up_place)
        val colorObj = if (place != null) R.color.onSurfaceVariant else R.color.primary
        binding.tvWorkPlaceName.setTextColor(resources.getColor(colorObj, requireContext().theme))
    }

    /**
     * Cập nhật danh sách địa điểm yêu thích trong RecyclerView.
     *
     * - Nếu [places] không rỗng: hiển thị RecyclerView với danh sách mới (qua [SavedLocationAdapter.submitList]).
     * - Nếu [places] rỗng: ẩn RecyclerView; UI trạng thái rỗng (nút "Thêm địa điểm") sẽ được hiển thị.
     *
     * @param places Danh sách địa điểm yêu thích hiện tại.
     */
    private fun renderFavorites(places: List<PlaceDetailUiModel>) {
        adapter.submitList(places)
        binding.rycSaveLocation.isVisible = places.isNotEmpty()
    }

    /**
     * Hủy binding khi View bị destroy để tránh memory leak.
     * Quan trọng khi Fragment tồn tại lâu hơn View của nó (ví dụ: back stack).
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
