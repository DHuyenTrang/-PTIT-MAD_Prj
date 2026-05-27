package com.n3t.mobile.core.mapbox.location.replay

import android.animation.ValueAnimator
import android.location.Location
import com.n3t.mobile.core.mapbox.navigation.PuckAnimationEvaluator
import com.n3t.mobile.core.mapbox.utils.ifNonNull
import com.mapbox.geojson.Point
import com.mapbox.maps.plugin.locationcomponent.LocationComponentConstants
import com.mapbox.maps.plugin.locationcomponent.LocationConsumer
import com.mapbox.maps.plugin.locationcomponent.LocationProvider
import java.util.concurrent.CopyOnWriteArraySet

/** Mo ta vai tro cua ReplayLocationProvider trong module hien tai. */
class ReplayLocationProvider : LocationProvider {
    private val locationConsumers = CopyOnWriteArraySet<LocationConsumer>()

    var lastLocation: Location? = null
        private set

    var lastKeyPoints: List<Location> = emptyList()
        private set

    /** Xu ly nghiep vu cua ham registerLocationConsumer. */
    override fun registerLocationConsumer(locationConsumer: LocationConsumer) {
        if (locationConsumers.add(locationConsumer)) {
            ifNonNull(lastLocation, lastKeyPoints) { location, keyPoints ->
                locationConsumer.notifyLocationUpdates(
                    location,
                    keyPoints,
                    latLngTransitionOptions = {
                        this.duration = 0
                    },
                    bearingTransitionOptions = {
                        this.duration = 0
                    }
                )
            }
        }
    }

    /** Xu ly nghiep vu cua ham unRegisterLocationConsumer. */
    override fun unRegisterLocationConsumer(locationConsumer: LocationConsumer) {
        locationConsumers.remove(locationConsumer)
    }

    /** Xu ly nghiep vu cua ham changePosition. */
    fun changePosition(
        location: Location,
        keyPoints: List<Location> = emptyList(),
        latLngTransitionOptions: (ValueAnimator.() -> Unit)? = null,
        bearingTransitionOptions: (ValueAnimator.() -> Unit)? = null
    ) {
        locationConsumers.forEach {
            it.notifyLocationUpdates(
                location,
                keyPoints,
                latLngTransitionOptions,
                bearingTransitionOptions
            )
        }
        lastLocation = location
        lastKeyPoints = keyPoints
    }

    /** Xu ly nghiep vu cua ham changePosition. */
    fun changePosition(
        point: Point,
        bearing: Double,
        keyPoints: List<Point> = emptyList(),
        latLngTransitionOptions: (ValueAnimator.() -> Unit)? = null,
        bearingTransitionOptions: (ValueAnimator.() -> Unit)? = null
    ) {
        val location = Location("ReplayLocationProvider").apply {
            latitude = point.latitude()
            longitude = point.longitude()
            this.bearing = bearing.toFloat()
        }
        val keyPointsLocation = keyPoints.map {
            Location("ReplayLocationProvider").apply {
                latitude = it.latitude()
                longitude = it.longitude()
                this.bearing = bearing.toFloat()
            }
        }

        changePosition(
            location,
            keyPointsLocation,
            latLngTransitionOptions,
            bearingTransitionOptions
        )
    }

    /** Xu ly nghiep vu cua ham LocationConsumer. */
    private fun LocationConsumer.notifyLocationUpdates(
        location: Location,
        keyPoints: List<Location>,
        latLngTransitionOptions: (ValueAnimator.() -> Unit)? = null,
        bearingTransitionOptions: (ValueAnimator.() -> Unit)? = null
    ) {
        val latLngUpdates = if (keyPoints.isNotEmpty()) {
            keyPoints.map { Point.fromLngLat(it.longitude, it.latitude) }.toTypedArray()
        } else {
            arrayOf(Point.fromLngLat(location.longitude, location.latitude))
        }
        val bearingUpdates = if (keyPoints.isNotEmpty()) {
            keyPoints.map { it.bearing.toDouble() }.toDoubleArray()
        } else {
            doubleArrayOf(location.bearing.toDouble())
        }

        this.onLocationUpdated(
            location = latLngUpdates,
            options = locationAnimatorOptions(latLngUpdates, latLngTransitionOptions)
        )
        this.onBearingUpdated(bearing = bearingUpdates, options = bearingTransitionOptions)
    }

    /** Xu ly nghiep vu cua ham locationAnimatorOptions. */
    private fun locationAnimatorOptions(
        keyPoints: Array<Point>,
        clientOptions: (ValueAnimator.() -> Unit)?
    ): (ValueAnimator.() -> Unit) {
        val evaluator = PuckAnimationEvaluator(keyPoints)
        return {
            // TODO: Remove setDuration once patched in MapsSDK https://github.com/mapbox/mapbox-maps-android/issues/1446
            duration = LocationComponentConstants.DEFAULT_INTERVAL_MILLIS
            evaluator.installIn(this)
            clientOptions?.also { apply(it) }
        }
    }
}

