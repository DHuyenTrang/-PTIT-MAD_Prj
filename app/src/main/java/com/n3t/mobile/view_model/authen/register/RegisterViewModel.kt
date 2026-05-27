package com.n3t.mobile.view_model.authen.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.authen.login.ReSendOtpRequest
import com.n3t.mobile.data.repositories.AuthenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Trang thai UI cua man hinh dang ky tai khoan. */
sealed class RegisterUIState {
    /** Trang thai ban dau khi chua gui OTP dang ky. */
    object Idle : RegisterUIState()
    /** Dang goi API gui OTP. */
    object Loading : RegisterUIState()
    /** Loi khi gui OTP that bai hoac backend tu choi request. */
    data class Error(val message: String) : RegisterUIState()
    /** Gui OTP thanh cong, Activity se chuyen sang man hinh xac thuc OTP. */
    data class OtpSent(val email: String) : RegisterUIState()
}

/** ViewModel gui OTP cho luong tao tai khoan moi. */
class RegisterViewModel(
    private val authenRepository: AuthenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUIState>(RegisterUIState.Idle)
    val uiState: StateFlow<RegisterUIState> = _uiState.asStateFlow()

    /**
     * Gui OTP cho luong dang ky.
     * Email da duoc kiem tra o AuthEntryViewModel nen ham nay chi thuc hien gui OTP.
     */
    fun sendOtp(email: String) {
        viewModelScope.launch {
            _uiState.value = RegisterUIState.Loading
            val request = ReSendOtpRequest(email = email)
            when (authenRepository.resendOtp(request)) {
                is Either.Failure -> {
                    _uiState.value = RegisterUIState.Error(
                        "Không thể gửi OTP. Vui lòng thử lại."
                    )
                }
                is Either.Success -> {
                    _uiState.value = RegisterUIState.OtpSent(email)
                }
            }
        }
    }

    /** Dua UI ve trang thai ban dau sau khi Activity da xu ly ket qua. */
    fun resetState() {
        _uiState.value = RegisterUIState.Idle
    }
}
