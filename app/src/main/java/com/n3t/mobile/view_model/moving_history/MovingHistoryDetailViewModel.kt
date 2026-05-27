package com.n3t.mobile.view_model.moving_history

import android.location.Location
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.ViewModel
import com.n3t.mobile.data.model.tracking.TrackingHistoryInformation
import com.n3t.mobile.utils.TimeUtils
import com.n3t.mobile.utils.extensions.distance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Mo ta vai tro cua MovingHistoryDetailViewModel trong module hien tai. */
class MovingHistoryDetailViewModel : ViewModel() {
    private val playerTimer = Handler(Looper.getMainLooper())
    private var playerTask: Runnable? = null

    private var _currentTimePlay: Long? = null

    private var _historyInformation: ArrayList<TrackingHistoryInformation>? = null
    val historyInformation: ArrayList<TrackingHistoryInformation>?
        get() = _historyInformation

    private var _isPlay = MutableStateFlow(false)
    val isPlay: StateFlow<Boolean> = _isPlay.asStateFlow()

    private var _progressValue = MutableStateFlow(0f)
    val progressValue: StateFlow<Float> = _progressValue.asStateFlow()

    private var speed = MutableStateFlow(1)
    val speedValue: StateFlow<Int> = speed.asStateFlow()
    /** Xu ly nghiep vu cua ham setSpeed. */
    fun setSpeed(speed: Int) {
        this.speed.value = speed
    }

    private var _currentLocation = MutableStateFlow(Location(""))
    val currentLocation: StateFlow<Location> = _currentLocation.asStateFlow()

    private var _waypoint = MutableStateFlow<TrackingHistoryInformation?>(null)
    val waypoint: StateFlow<TrackingHistoryInformation?> = _waypoint.asStateFlow()

    private var _destination = MutableStateFlow<TrackingHistoryInformation?>(null)
    val destination: StateFlow<TrackingHistoryInformation?> = _destination.asStateFlow()

    private var _waypointName = MutableStateFlow("-")
    val waypointName: StateFlow<String> = _waypointName.asStateFlow()

    private var _destinationName = MutableStateFlow("-")
    val destinationName: StateFlow<String> = _destinationName.asStateFlow()

    private var _timeString = MutableStateFlow("-")
    val timeString: StateFlow<String> = _timeString.asStateFlow()

    private var _distance = MutableStateFlow("-")
    val distance: StateFlow<String> = _distance.asStateFlow()

    private var _duration = MutableStateFlow("-")
    val duration: StateFlow<String> = _duration.asStateFlow()

    private var _averageSpeed = MutableStateFlow(0)
    val averageSpeed: StateFlow<Int> = _averageSpeed.asStateFlow()

    private var _overSpeed = MutableStateFlow(0)
    val overSpeed: StateFlow<Int> = _overSpeed.asStateFlow()

    /** Xu ly nghiep vu cua ham setHistoryInformation. */
    fun setHistoryInformation(tripInformation: ArrayList<TrackingHistoryInformation>) {
        try {
            Log.d("MovingHistory", "setHistoryInformation requested with size: ${tripInformation.size}")
            _historyInformation = tripInformation

            if (tripInformation.size < 2) {
                Log.e("MovingHistory", "Trip history size < 2! Rendering fallback text.")
                _distance.value = "Size: ${tripInformation.size}"
                _waypointName.value = "Not enough pts"
                _destinationName.value = "Not enough pts"
                return
            }

            val waypoint = tripInformation.first()
            val destination = tripInformation.last()

            _waypoint.value = waypoint
            _destination.value = destination
            _waypointName.value = waypoint.name ?: "-"
            _destinationName.value = destination.name ?: "-"
            _timeString.value = getTimeString(waypoint, destination)
            _duration.value = getDuration(waypoint, destination)
            _distance.value = getDistance(tripInformation)
            _averageSpeed.value = getSpeedAverage(tripInformation)
            _overSpeed.value = getNumberOverSpeedLimit(tripInformation)

            Log.d("MovingHistory", "Successfully generated stats. distance: ${_distance.value}, duration: ${_duration.value}, time: ${_timeString.value}")

            resetProgress(waypoint)
            _isPlay.value = false
            speed.value = 1
        } catch (e: Exception) {
            Log.e("MovingHistory", "Exception in setHistoryInformation: ${e.message}", e)
            _timeString.value = "Exception"
            _distance.value = "Err: ${e.message?.take(20)}"
        }
    }

