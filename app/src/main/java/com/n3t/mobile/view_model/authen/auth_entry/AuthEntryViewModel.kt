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

sealed class AuthEntryUIState {
    object Idle : AuthEntryUIState()
    object Loading : AuthEntryUIState()
    data class Error(val message: String) : AuthEntryUIState()

    /** Account not registered → navigate to RegisterActivity to enter password + display_name */
    data class NavigateToRegister(val email: String) : AuthEntryUIState()

    /** Account registered with password → navigate to LoginWithPasswordActivity */
    data class NavigateToLoginPassword(val email: String) : AuthEntryUIState()

    /** Account registered without password → OTP resent, navigate to VerifyOtpActivity (login OTP mode) */
    data class NavigateToLoginOtp(val email: String) : AuthEntryUIState()
}

class AuthEntryViewModel(
    private val authenRepository: AuthenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthEntryUIState>(AuthEntryUIState.Idle)
    val uiState: StateFlow<AuthEntryUIState> = _uiState.asStateFlow()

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

    fun resetState() {
        _uiState.value = AuthEntryUIState.Idle
    }
}
