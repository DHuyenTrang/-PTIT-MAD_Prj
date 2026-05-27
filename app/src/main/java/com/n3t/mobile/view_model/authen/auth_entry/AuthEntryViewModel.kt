package com.n3t.mobile.view_model.authen.auth_entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.authen.login.ReSendOtpRequest
import com.n3t.mobile.data.repositories.AuthenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Trang thai UI cua man hinh nhap email ban dau trong luong xac thuc. */
sealed class AuthEntryUIState {
    /** Trang thai mac dinh khi chua co thao tac kiem tra tai khoan. */
    object Idle : AuthEntryUIState()
    /** Dang goi API kiem tra email hoac gui OTP. */
    object Loading : AuthEntryUIState()
    /** Loi hien thi cho nguoi dung khi API that bai hoac response khong hop le. */
    data class Error(val message: String) : AuthEntryUIState()

    /** Account not registered → navigate to RegisterActivity to enter password + display_name */
    data class NavigateToRegister(val email: String) : AuthEntryUIState()

    /** Account registered with password → navigate to LoginWithPasswordActivity */
    data class NavigateToLoginPassword(val email: String) : AuthEntryUIState()

    /** Account registered without password → OTP resent, navigate to VerifyOtpActivity (login OTP mode) */
    data class NavigateToLoginOtp(val email: String) : AuthEntryUIState()
}

/** ViewModel dieu phoi luong vao app dua tren trang thai dang ky cua email. */
class AuthEntryViewModel(
    private val authenRepository: AuthenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthEntryUIState>(AuthEntryUIState.Idle)
    val uiState: StateFlow<AuthEntryUIState> = _uiState.asStateFlow()

    /** Kiem tra email va phat state dieu huong sang dang ky, dang nhap mat khau hoac OTP. */
    fun checkAccountStatus(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthEntryUIState.Loading

            when (val result = authenRepository.checkEmailExist(email)) {
                is Either.Failure -> {
                    _uiState.value =
                        AuthEntryUIState.Error("Lỗi kết nối. Vui lòng thử lại.")
                }
                is Either.Success -> {
                    val response = result.value
                    if (response.success != true) {
                        _uiState.value = AuthEntryUIState.Error(
                            response.message ?: "Có lỗi xảy ra."
                        )
                        return@launch
                    }

                    val isRegistered = response.data?.isRegistered ?: false
                    val hasPassword = response.data?.hasPassword ?: false

                    when {
                        // Not registered → go to RegisterActivity
                        !isRegistered -> {
                            _uiState.value = AuthEntryUIState.NavigateToRegister(email)
                        }
                        // Registered + has password → go to LoginWithPasswordActivity
                        isRegistered && hasPassword -> {
                            _uiState.value = AuthEntryUIState.NavigateToLoginPassword(email)
                        }
                        // Registered + no password → send OTP for login, then go to OTP screen
                        isRegistered && !hasPassword -> {
                            sendOtpAndNavigateLogin(email)
                        }
                    }
                }
            }
        }
    }

    /**
     * Sends OTP for login flow (registered user without password).
     * On success, emits [AuthEntryUIState.NavigateToLoginOtp].
     */
    private suspend fun sendOtpAndNavigateLogin(email: String) {
        val otpResult = authenRepository.resendOtp(ReSendOtpRequest(email))
        when (otpResult) {
            is Either.Failure -> {
                _uiState.value =
                    AuthEntryUIState.Error("Không thể gửi OTP. Vui lòng thử lại.")
            }
            is Either.Success -> {
                _uiState.value = AuthEntryUIState.NavigateToLoginOtp(email)
            }
        }
    }

    /** Dua UI ve trang thai ban dau sau khi Activity da xu ly dieu huong/thong bao. */
    fun resetState() {
        _uiState.value = AuthEntryUIState.Idle
    }
}
