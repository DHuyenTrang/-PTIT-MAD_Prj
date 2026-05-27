package com.n3t.mobile.data.model.tracking

/** Mo ta vai tro cua TrackingHistoryTripInformation trong module hien tai. */
data class TrackingHistoryTripInformation(
	val waypoint: TrackingHistoryInformation,
	val destination: TrackingHistoryInformation,
	val waypointName: TrackingHistoryLocationName,
	val destinationName: TrackingHistoryLocationName,
)

