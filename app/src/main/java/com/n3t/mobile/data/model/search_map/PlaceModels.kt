package com.n3t.mobile.data.model.search_map

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua PlaceResponseModel trong module hien tai. */
data class PlaceResponseModel(
    @SerializedName("predictions") val predictions: List<PlacePrediction>? = null,
)

/** Mo ta vai tro cua PlacePrediction trong module hien tai. */
data class PlacePrediction(
    @SerializedName("place_id") val placeId: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("structured_formatting") val structuredFormatting: StructuredFormatting? = null,
)

/** Mo ta vai tro cua StructuredFormatting trong module hien tai. */
data class StructuredFormatting(
    @SerializedName("main_text") val mainText: String? = null,
    @SerializedName("secondary_text") val secondaryText: String? = null,
)

/** Mo ta vai tro cua PlaceDetailResponseModel trong module hien tai. */
data class PlaceDetailResponseModel(
    @SerializedName("place_id") val placeId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("formatted_address") val formattedAddress: String? = null,
    @SerializedName("lat") val lat: Double? = null,
    @SerializedName("lng") val lng: Double? = null,
)

/** Mo ta vai tro cua SearchRouteRequest trong module hien tai. */
data class SearchRouteRequest(
    @SerializedName("origin") val origin: LatLng,
    @SerializedName("destination") val destination: LatLng,
    @SerializedName("vehicle") val vehicle: String = "car",
)

/** Mo ta vai tro cua LatLng trong module hien tai. */
data class LatLng(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lng") val lng: Double,
)
