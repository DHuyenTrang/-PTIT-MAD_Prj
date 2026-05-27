package com.n3t.mobile.ui.save_place

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.n3t.mobile.R
import com.n3t.mobile.databinding.ActivitySavePlaceBinding

/**
 * Activity container cho luồng quản lý địa điểm đã lưu.
 *
 * Đóng vai trò là **Single-Activity Host** chứa hai Fragment:
 * - [SavedLocationFragment]: Màn hình mặc định, hiển thị danh sách Nhà / Cơ quan / Yêu thích.
 * - [SearchToSavedLocationFragment]: Màn hình tìm kiếm để chọn và lưu địa điểm mới.
 *
 * Điều hướng giữa hai Fragment được thực hiện thủ công qua [supportFragmentManager]
 * (không dùng Navigation Component) với animation slide in/out từ phải sang.
 *
 * **Cách mở Activity này**:
 * ```kotlin
 * startActivity(Intent(context, SavePlaceActivity::class.java))
 * ```
 *
 * Sử dụng [ActivitySavePlaceBinding] (ViewBinding) để truy cập layout gốc,
 * trong đó có `fragment_container` là FrameLayout chứa các Fragment.
 */
class SavePlaceActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySavePlaceBinding

    /**
     * Khởi tạo Activity, inflate layout và đặt [SavedLocationFragment] làm màn hình đầu tiên.
     *
     * Điều kiện `savedInstanceState == null` đảm bảo Fragment chỉ được thêm một lần duy nhất
     * khi Activity khởi động lần đầu. Khi hệ thống khôi phục Activity (ví dụ: xoay màn hình),
     * Fragment sẽ được restore tự động từ back stack, không cần thêm lại.
     *
     * @param savedInstanceState Bundle trạng thái Activity được hệ thống lưu trước đó (nếu có).
     *                           Null khi Activity được tạo lần đầu.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavePlaceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SavedLocationFragment())
                .commit()
        }
    }

    /**
     * Điều hướng sang [SearchToSavedLocationFragment] để user tìm kiếm và lưu địa điểm mới.
     *
     * **Animation**: Slide từ phải sang (forward) / Slide từ trái sang (backward khi nhấn Back).
     * Fragment được thêm vào back stack (`addToBackStack(null)`) để nút Back hệ thống
     * quay lại [SavedLocationFragment] thay vì thoát Activity.
     *
     * **Người gọi**:
     * - [SavedLocationFragment] khi nhấn nút "Thêm địa điểm" (toolbar hoặc trạng thái rỗng).
     * - [SavedLocationFragment] khi ở edit mode và user muốn thay đổi địa điểm Home/Office.
     * - [SavedLocationEditBottomSheet] khi user nhấn "Chỉnh sửa địa điểm".
     */
    fun openSearchToSave() {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_right,   // Màn hình mới trượt vào từ phải
                R.anim.slide_out_left,   // Màn hình hiện tại trượt ra sang trái
                R.anim.slide_in_left,    // Màn hình cũ trượt vào từ trái khi nhấn Back
                R.anim.slide_out_right   // Màn hình mới trượt ra sang phải khi nhấn Back
            )
            .replace(R.id.fragment_container, SearchToSavedLocationFragment())
            .addToBackStack(null)
            .commit()
    }
}
