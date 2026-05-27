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

/** Mo ta vai tro cua VerifyOtpUIState trong module hien tai. */
sealed class VerifyOtpUIState {
    /** Mo ta vai tro cua Idle trong module hien tai. */
    object Idle : VerifyOtpUIState()
    /** Mo ta vai tro cua Loading trong module hien tai. */
    object Loading : VerifyOtpUIState()
    /** Mo ta vai tro cua Error trong module hien tai. */
    data class Error(val message: String) : VerifyOtpUIState()
    /** Mo ta vai tro cua Success trong module hien tai. */
    object Success : VerifyOtpUIState()
    /** OTP resent successfully */
    object OtpResent : VerifyOtpUIState()
}

/** Mo ta vai tro cua VerifyOtpViewModel trong module hien tai. */
class VerifyOtpViewModel(
    private val authenRepository: AuthenRepository,
    private val appStore: AppStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow<VerifyOtpUIState>(VerifyOtpUIState.Idle)
    val uiState: StateFlow<VerifyOtpUIState> = _uiState.asStateFlow()

    /**
     * Register flow: calls /register with OTP, email, password, display_name.
     * Saves tokens on success.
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
     * Login OTP flow: calls /verify-otp-code with OTP and email.
     * Saves tokens on success.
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
     * Resends OTP to the given email.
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

    /** Xu ly nghiep vu cua ham resetState. */
    fun resetState() {
        _uiState.value = VerifyOtpUIState.Idle
    }

    /**
     * Saves authentication data from VerifyOTPData (which is the response type
     * from both /register and /verify-otp-code).
     */
    private fun saveAuthData(data: VerifyOTPData) {
        // VerifyOTPData has nested data field with tokens
        data.data?.let { detail ->
            detail.accessToken?.let { appStore.setAccessToken(it) }
            detail.refreshToken?.let { appStore.setRefreshToken(it) }
            detail.expireTime?.let { appStore.setExpireTime(it) }
            detail.customerId?.let { appStore.setCustomerId(it) }
            detail.displayName?.let { appStore.setDisplayName(it) }
        }
    }
}
