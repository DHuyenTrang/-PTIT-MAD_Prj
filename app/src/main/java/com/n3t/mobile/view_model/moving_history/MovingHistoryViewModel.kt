package com.n3t.mobile.view_model.moving_history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.n3t.mobile.data.model.api_util.right
import com.n3t.mobile.data.model.api_util.isRight
import com.n3t.mobile.data.model.tracking.TrackingHistoryInformation
import com.n3t.mobile.data.model.tracking.TrackingHistoryLocationName
import com.n3t.mobile.data.repositories.TrackingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

/** Mo ta vai tro cua MovingHistoryViewModel trong module hien tai. */
class MovingHistoryViewModel(private val trackingRepository: TrackingRepository) : ViewModel() {
    private val _trackingInformation = MutableStateFlow<List<ArrayList<TrackingHistoryInformation>>>(emptyList())
    val trackingInformation: StateFlow<List<ArrayList<TrackingHistoryInformation>>> = _trackingInformation.asStateFlow()

    private val _cacheTrackingInformation = mutableMapOf<String, List<ArrayList<TrackingHistoryInformation>>>()

    private val _dateSelected = MutableStateFlow(System.currentTimeMillis())
    val dateSelected: StateFlow<Long> = _dateSelected.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** Xu ly nghiep vu cua ham setDateSelected. */
    fun setDateSelected(date: Long) {
        _dateSelected.value = date
        getTrackingHistory(date)
    }

    /** Xu ly nghiep vu cua ham getTrackingHistory. */
    fun getTrackingHistory(date: Long) = viewModelScope.launch {
        _isLoading.value = true
        _trackingInformation.value = emptyList()

        val beginTime = startOfDay(date)
        val endTime = endOfDay(date)

        if (_cacheTrackingInformation.containsKey("$beginTime")) {
            _trackingInformation.value = _cacheTrackingInformation["$beginTime"] ?: emptyList()
            _isLoading.value = false

            val currentTime = System.currentTimeMillis()
            val isToday = currentTime - date < 86400000

            if (!isToday) {
                return@launch
            }
        }

        val response = trackingRepository.trackingHistory(beginTime, endTime)
        if (response.isRight()) {
            val trackingInfo = response.right ?: emptyList()
            if (trackingInfo.isEmpty()) {
                _isLoading.value = false
                return@launch
            }

            val trackingInformationSort = trackingInfo.sortedBy { it.timestamp }
            val listTrackingInformation: ArrayList<ArrayList<TrackingHistoryInformation>> = arrayListOf()
            var splitTrackingInformation = arrayListOf<TrackingHistoryInformation>()

            for (i in trackingInformationSort.indices) {
                val item = trackingInformationSort[i]
                if (i == 0) {
                    splitTrackingInformation.add(item)
                    if (trackingInformationSort.size == 1) {
                        listTrackingInformation.add(splitTrackingInformation)
                    }
                } else {
                    val preItem = trackingInformationSort[i - 1]
                    if (item.timestamp - preItem.timestamp > 1800000) {
                        if (splitTrackingInformation.isNotEmpty()) {
                            listTrackingInformation.add(splitTrackingInformation)
                            splitTrackingInformation = arrayListOf()
                        }
                        splitTrackingInformation.add(item)
                        if (i == trackingInformationSort.size - 1) {
                            listTrackingInformation.add(splitTrackingInformation)
                        }
                    } else {
                        splitTrackingInformation.add(item)
                        if (i == trackingInformationSort.size - 1) {
                            listTrackingInformation.add(splitTrackingInformation)
                        }
                    }
                }
            }

            val listTrackingToQuery = arrayListOf<Map<String, Double>>()

            listTrackingInformation.forEach {
                listTrackingToQuery.add(mapOf("lat" to it.first().lat, "lon" to it.first().lon))
                listTrackingToQuery.add(mapOf("lat" to it.last().lat, "lon" to it.last().lon))
            }

            trackingReverseMultipleLocation(beginTime, listTrackingToQuery, listTrackingInformation)
        } else {
            _isLoading.value = false
        }
    }

    /** Xu ly nghiep vu cua ham trackingReverseMultipleLocation. */
    private fun trackingReverseMultipleLocation(
        date: Long,
        listTrackingToQuery: List<Map<String, Double>>,
        listTrackingInformation: ArrayList<ArrayList<TrackingHistoryInformation>>,
    ) = viewModelScope.launch {
        if (listTrackingToQuery.isNotEmpty()) {
            val response = trackingRepository.trackingReverseMultipleLocation(listTrackingToQuery)
            if (response.isRight()) {
                val trackingHistoryLocationName = response.right
                val list = listTrackingInformation.map {
                    val newItem = it
                    newItem.first().name = findPlaceName(trackingHistoryLocationName, it.first()) ?: "Không tên"
                    newItem.last().name = findPlaceName(trackingHistoryLocationName, it.last()) ?: "Không tên"
                    newItem
                }
                _trackingInformation.value = list
                _cacheTrackingInformation["$date"] = list
            } else {
                val list = listTrackingInformation.map {
                    val newItem = it
                    newItem.first().name = "Không tên"
                    newItem.last().name = "Không tên"
                    newItem
                }
                _trackingInformation.value = list
                _cacheTrackingInformation["$date"] = list
            }
        }
        _isLoading.value = false
    }

    /** Xu ly nghiep vu cua ham findPlaceName. */
    private fun findPlaceName(
        listLocationName: List<TrackingHistoryLocationName>?,
        trackingHistoryInfo: TrackingHistoryInformation?
    ): String? {
        if (listLocationName == null || trackingHistoryInfo == null) return null
        val findItem = listLocationName.find { it.lat == trackingHistoryInfo.lat && it.lon == trackingHistoryInfo.lon }
        return findItem?.name
    }

    /** Xu ly nghiep vu cua ham startOfDay. */
    private fun startOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /** Xu ly nghiep vu cua ham endOfDay. */
    private fun endOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}
