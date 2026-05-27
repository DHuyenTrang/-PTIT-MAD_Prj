package com.n3t.mobile.view_model.save_place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.datasources.local.AppStore
import com.n3t.mobile.data.model.place_flow.PlaceDetailUiModel
import com.n3t.mobile.data.model.place_flow.CoordinateModel
import com.n3t.mobile.data.model.location.LocationRequest
import com.n3t.mobile.data.repositories.LocationRepository
import com.n3t.mobile.data.model.api_util.whenLeftRight
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Mo ta vai tro cua PlaceCategory trong module hien tai. */
enum class PlaceCategory {
    HOME, OFFICE, FAVORITE
}

/** Mo ta vai tro cua SavePlaceUiState trong module hien tai. */
data class SavePlaceUiState(
    val savedPlaces: List<PlaceDetailUiModel> = emptyList(),
    val homePlace: PlaceDetailUiModel? = null,
    val officePlace: PlaceDetailUiModel? = null,
    val isLoading: Boolean = false
)

/** Mo ta vai tro cua SavePlaceViewModel trong module hien tai. */
class SavePlaceViewModel(
    private val appStore: AppStore,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavePlaceUiState(isLoading = true))
    val uiState: StateFlow<SavePlaceUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    /** Xu ly nghiep vu cua ham loadData. */
    fun loadData() {
        // Load initial local data
        _uiState.value = _uiState.value.copy(
            savedPlaces = appStore.getFavoritesPlacesList(),
            homePlace = appStore.getHomePlaceDetail(),
            officePlace = appStore.getOfficePlaceDetail(),
            isLoading = true
        )
        
        // Sync API in background
        viewModelScope.launch {
            val response = locationRepository.getFavoriteLocations()
            response.whenLeftRight(
                { _uiState.value = _uiState.value.copy(isLoading = false) }, 
                { locations ->
                    val apiPlaces = locations.map {
                        PlaceDetailUiModel(
                            placeId = it.id.toString(),
                            name = it.name ?: "",
                            formattedAddress = it.address ?: "",
                            latitude = it.latitude ?: 0.0,
                            longitude = it.longitude ?: 0.0
                        )
                    }
                    
                    // Always synchronize and overwrite local favorites list according to backend definition
                    appStore.setFavoritesPlacesList(apiPlaces)
                    
                    _uiState.value = _uiState.value.copy(
                        savedPlaces = apiPlaces,
                        homePlace = appStore.getHomePlaceDetail(),
                        officePlace = appStore.getOfficePlaceDetail(),
                        isLoading = false
                    )
                }
            )
        }
    }

    /** Xu ly nghiep vu cua ham savePlace. */
    fun savePlace(place: PlaceDetailUiModel, category: PlaceCategory) {
        when (category) {
            PlaceCategory.HOME -> appStore.setHomePlaceDetail(place)
            PlaceCategory.OFFICE -> appStore.setOfficePlaceDetail(place)
            PlaceCategory.FAVORITE -> {
                appStore.addFavoritePlace(place)
                viewModelScope.launch {
                    val request = LocationRequest(
                        name = place.name,
                        address = place.formattedAddress,
                        latitude = place.latitude,
                        longitude = place.longitude
                    )
                    locationRepository.addFavoriteLocation(request)
                    locationRepository.saveSearchHistory(request) // Optional based on endpoint usages, let's keep it robust!
                    loadData()
                }
            }
        }
        loadData() // local fast update
    }

    /** Xu ly nghiep vu cua ham deleteFavoritePlace. */
    fun deleteFavoritePlace(placeId: String) {
        appStore.removeFavoritePlace(placeId)
        loadData()
    }

    /** Xu ly nghiep vu cua ham deleteHome. */
    fun deleteHome() {
        appStore.clearHomePlace()
        loadData()
    }

    /** Xu ly nghiep vu cua ham deleteOffice. */
    fun deleteOffice() {
        appStore.clearOfficePlace()
        loadData()
    }

    /** Xu ly nghiep vu cua ham deletePlace. */
    fun deletePlace(place: PlaceDetailUiModel) {
        val home = uiState.value.homePlace
        val office = uiState.value.officePlace
        
        when {
            place.placeId == home?.placeId -> deleteHome()
            place.placeId == office?.placeId -> deleteOffice()
            else -> deleteFavoritePlace(place.placeId)
        }
    }
}
