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

/** Mo ta vai tro cua AppSettingViewModel trong module hien tai. */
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
    /** Xu ly nghiep vu cua ham setThemeMode. */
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

    /** Xu ly nghiep vu cua ham isDarkThemeEnabled. */
    fun isDarkThemeEnabled(context: Context): Boolean {
        return context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    /** Xu ly nghiep vu cua ham applyTheme. */
    private fun applyTheme(themeMode: ThemeMode) {
        AppCompatDelegate.setDefaultNightMode(themeMode.getTheme())
    }

    var mapStyleURLStr: MutableLiveData<String> = MutableLiveData<String>()
        private set

    /** Xu ly nghiep vu cua ham setMapStyleURL. */
    fun setMapStyleURL(mapStyleURL: MapStyleURL) {
        appStore.setMapStyleURL(mapStyleURL.getDescription())
        this.mapStyleURLStr.value = mapStyleURL.getStyleUrl()
    }


    private var _soundSetting = MutableLiveData<SoundSetting>()
    val soundSetting: LiveData<SoundSetting> = _soundSetting
    /** Xu ly nghiep vu cua ham setSoundSetting. */
    fun setSoundSetting(soundSetting: SoundSetting) {
        _soundSetting.value = soundSetting

        val soundSettingJson = gson.toJson(soundSetting)
        appStore.setSoundSetting(soundSettingJson)
    }

    /** Xu ly nghiep vu cua ham toggleVolumeEnable. */
    fun toggleVolumeEnable() {
        val soundSetting = _soundSetting.value ?: return
        setSoundSetting(soundSetting.copy(mute = !soundSetting.mute))
    }

    var mapType = SingleLiveEvent<MapType>()
        private set
    /** Xu ly nghiep vu cua ham updateMapType. */
    fun updateMapType(mapType: MapType) {
        this.mapType.postValue(mapType)
        appStore.setMapType(mapType.getDescription())
    }

    var trackingHistory = MutableLiveData<Boolean>(true)
        private set
    /** Xu ly nghiep vu cua ham setTrackingHistory. */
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