    /** Xu ly nghiep vu cua ham togglePlay. */
    fun togglePlay(playing: Boolean? = null) {
        val waypoint = _waypoint.value ?: return
        val destination = _destination.value ?: return
        val tripInformation = _historyInformation ?: return

        if (_currentTimePlay == waypoint.timestamp || _currentTimePlay == null || _currentTimePlay!! >= destination.timestamp) {
            resetProgress(waypoint)
        }

        val currentIsPlay = _isPlay.value
        _isPlay.value = when (playing) {
            null -> !currentIsPlay
            else -> playing
        }

        if (isPlay.value) {
            playerTask?.let {
                playerTimer.removeCallbacks(it)
            }
            startTimer(waypoint, destination, tripInformation)
        } else {
            playerTask?.let {
                playerTimer.removeCallbacks(it)
            }
        }
    }

    /** Xu ly nghiep vu cua ham stopTimer. */
    fun stopTimer() {
        playerTask?.let {
            playerTimer.removeCallbacks(it)
        }
    }

    /** Xu ly nghiep vu cua ham resetProgress. */
    private fun resetProgress(waypoint: TrackingHistoryInformation) {
        _currentTimePlay = waypoint.timestamp
        _progressValue.value = 0f
        _currentLocation.value = Location("").apply {
            latitude = waypoint.lat
            longitude = waypoint.lon
            bearing = waypoint.bearing.toFloat()
        }
    }

    /** Xu ly nghiep vu cua ham onProgressChanged. */
    fun onProgressChanged(progress: Float) {
        val waypoint = _waypoint.value ?: return
        val destination = _destination.value ?: return
        val tripInformation = _historyInformation ?: return
        if (tripInformation.size < 2) {
            return
        }

        val totalTime: Long = destination.timestamp - waypoint.timestamp
        val currentTime = waypoint.timestamp + (totalTime * progress).toLong()

        val currentTracking = getTrackingHistoryStep(currentTime, tripInformation)

        _currentLocation.value = Location("").apply {
            latitude = currentTracking.lat
            longitude = currentTracking.lon
            bearing = currentTracking.bearing.toFloat()
        }
        _currentTimePlay = currentTracking.timestamp

        if (currentTracking.timestamp == destination.timestamp) {
            _isPlay.value = false
        }
    }

    /** Xu ly nghiep vu cua ham startTimer. */
    private fun startTimer(
        waypoint: TrackingHistoryInformation,
        destination: TrackingHistoryInformation,
        tripInformation: ArrayList<TrackingHistoryInformation>
    ) {
        playerTask = object : Runnable {
            /** Xu ly nghiep vu cua ham run. */
            override fun run() {
                val time = (_currentTimePlay ?: waypoint.timestamp)

                val totalDuration = destination.timestamp - waypoint.timestamp
                val progressValue = (time - waypoint.timestamp) / (totalDuration.toFloat())
                _progressValue.value = max(0f, min(1f, progressValue))
                if (_progressValue.value == 1f) {
                    _currentTimePlay = destination.timestamp
                    _isPlay.value = false
                    playerTimer.removeCallbacks(playerTask!!)
                    return
                }

                val trackingHistories = getTrackingHistoryFromTime(time, tripInformation)
                val currentTracking = trackingHistories.first()
                val nextTracking = trackingHistories.lastOrNull()

                _currentLocation.value = Location("").apply {
                    latitude = currentTracking.lat
                    longitude = currentTracking.lon
                    bearing = currentTracking.bearing.toFloat()
                }

                if (nextTracking == null) {
                    _currentTimePlay = destination.timestamp
                    _isPlay.value = false
                    playerTimer.removeCallbacks(playerTask!!)
                    return
                }

                val deltaTime = nextTracking.timestamp - time
                _currentTimePlay = nextTracking.timestamp
                playerTimer.postDelayed(this, deltaTime / speed.value)
            }
        }
        playerTimer.postDelayed(playerTask!!, 0)
    }

