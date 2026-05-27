package com.n3t.mobile.view_model.authen.forgot_password

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.authen.login.LoginWithPasswordRequest
import com.n3t.mobile.data.model.authen.login.LoginWithPasswordResponse
import com.n3t.mobile.data.model.authen.login.PasswordForgotRequest
import com.n3t.mobile.data.model.authen.login.PasswordForgotResponse
import com.n3t.mobile.data.model.authen.login.PasswordRequiredRequest
import com.n3t.mobile.data.model.authen.login.PasswordRequiredResponse
import com.n3t.mobile.data.model.authen.login.PasswordUpdateRequest
import com.n3t.mobile.data.model.authen.login.PasswordUpdateResponse
import com.n3t.mobile.data.repositories.AuthenRepository
import kotlinx.coroutines.launch

/** ViewModel quan ly luong quen/cap nhat mat khau cua tai khoan. */
class ForgotPasswordViewModel(
    private val authenRepository: AuthenRepository,
) : ViewModel() {
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _savePasswordResult = MutableLiveData<Either<Failure, PasswordRequiredResponse?>>()
    val savePasswordResult: LiveData<Either<Failure, PasswordRequiredResponse?>> = _savePasswordResult

    private val _updatePasswordResult = MutableLiveData<Either<Failure, PasswordUpdateResponse?>>()
    val updatePasswordResult: LiveData<Either<Failure, PasswordUpdateResponse?>> = _updatePasswordResult

    /** Nhan request dat mat khau lan dau; hien tai chi cap nhat trang thai loading/result. */
    fun savePassword(data: PasswordRequiredRequest) = viewModelScope.launch {
        _isLoading.value = true
        _savePasswordResult.value = null
        _isLoading.value = false
    }

    /** Goi repository cap nhat mat khau va day ket qua ve UI qua LiveData. */
    fun updatePassword(data: PasswordUpdateRequest) = viewModelScope.launch {
        _isLoading.value = true
        _updatePasswordResult.value = authenRepository.updatePassword(data)
        _isLoading.value = false
    }

}

