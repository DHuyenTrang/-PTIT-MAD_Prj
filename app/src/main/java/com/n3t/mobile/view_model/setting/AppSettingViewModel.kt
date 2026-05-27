package com.n3t.mobile.view_model.setting

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.n3t.mobile.data.datasources.local.AppStore
import com.n3t.mobile.data.model.common.MapStyleURL
import com.n3t.mobile.data.model.common.ThemeMode
import com.n3t.mobile.data.model.common.getDescription
import com.n3t.mobile.data.model.common.getStyleUrl
import com.n3t.mobile.data.model.common.getTheme
import com.n3t.mobile.data.model.map.Map3DType
import com.n3t.mobile.data.model.map.MapType
import com.n3t.mobile.data.model.map.getDescription
import com.n3t.mobile.data.model.sound.SoundSetting
import com.n3t.mobile.utils.SingleLiveEvent

/** ViewModel luu va phat cac tuy chon cai dat ung dung nhu theme, ban do va am thanh. */
class AppSettingViewModel(
    private val gson: Gson,
    private val appStore: AppStore,
    private val context: Context
) : ViewModel() {
    var isDarkMode = MutableLiveData<Boolean>(false)
        private set

    var isThemeChanged = MutableLiveData<Boolean>(false)

    var themeMode = MutableLiveData<ThemeMode>()
        private set
    var logHost: String? = null
    /** Luu che do giao dien va ap dung dark/light/system theme cho toan ung dung. */
    fun setThemeMode(themeMode: ThemeMode) {
        val oldIsDark = appStore.getDarkTheme()
        this.themeMode.value = themeMode
        appStore.setTheme(themeMode)

        try {
            val newIsDark = when(themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isDarkThemeEnabled(context)
            }

            // So sánh với trạng thái cũ
            if (oldIsDark != newIsDark) {
                isThemeChanged.value = true
            }

            isDarkMode.value = newIsDark
            appStore.setDarkTheme(newIsDark)
        } catch (e: Exception) {
            //
        }
        applyTheme(themeMode)
    }

    /** Kiem tra cau hinh he thong hien tai co dang bat dark mode hay khong. */
    fun isDarkThemeEnabled(context: Context): Boolean {
        return context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    /** Ap dung ThemeMode vao AppCompatDelegate de Activity/Fragment nhan theme moi. */
    private fun applyTheme(themeMode: ThemeMode) {
        AppCompatDelegate.setDefaultNightMode(themeMode.getTheme())
    }

    var mapStyleURLStr: MutableLiveData<String> = MutableLiveData<String>()
        private set

    /** Luu style ban do duoc chon va phat URL style moi cho cac man hinh ban do. */
    fun setMapStyleURL(mapStyleURL: MapStyleURL) {
        appStore.setMapStyleURL(mapStyleURL.getDescription())
        this.mapStyleURLStr.value = mapStyleURL.getStyleUrl()
    }


    private var _soundSetting = MutableLiveData<SoundSetting>()
    val soundSetting: LiveData<SoundSetting> = _soundSetting
    /** Luu cau hinh am thanh canh bao vao SharedPreferences thong qua AppStore. */
    fun setSoundSetting(soundSetting: SoundSetting) {
        _soundSetting.value = soundSetting

        val soundSettingJson = gson.toJson(soundSetting)
        appStore.setSoundSetting(soundSettingJson)
    }

    /** Bat/tat trang thai mute cua am thanh canh bao hien tai. */
    fun toggleVolumeEnable() {
        val soundSetting = _soundSetting.value ?: return
        setSoundSetting(soundSetting.copy(mute = !soundSetting.mute))
    }

    var mapType = SingleLiveEvent<MapType>()
        private set
    /** Cap nhat loai ban do dang hien thi va luu lua chon cua nguoi dung. */
    fun updateMapType(mapType: MapType) {
        this.mapType.postValue(mapType)
        appStore.setMapType(mapType.getDescription())
    }

    var trackingHistory = MutableLiveData<Boolean>(true)
        private set
    /** Bat/tat ghi lich su di chuyen theo lua chon trong phan cai dat ung dung. */
    fun setTrackingHistory(move: Boolean) {
        trackingHistory.postValue(move)
        appStore.setTrackingHistoryState(move)
    }

    init {
        val initThemeMode = appStore.getTheme()
        val isDarkMode = when(initThemeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> isDarkThemeEnabled(context)
        }
        appStore.setDarkTheme(isDarkMode)
        setThemeMode(initThemeMode)

        val soundSettingJson = appStore.getSoundSetting()
        if (soundSettingJson != null) {
            try {
                _soundSetting.value = gson.fromJson(soundSettingJson, SoundSetting::class.java)
            } catch (e: Exception) {
                _soundSetting.value = SoundSetting()
            }
        } else {
            _soundSetting.value = SoundSetting()
        }

        mapType.value = appStore.getMapType()

        mapStyleURLStr.value = appStore.getMapStyleURL()
        trackingHistory.value = appStore.getTrackingHistoryState()
    }
}
