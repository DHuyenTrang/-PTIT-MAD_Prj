package com.n3t.mobile.view_model.license_plate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.api_util.whenLeftRight
import com.n3t.mobile.data.model.car.AddLicensePlateRequest
import com.n3t.mobile.data.model.car.LookupLicensePlateRequest
import com.n3t.mobile.data.model.car.RequestDeleteLicensePlate
import com.n3t.mobile.data.model.car.TrafficInfoModel
import com.n3t.mobile.data.repositories.LicensePlateRepository
import com.google.gson.JsonElement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Mo ta vai tro cua LicensePlateViewModel trong module hien tai. */
class LicensePlateViewModel(private val licensePlateRepository: LicensePlateRepository) : ViewModel() {

    val regexPattern = Regex("^\\d{2}[a-zA-Z]{2}-\\d{3}\\.\\d{2}\$")
    val regexPattern2 = Regex("^\\d{2}[a-zA-Z]{2}-\\d{4}\$")
    val regexPattern3 = Regex("^\\d{2}[a-zA-Z]-\\d{4}\$")
    val regexPattern4 = Regex("^\\d{2}[a-zA-Z]-\\d{3}\\.\\d{2}\$")

    private val _licensePlates = MutableStateFlow<List<String>>(emptyList())
    val licensePlates: StateFlow<List<String>> = _licensePlates.asStateFlow()

    private val _licensePlatesQuery = MutableStateFlow<List<TrafficInfoModel>>(emptyList())
    val licensePlatesQuery: StateFlow<List<TrafficInfoModel>> = _licensePlatesQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _haveFine = MutableStateFlow(false)
    val haveFine: StateFlow<Boolean> = _haveFine.asStateFlow()

    private val _responseAddLicensePlateResult = MutableStateFlow<Either<Failure, JsonElement?>?>(null)
    val responseAddLicensePlateResult: StateFlow<Either<Failure, JsonElement?>?> = _responseAddLicensePlateResult.asStateFlow()

    private val _responseDeleteLicensePlate = MutableStateFlow<Either<Failure, JsonElement?>?>(null)
    val responseDeleteLicensePlate: StateFlow<Either<Failure, JsonElement?>?> = _responseDeleteLicensePlate.asStateFlow()

    init {
        getLicensePlates()
    }

    /** Xu ly nghiep vu cua ham getLicensePlates. */
    fun getLicensePlates() = viewModelScope.launch {
        val response = licensePlateRepository.getLicensePlates()
        response.whenLeftRight(
            {
                // handle failure silently or message
            },
            { listResults ->
                _licensePlates.value = listResults
            }
        )
    }

    /** Xu ly nghiep vu cua ham licensePlatesQuery. */
    fun licensePlatesQuery(licensePlate: String) = viewModelScope.launch {
        _isLoading.value = true
        
        // MOCK: No backend available yet. Default to 'no violations'
        kotlinx.coroutines.delay(1000) // Simulate slight network delay
        
        _haveFine.value = true
        _licensePlatesQuery.value = emptyList()
        
        _isLoading.value = false
    }

    /** Xu ly nghiep vu cua ham addLicensePlate. */
    fun addLicensePlate(licensePlate: String) = viewModelScope.launch {
        val request = AddLicensePlateRequest(licensePlate = licensePlate)
        val response = licensePlateRepository.addLicensePlate(request)
        _responseAddLicensePlateResult.value = response
        response.whenLeftRight(
            {
                // Failure
            },
            {
                // Success, fetch again
                getLicensePlates()
            }
        )
    }

    /** Xu ly nghiep vu cua ham deleteLicensePlate. */
    fun deleteLicensePlate(arrayLicensePlate: List<String>) = viewModelScope.launch {
        val request = RequestDeleteLicensePlate(licensePlates = arrayLicensePlate)
        val response = licensePlateRepository.deleteLicensePlate(request)
        _responseDeleteLicensePlate.value = response
        response.whenLeftRight(
            {
                // Failure
            },
            {
                val currentList = _licensePlates.value.toMutableList()
                currentList.removeAll(arrayLicensePlate)
                _licensePlates.value = currentList
            }
        )
    }

    /** Xu ly nghiep vu cua ham clearMessage. */
    fun clearMessage() {
        _message.value = null
    }
    
    /** Xu ly nghiep vu cua ham resetAddResult. */
    fun resetAddResult() {
        _responseAddLicensePlateResult.value = null
    }

    /** Xu ly nghiep vu cua ham resetDeleteResult. */
    fun resetDeleteResult() {
        _responseDeleteLicensePlate.value = null
    }
}
