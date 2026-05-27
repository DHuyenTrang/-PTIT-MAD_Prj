package com.n3t.mobile.view_model.setting

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.user.UpdateProfileRequest
import com.n3t.mobile.data.repositories.AuthenRepository
import com.n3t.mobile.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.io.encoding.Base64

/** Trang thai UI cho man hinh cai dat tai khoan. */
sealed class SettingUIState {
    /** Trang thai ban dau khi chua thuc hien thao tac cai dat. */
    object Idle : SettingUIState()
    /** Dang thuc hien thao tac dang xuat hoac cap nhat ho so. */
    object Loading : SettingUIState()
    /** Dang xuat thanh cong, UI co the quay ve man hinh dang nhap. */
    object LogoutSuccess : SettingUIState()
    /** Cap nhat ho so/anh dai dien thanh cong. */
    object UpdateProfileSuccess : SettingUIState()
    /** Loi thao tac cai dat can hien thi cho nguoi dung. */
    data class Error(val message: String) : SettingUIState()
}

/** ViewModel quan ly cac thao tac tai khoan trong man hinh cai dat. */
class SettingViewModel(
    private val authenRepository: AuthenRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingUIState>(SettingUIState.Idle)
    val uiState: StateFlow<SettingUIState> = _uiState.asStateFlow()

    /** Goi API dang xuat va phat state thanh cong/that bai cho Activity/Fragment. */
    fun logout() {
        viewModelScope.launch {
            _uiState.value = SettingUIState.Loading
            when (val result = authenRepository.logout()) {
                is Either.Failure -> {
                    _uiState.value = SettingUIState.Error("Đăng xuất thất bại. Vui lòng thử lại.")
                }
                is Either.Success -> {
                    _uiState.value = SettingUIState.LogoutSuccess
                }
            }
        }
    }

    /** Cap nhat thong tin ho so kem URI anh dai dien duoc chon tu thiet bi. */
    fun updateProfileAvatar(context: Context, uri: Uri, fullName: String?, phone: String?) {
        viewModelScope.launch {
            _uiState.value = SettingUIState.Loading
            
            try {
                val request = UpdateProfileRequest(
                    fullName = fullName,
                    phone = phone,
                    avatarUrl = uri.toString()
                )
                
                when (val result = userRepository.updateUserProfile(request)) {
                    is Either.Failure -> {
                        _uiState.value = SettingUIState.Error("Cập nhật ảnh đại diện thất bại.")
                    }
                    is Either.Success -> {
                        _uiState.value = SettingUIState.UpdateProfileSuccess
                    }
                }
            } catch (e: Exception) {
                _uiState.value = SettingUIState.Error("Có lỗi xảy ra: ${e.message}")
            }
        }
    }

    /** Dua UI ve trang thai ban dau sau khi thong bao hoac dieu huong da duoc xu ly. */
    fun resetState() {
        _uiState.value = SettingUIState.Idle
    }
}
