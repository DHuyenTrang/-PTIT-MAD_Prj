package com.n3t.mobile.data.datasources.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.n3t.mobile.data.model.common.MapStyleURL
import com.n3t.mobile.data.model.common.ThemeMode
import com.n3t.mobile.data.model.common.getStyleUrl
import com.n3t.mobile.data.model.map.MapType
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel

/** Mo ta vai tro cua AppStore trong module hien tai. */
class AppStore(context: Context) {
    private val prefFileName = "n3t_prefs"
    private var _storage: SharedPreferences =
        context.getSharedPreferences(prefFileName, Context.MODE_PRIVATE)
    private val gson = Gson()

    // ====== ACCESS TOKEN ======
    /** Xu ly nghiep vu cua ham getAccessToken. */
    fun getAccessToken(): String? {
        return try {
            _storage.getString(PrefKeys.accessToken, null)
        } catch (e: Exception) {
            null
        }
    }

    /** Xu ly nghiep vu cua ham setAccessToken. */
    fun setAccessToken(accessToken: String?) {
        _storage.edit().putString(PrefKeys.accessToken, accessToken).apply()
    }

    /** Xu ly nghiep vu cua ham clearAccessToken. */
    fun clearAccessToken() {
        _storage.edit().remove(PrefKeys.accessToken).apply()
    }

    // ====== REFRESH TOKEN ======
    /** Xu ly nghiep vu cua ham getRefreshToken. */
    fun getRefreshToken(): String? {
        return _storage.getString(PrefKeys.refreshToken, null)
    }

    /** Xu ly nghiep vu cua ham setRefreshToken. */
    fun setRefreshToken(refreshToken: String?) {
        _storage.edit().putString(PrefKeys.refreshToken, refreshToken).apply()
    }

    /** Xu ly nghiep vu cua ham clearRefreshToken. */
    fun clearRefreshToken() {
        _storage.edit().remove(PrefKeys.refreshToken).apply()
    }

    // ====== EXPIRE TIME ======
    /** Xu ly nghiep vu cua ham getExpireTime. */
    fun getExpireTime(): Long {
        return _storage.getLong(PrefKeys.expireTime, 0)
    }

    /** Xu ly nghiep vu cua ham setExpireTime. */
    fun setExpireTime(expireTime: Long) {
        _storage.edit().putLong(PrefKeys.expireTime, expireTime).apply()
    }

    /** Xu ly nghiep vu cua ham clearExpireTime. */
    fun clearExpireTime() {
        _storage.edit().remove(PrefKeys.expireTime).apply()
    }

    // ====== USER INFO ======
    /** Xu ly nghiep vu cua ham getDisplayName. */
    fun getDisplayName(): String? {
        return _storage.getString(PrefKeys.displayName, null)
    }

    /** Xu ly nghiep vu cua ham setDisplayName. */
    fun setDisplayName(displayName: String?) {
        _storage.edit().putString(PrefKeys.displayName, displayName).apply()
    }

    /** Xu ly nghiep vu cua ham clearDisplayName. */
    fun clearDisplayName() {
        _storage.edit().remove(PrefKeys.displayName).apply()
    }

    /** Xu ly nghiep vu cua ham getPhoneNumber. */
    fun getPhoneNumber(): String? {
        return _storage.getString(PrefKeys.phoneNumber, null)
    }

    /** Xu ly nghiep vu cua ham setPhoneNumber. */
    fun setPhoneNumber(phoneNumber: String?) {
        _storage.edit().putString(PrefKeys.phoneNumber, phoneNumber).apply()
    }

    /** Xu ly nghiep vu cua ham clearPhoneNumber. */
    fun clearPhoneNumber() {
        _storage.edit().remove(PrefKeys.phoneNumber).apply()
    }

    /** Xu ly nghiep vu cua ham getCustomerId. */
    fun getCustomerId(): Int {
        return try {
            _storage.getInt(PrefKeys.customerId, -1)
        } catch (e: Exception) {
            -1
        }
    }

    /** Xu ly nghiep vu cua ham setCustomerId. */
    fun setCustomerId(customerId: Int) {
        _storage.edit().putInt(PrefKeys.customerId, customerId).apply()
    }

    /** Xu ly nghiep vu cua ham clearCustomerId. */
    fun clearCustomerId() {
        _storage.edit().remove(PrefKeys.customerId).apply()
    }

    // ====== LICENSE PLATE ======
    /** Xu ly nghiep vu cua ham getLicensePlate. */
    fun getLicensePlate(): String? {
        return _storage.getString(PrefKeys.licensePlate, null)
    }

    /** Xu ly nghiep vu cua ham setLicensePlate. */
    fun setLicensePlate(licensePlate: String?) {
        _storage.edit().putString(PrefKeys.licensePlate, licensePlate).apply()
    }

    /** Xu ly nghiep vu cua ham clearLicensePlate. */
    fun clearLicensePlate() {
        _storage.edit().remove(PrefKeys.licensePlate).apply()
    }

