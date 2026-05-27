package com.n3t.mobile.ui.splash_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.repositories.AuthenRepository
import com.n3t.mobile.data.model.api_util.whenLeftRight
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Mo ta vai tro cua SplashState trong module hien tai. */
sealed class SplashState {
    /** Mo ta vai tro cua Initial trong module hien tai. */
    object Initial : SplashState()
    /** Mo ta vai tro cua GoToDashboard trong module hien tai. */
    object GoToDashboard : SplashState()
    /** Mo ta vai tro cua GoToLogin trong module hien tai. */
    object GoToLogin : SplashState()
}

/** Mo ta vai tro cua SplashViewModel trong module hien tai. */
class SplashViewModel(
    private val authenRepository: AuthenRepository
) : ViewModel() {

    private val _splashState = MutableStateFlow<SplashState>(SplashState.Initial)
    val splashState: StateFlow<SplashState> = _splashState.asStateFlow()

    /** Xu ly nghiep vu cua ham checkUserProfile. */
    fun checkUserProfile() {
        viewModelScope.launch {
            val result = authenRepository.getUserProfile()
            result.whenLeftRight(
                left = {
                    _splashState.value = SplashState.GoToLogin
                },
                right = {
                    _splashState.value = SplashState.GoToDashboard
                }
            )
        }
    }
}
