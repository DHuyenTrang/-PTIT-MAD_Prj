package com.n3t.mobile.view_model.authen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.datasources.local.AppStore
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.authen.login.LoginWithPasswordRequest
import com.n3t.mobile.data.repositories.AuthenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Mo ta vai tro cua LoginUIState trong module hien tai. */
sealed class LoginUIState {
    /** Mo ta vai tro cua Idle trong module hien tai. */
    object Idle : LoginUIState()
    /** Mo ta vai tro cua Loading trong module hien tai. */
    object Loading : LoginUIState()
    /** Mo ta vai tro cua Error trong module hien tai. */
    data class Error(val message: String) : LoginUIState()
    /** Mo ta vai tro cua Success trong module hien tai. */
    object Success : LoginUIState()
}

/** Mo ta vai tro cua LoginViewModel trong module hien tai. */
class LoginViewModel(
    private val authenRepository: AuthenRepository,
    private val appStore: AppStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUIState>(LoginUIState.Idle)
    val uiState: StateFlow<LoginUIState> = _uiState.asStateFlow()

    /** Xu ly nghiep vu cua ham loginWithPassword. */
    fun loginWithPassword(email: String, pass: String) {
        viewModelScope.launch {
            _uiState.value = LoginUIState.Loading
            val request = LoginWithPasswordRequest(email = email, password = pass)
            when (val result = authenRepository.loginWithPassword(request)) {
                is Either.Failure -> {
                    _uiState.value = LoginUIState.Error("Lỗi kết nối. Vui lòng thử lại.")
                }
                is Either.Success -> {
                    val response = result.value
                    if (response?.success == true) {
                        // Save tokens and user info to AppStore
                        response.data?.let { loginData ->
                            loginData.accessToken?.let { appStore.setAccessToken(it) }
                            loginData.refreshToken?.let { appStore.setRefreshToken(it) }
                            loginData.expireTime?.let { appStore.setExpireTime(it) }
                            loginData.customerId?.let { appStore.setCustomerId(it) }
                            loginData.displayName?.let { appStore.setDisplayName(it) }
                        }
                        _uiState.value = LoginUIState.Success
                    } else {
                        _uiState.value = LoginUIState.Error(
                            response?.message ?: "Tài khoản hoặc mật khẩu không chính xác."
                        )
                    }
                }
            }
        }
    }
}