    // ====== PLACES ======
    /** Xu ly nghiep vu cua ham getRecentPlaces. */
    fun getRecentPlaces(): String? {
        return _storage.getString(PrefKeys.recentPlaces, null)
    }

    /** Xu ly nghiep vu cua ham setRecentPlaces. */
    fun setRecentPlaces(places: String?) {
        _storage.edit().putString(PrefKeys.recentPlaces, places).apply()
    }

    /** Xu ly nghiep vu cua ham clearRecentPlaces. */
    fun clearRecentPlaces() {
        _storage.edit().remove(PrefKeys.recentPlaces).apply()
    }

    /** Xu ly nghiep vu cua ham getFavoritesPlaces. */
    fun getFavoritesPlaces(): String? {
        return _storage.getString(PrefKeys.favoritesPlaces, null)
    }

    /** Xu ly nghiep vu cua ham setFavoritesPlaces. */
    fun setFavoritesPlaces(places: String?) {
        _storage.edit().putString(PrefKeys.favoritesPlaces, places).apply()
    }

    /** Xu ly nghiep vu cua ham clearFavoritesPlaces. */
    fun clearFavoritesPlaces() {
        _storage.edit().remove(PrefKeys.favoritesPlaces).apply()
    }

    /** Xu ly nghiep vu cua ham getHomePlace. */
    fun getHomePlace(): String? {
        return _storage.getString(PrefKeys.homePlace, null)
    }

    /** Xu ly nghiep vu cua ham setHomePlace. */
    fun setHomePlace(place: String?) {
        _storage.edit().putString(PrefKeys.homePlace, place).apply()
    }

    /** Xu ly nghiep vu cua ham clearHomePlace. */
    fun clearHomePlace() {
        _storage.edit().remove(PrefKeys.homePlace).apply()
    }

    /** Xu ly nghiep vu cua ham getOfficePlace. */
    fun getOfficePlace(): String? {
        return _storage.getString(PrefKeys.officePlace, null)
    }

    /** Xu ly nghiep vu cua ham setOfficePlace. */
    fun setOfficePlace(place: String?) {
        _storage.edit().putString(PrefKeys.officePlace, place).apply()
    }

    /** Xu ly nghiep vu cua ham clearOfficePlace. */
    fun clearOfficePlace() {
        _storage.edit().remove(PrefKeys.officePlace).apply()
    }

