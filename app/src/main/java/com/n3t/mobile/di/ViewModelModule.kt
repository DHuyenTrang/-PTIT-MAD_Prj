package com.n3t.mobile.di

import com.n3t.mobile.view_model.authen.auth_entry.AuthEntryViewModel
import com.n3t.mobile.view_model.authen.forgot_password.ForgotPasswordViewModel
import com.n3t.mobile.view_model.authen.login.LoginViewModel
import com.n3t.mobile.view_model.authen.register.RegisterViewModel
import com.n3t.mobile.view_model.authen.verify_otp.VerifyOtpViewModel
import com.n3t.mobile.view_model.map.MapViewModel
import com.n3t.mobile.view_model.navigation.NavigationViewModel
import com.n3t.mobile.view_model.search.DetailPlaceViewModel
import com.n3t.mobile.view_model.search.RoutingViewModel
import com.n3t.mobile.view_model.search.SearchViewModel
import com.n3t.mobile.view_model.setting.SettingViewModel
import com.n3t.mobile.view_model.save_place.SavePlaceViewModel
import com.n3t.mobile.view_model.license_plate.LicensePlateViewModel
import com.n3t.mobile.ui.splash_screen.SplashViewModel
import com.n3t.mobile.view_model.setting.AppSettingViewModel
import com.n3t.mobile.view_model.voice.VoiceAssistantViewModel
import com.n3t.mobile.view_model.moving_history.MovingHistoryViewModel
import com.n3t.mobile.view_model.moving_history.MovingHistoryDetailViewModel
import com.n3t.mobile.view_model.moving_history.MoveHistoryListenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { AuthEntryViewModel(get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { RegisterViewModel(get()) }
    viewModel { ForgotPasswordViewModel(get()) }
    viewModel { VerifyOtpViewModel(get(), get()) }
    viewModel { SplashViewModel(get()) }
    viewModel { MapViewModel(get(), get(), get()) }
    viewModel { SearchViewModel(get(), get()) }
    viewModel { DetailPlaceViewModel(get(), get()) }
    viewModel { RoutingViewModel(get()) }
    viewModel { NavigationViewModel(get()) }
    viewModel { SettingViewModel(get(), get()) }
    viewModel { SavePlaceViewModel(get(), get()) }
    viewModel { LicensePlateViewModel(get()) }
    viewModel { VoiceAssistantViewModel(get()) }
    viewModel { MovingHistoryViewModel(get()) }
    single { MovingHistoryDetailViewModel() }
    viewModel { MoveHistoryListenViewModel() }
    single { AppSettingViewModel(get(), get(), get()) }
}

