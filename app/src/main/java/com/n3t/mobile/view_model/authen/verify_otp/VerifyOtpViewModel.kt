package com.n3t.mobile.view_model.authen.verify_otp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.datasources.local.AppStore
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.authen.login.ReSendOtpRequest
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPData
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPRequest
import com.n3t.mobile.data.repositories.AuthenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Trang thai UI cua man hinh xac thuc OTP. */
sealed class VerifyOtpUIState {
    /** Trang thai ban dau khi chua xac thuc hoac gui lai OTP. */
    object Idle : VerifyOtpUIState()
    /** Dang goi API xac thuc OTP hoac gui lai OTP. */
    object Loading : VerifyOtpUIState()
    /** Loi hien thi khi OTP sai, het han hoac co loi ket noi/server. */
    data class Error(val message: String) : VerifyOtpUIState()
    /** Xac thuc thanh cong va thong tin phien dang nhap da duoc luu. */
    object Success : VerifyOtpUIState()
    /** Gui lai OTP thanh cong. */
    object OtpResent : VerifyOtpUIState()
}

/** ViewModel xu ly xac thuc OTP cho ca dang ky moi va dang nhap bang OTP. */
class VerifyOtpViewModel(
    private val authenRepository: AuthenRepository,
    private val appStore: AppStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow<VerifyOtpUIState>(VerifyOtpUIState.Idle)
    val uiState: StateFlow<VerifyOtpUIState> = _uiState.asStateFlow()

    /**
     * Luong dang ky: goi /register voi OTP, email, password va display_name.
     * Neu thanh cong se luu token vao AppStore.
     */
    fun registerWithOtp(request: VerifyOTPRequest) {
        viewModelScope.launch {
            _uiState.value = VerifyOtpUIState.Loading
            when (val result = authenRepository.register(request)) {
                is Either.Failure -> {
                    _uiState.value = VerifyOtpUIState.Error(
                        "OTP không hợp lệ hoặc lỗi kết nối. Vui lòng thử lại."
                    )
                }
                is Either.Success -> {
                    val data = result.value
                    if (data != null) {
                        saveAuthData(data)
                        _uiState.value = VerifyOtpUIState.Success
                    } else {
                        _uiState.value = VerifyOtpUIState.Error(
                            "Đăng ký thất bại. Vui lòng thử lại."
                        )
                    }
                }
            }
        }
    }

    /**
     * Luong dang nhap OTP: goi /verify-otp-code voi email va OTP.
     * Neu thanh cong se luu token vao AppStore.
     */
    fun verifyLoginOtp(request: VerifyOTPRequest) {
        viewModelScope.launch {
            _uiState.value = VerifyOtpUIState.Loading
            when (val result = authenRepository.verifyOTP(request)) {
                is Either.Failure -> {
                    _uiState.value = VerifyOtpUIState.Error(
                        "OTP không hợp lệ hoặc lỗi kết nối. Vui lòng thử lại."
                    )
                }
                is Either.Success -> {
                    val data = result.value
                    if (data != null) {
                        saveAuthData(data)
                        _uiState.value = VerifyOtpUIState.Success
                    } else {
                        _uiState.value = VerifyOtpUIState.Error(
                            "Xác thực OTP thất bại. Vui lòng thử lại."
                        )
                    }
                }
            }
        }
    }

    /**
     * Gui lai OTP cho email hien tai khi nguoi dung yeu cau nhan ma moi.
     */
    fun resendOtp(email: String) {
        viewModelScope.launch {
            _uiState.value = VerifyOtpUIState.Loading
            val request = ReSendOtpRequest(email = email)
            when (authenRepository.resendOtp(request)) {
                is Either.Failure -> {
                    _uiState.value = VerifyOtpUIState.Error(
                        "Không thể gửi lại OTP. Vui lòng thử lại."
                    )
                }
                is Either.Success -> {
                    _uiState.value = VerifyOtpUIState.OtpResent
                }
            }
        }
    }

    /** Dua UI ve trang thai ban dau sau khi Activity da xu ly ket qua. */
    fun resetState() {
        _uiState.value = VerifyOtpUIState.Idle
    }

    /**
     * Luu du lieu xac thuc tu VerifyOTPData.
     * Response nay duoc dung chung cho /register va /verify-otp-code.
     */
    private fun saveAuthData(data: VerifyOTPData) {
        // Token nam trong truong data long nhau cua VerifyOTPData.
        data.data?.let { detail ->
            detail.accessToken?.let { appStore.setAccessToken(it) }
            detail.refreshToken?.let { appStore.setRefreshToken(it) }
            detail.expireTime?.let { appStore.setExpireTime(it) }
            detail.customerId?.let { appStore.setCustomerId(it) }
            detail.displayName?.let { appStore.setDisplayName(it) }
        }
    }
}
