package com.n3t.mobile.data.model.place_flow

import java.io.Serializable
import com.n3t.mobile.data.model.goong.directions.GoongRoute

/** Mo ta vai tro cua CoordinateModel trong module hien tai. */
data class CoordinateModel(
    val latitude: Double,
    val longitude: Double,
) : Serializable

/** Mo ta vai tro cua PlaceSuggestionUiModel trong module hien tai. */
data class PlaceSuggestionUiModel(
    val placeId: String,
    val title: String,
    val subtitle: String,
    val distanceMeters: Int? = null,
)

/** Mo ta vai tro cua PlaceDetailUiModel trong module hien tai. */
data class PlaceDetailUiModel(
    val placeId: String,
    val name: String,
    val formattedAddress: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Int? = null,
) : Serializable {
    val coordinate: CoordinateModel
        get() = CoordinateModel(latitude, longitude)
}

/** Mo ta vai tro cua RouteOptionUiModel trong module hien tai. */
data class RouteOptionUiModel(
    val id: String,
    val encodedPolyline: String,
    val distanceMeters: Int,
    val durationSeconds: Int,
    val durationText: String,
    val distanceText: String,
    val label: String,
    val isSelected: Boolean = false,
    val rawRoute: GoongRoute? = null,
) : Serializable

/** Mo ta vai tro cua NavigationStubArgs trong module hien tai. */
data class NavigationStubArgs(
    val destinationName: String,
    val destinationAddress: String,
    val origin: CoordinateModel,
    val destination: CoordinateModel,
    val selectedRoute: RouteOptionUiModel,
) : Serializable
