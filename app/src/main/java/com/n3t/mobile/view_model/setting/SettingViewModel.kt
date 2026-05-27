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

sealed class SettingUIState {
    object Idle : SettingUIState()
    object Loading : SettingUIState()
    object LogoutSuccess : SettingUIState()
    object UpdateProfileSuccess : SettingUIState()
    data class Error(val message: String) : SettingUIState()
}

class SettingViewModel(
    private val authenRepository: AuthenRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingUIState>(SettingUIState.Idle)
    val uiState: StateFlow<SettingUIState> = _uiState.asStateFlow()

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

    fun resetState() {
        _uiState.value = SettingUIState.Idle
    }
}