    /** Xu ly nghiep vu cua ham getTrackingHistoryFromTime. */
    private fun getTrackingHistoryFromTime(
        currentTime: Long,
        tripInformation: ArrayList<TrackingHistoryInformation>
    ): List<TrackingHistoryInformation> {
        val trackingHistories = mutableListOf<TrackingHistoryInformation>()
        for (i in 0 until tripInformation.size) {
            if (tripInformation[i].timestamp == currentTime) {
                trackingHistories.add(tripInformation[i])
                if (i + 1 < tripInformation.size) {
                    trackingHistories.add(tripInformation[i + 1])
                }
            }
        }
        return trackingHistories
    }

    /** Xu ly nghiep vu cua ham getTrackingHistoryStep. */
    private fun getTrackingHistoryStep(
        currentTime: Long,
        tripInformation: ArrayList<TrackingHistoryInformation>
    ): TrackingHistoryInformation {
        try {
            if (currentTime <= tripInformation.first().timestamp) {
                return tripInformation.first()
            }

            if (currentTime >= tripInformation.last().timestamp) {
                return tripInformation.last()
            }

            for (i in 0 until tripInformation.size) {
                if (tripInformation[tripInformation.size - 1 - i].timestamp <= currentTime) {
                    return tripInformation[tripInformation.size - 1 - i]
                }
            }

            return tripInformation.first()
        } catch (_: Exception) {
            return tripInformation.first()
        }
    }

    /** Xu ly nghiep vu cua ham getTimeString. */
    private fun getTimeString(
        waypoint: TrackingHistoryInformation,
        destination: TrackingHistoryInformation
    ): String {
        val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val startTime = sdf.format(java.util.Date(waypoint.timestamp))
        val endTime = sdf.format(java.util.Date(destination.timestamp))
        return "$startTime - $endTime"
    }

    /** Xu ly nghiep vu cua ham getDuration. */
    private fun getDuration(
        waypoint: TrackingHistoryInformation,
        destination: TrackingHistoryInformation
    ): String {
        val seconds = (destination.timestamp - waypoint.timestamp) / 1000
        val minutes = seconds / 60.0

        return if (minutes >= 60) {
            ((minutes / 6).roundToInt().toDouble() / 10.0).toString() + " h"
        } else {
            minutes.roundToInt().toString() + " p"
        }
    }

    /** Xu ly nghiep vu cua ham getDistance. */
    private fun getDistance(tripInformation: ArrayList<TrackingHistoryInformation>): String {
        var distance = 0.0
        for (i in 1 until tripInformation.size) {
            distance += tripInformation[i].distance(tripInformation[i - 1])
        }

        return if (distance >= 1000) {
            ((distance / 100).roundToInt().toDouble() / 10).toString() + " km"
        } else {
            distance.roundToInt().toString() + " m"
        }
    }

    /** Xu ly nghiep vu cua ham getSpeedAverage. */
    private fun getSpeedAverage(tripInformation: ArrayList<TrackingHistoryInformation>): Int {
        var totalSpeed = 0.0
        tripInformation.forEach {
            totalSpeed += it.speedCurrent ?: 0
        }

        return try {
            (((totalSpeed * 10.0) / tripInformation.size).roundToInt()
                .toDouble() / 10.0).roundToInt()
        } catch (_: Exception) {
            0
        }
    }

    /** Xu ly nghiep vu cua ham getNumberOverSpeedLimit. */
    private fun getNumberOverSpeedLimit(tripInformation: ArrayList<TrackingHistoryInformation>): Int {
        var count = 0
        var countOverSpeed = 0
        tripInformation.forEach {
            if ((it.speedCurrent ?: 0) > it.speedMax) {
                count += 1
            } else {
                count = 0
            }
            if (count == 3) {
                countOverSpeed++
            }
        }

        return countOverSpeed
    }
}