    // JSON Helpers for list and objects
    /** Xu ly nghiep vu cua ham getFavoritesPlacesList. */
    fun getFavoritesPlacesList(): List<PlaceDetailUiModel> {
        val json = getFavoritesPlaces() ?: return emptyList()
        val type = object : TypeToken<List<PlaceDetailUiModel>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Xu ly nghiep vu cua ham setFavoritesPlacesList. */
    fun setFavoritesPlacesList(list: List<PlaceDetailUiModel>) {
        val json = gson.toJson(list)
        setFavoritesPlaces(json)
    }

    /** Xu ly nghiep vu cua ham addFavoritePlace. */
    fun addFavoritePlace(place: PlaceDetailUiModel) {
        val list = getFavoritesPlacesList().toMutableList()
        list.removeAll { it.placeId == place.placeId }
        list.add(0, place)
        setFavoritesPlacesList(list)
    }

    /** Xu ly nghiep vu cua ham removeFavoritePlace. */
    fun removeFavoritePlace(placeId: String) {
        val list = getFavoritesPlacesList().toMutableList()
        list.removeAll { it.placeId == placeId }
        setFavoritesPlacesList(list)
    }

    /** Xu ly nghiep vu cua ham getHomePlaceDetail. */
    fun getHomePlaceDetail(): PlaceDetailUiModel? {
        val json = getHomePlace() ?: return null
        return try {
            gson.fromJson(json, PlaceDetailUiModel::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /** Xu ly nghiep vu cua ham setHomePlaceDetail. */
    fun setHomePlaceDetail(place: PlaceDetailUiModel?) {
        val json = if (place != null) gson.toJson(place) else null
        setHomePlace(json)
    }

    /** Xu ly nghiep vu cua ham getOfficePlaceDetail. */
    fun getOfficePlaceDetail(): PlaceDetailUiModel? {
        val json = getOfficePlace() ?: return null
        return try {
            gson.fromJson(json, PlaceDetailUiModel::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /** Xu ly nghiep vu cua ham setOfficePlaceDetail. */
    fun setOfficePlaceDetail(place: PlaceDetailUiModel?) {
        val json = if (place != null) gson.toJson(place) else null
        setOfficePlace(json)
    }

    // JSON Helpers for Recent Places
    /** Xu ly nghiep vu cua ham getRecentPlacesList. */
    fun getRecentPlacesList(): List<PlaceDetailUiModel> {
        val json = getRecentPlaces() ?: return emptyList()
        val type = object : TypeToken<List<PlaceDetailUiModel>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Xu ly nghiep vu cua ham setRecentPlacesList. */
    fun setRecentPlacesList(list: List<PlaceDetailUiModel>) {
        val json = gson.toJson(list)
        setRecentPlaces(json)
    }

    /** Xu ly nghiep vu cua ham addRecentPlace. */
    fun addRecentPlace(place: PlaceDetailUiModel) {
        val list = getRecentPlacesList().toMutableList()
        list.removeAll { it.placeId == place.placeId }
        list.add(0, place)
        if (list.size > 15) {
            list.removeLast()
        }
        setRecentPlacesList(list)
    }

    /** Xu ly nghiep vu cua ham removeRecentPlace. */
    fun removeRecentPlace(placeId: String) {
        val list = getRecentPlacesList().toMutableList()
        list.removeAll { it.placeId == placeId }
        setRecentPlacesList(list)
    }

    // ====== TRACKING ======
    /** Xu ly nghiep vu cua ham getTrackingHistoryState. */
    fun getTrackingHistoryState(): Boolean {
        return _storage.getBoolean(PrefKeys.trackingHistory, true)
    }

    /** Xu ly nghiep vu cua ham setTrackingHistoryState. */
    fun setTrackingHistoryState(isTracking: Boolean) {
        _storage.edit().putBoolean(PrefKeys.trackingHistory, isTracking).apply()
    }

    // ====== THEME ======
    /** Xu ly nghiep vu cua ham getTheme. */
    fun getTheme(): ThemeMode {
        return when (_storage.getString(PrefKeys.theme, "system")) {
            "light" -> ThemeMode.LIGHT
            "dark" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    /** Xu ly nghiep vu cua ham setTheme. */
    fun setTheme(theme: ThemeMode) {
        _storage.edit().putString(PrefKeys.theme, theme.name.lowercase()).apply()
    }

    /** Xu ly nghiep vu cua ham setDarkTheme. */
    fun setDarkTheme(isDark: Boolean) {
        _storage.edit().putBoolean(PrefKeys.isDarkTheme,isDark ).apply()
    }

    /** Xu ly nghiep vu cua ham getDarkTheme. */
    fun getDarkTheme(): Boolean {
        return _storage.getBoolean(PrefKeys.isDarkTheme,false)
    }

    /** Xu ly nghiep vu cua ham getMapStyleURL. */
    fun getMapStyleURL(): String {
        return when (_storage.getString(PrefKeys.mapStyleURL, "default")) {
            "satellite" -> MapStyleURL.SATELLITE.getStyleUrl()
            else -> MapStyleURL.DEFAULT.getStyleUrl()
        }
    }

    /** Xu ly nghiep vu cua ham setMapStyleURL. */
    fun setMapStyleURL(url: String) {
        _storage.edit().putString(PrefKeys.mapStyleURL, url).apply()
    }

    /** Xu ly nghiep vu cua ham getSoundSetting. */
    fun getSoundSetting(): String? {
        return _storage.getString(PrefKeys.soundSetting, null)
    }

    /** Xu ly nghiep vu cua ham setSoundSetting. */
    fun setSoundSetting(soundSetting: String) {
        _storage.edit().putString(PrefKeys.soundSetting, soundSetting).apply()
    }

    /** Xu ly nghiep vu cua ham getMapType. */
    fun getMapType(): MapType {
        return when (_storage.getString(PrefKeys.mapType, "MAP_3D")) {
            "SATELLITE" -> MapType.SATELLITE
            "MAP_3D" -> MapType.MAP_3D
            else -> MapType.MAP_3D
        }
    }

    /** Xu ly nghiep vu cua ham setMapType. */
    fun setMapType(mapType: String?) {
        _storage.edit().putString(PrefKeys.mapType, mapType).apply()
    }

    // ====== ONBOARDING ======
    /** Xu ly nghiep vu cua ham getOnboarding. */
    fun getOnboarding(): Boolean = _storage.getBoolean(PrefKeys.onboarding, false)

    /** Xu ly nghiep vu cua ham setOnboarding. */
    fun setOnboarding(value: Boolean) =
        _storage.edit().putBoolean(PrefKeys.onboarding, value).apply()

    // ====== CLEAR DATA ======
    /** Xu ly nghiep vu cua ham clearDataAuthen. */
    fun clearDataAuthen() {
        clearAccessToken()
        clearRefreshToken()
        clearExpireTime()
        clearDisplayName()
        clearPhoneNumber()
        clearLicensePlate()
        clearCustomerId()
    }

    /** Xu ly nghiep vu cua ham clearPersonalData. */
    fun clearPersonalData() {
        clearHomePlace()
        clearOfficePlace()
        clearFavoritesPlaces()
        clearRecentPlaces()
    }

    /** Xu ly nghiep vu cua ham clearAll. */
    fun clearAll() {
        clearDataAuthen()
        clearPersonalData()
    }
}
