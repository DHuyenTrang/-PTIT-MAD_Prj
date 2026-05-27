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

/** Mo ta vai tro cua RegisterUIState trong module hien tai. */
sealed class RegisterUIState {
    /** Mo ta vai tro cua Idle trong module hien tai. */
    object Idle : RegisterUIState()
    /** Mo ta vai tro cua Loading trong module hien tai. */
    object Loading : RegisterUIState()
    /** Mo ta vai tro cua Error trong module hien tai. */
    data class Error(val message: String) : RegisterUIState()
    /** OTP sent successfully, navigate to VerifyOtpActivity */
    data class OtpSent(val email: String) : RegisterUIState()
}

/** Mo ta vai tro cua RegisterViewModel trong module hien tai. */
class RegisterViewModel(
    private val authenRepository: AuthenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUIState>(RegisterUIState.Idle)
    val uiState: StateFlow<RegisterUIState> = _uiState.asStateFlow()

    /**
     * Sends OTP for registration flow.
     * The email check was already done in AuthEntryViewModel, so here we just send OTP.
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

    /** Xu ly nghiep vu cua ham resetState. */
    fun resetState() {
        _uiState.value = RegisterUIState.Idle
    }
}
