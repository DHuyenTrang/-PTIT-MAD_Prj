package com.n3t.mobile.data.model.google.places

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua GoongAutocompleteResponse trong module hien tai. */
data class GoongAutocompleteResponse(
    @SerializedName("predictions") val predictions: List<GoongPrediction> = emptyList(),
    @SerializedName("status") val status: String? = null
)

/** Mo ta vai tro cua GoongPrediction trong module hien tai. */
data class GoongPrediction(
    @SerializedName("description") val description: String? = null,
    @SerializedName("place_id") val placeId: String? = null,
    @SerializedName("structured_formatting") val structuredFormatting: GoongStructuredFormatting? = null,
    @SerializedName("distance_meters") val distanceMeters: Int? = null
)

/** Mo ta vai tro cua GoongStructuredFormatting trong module hien tai. */
data class GoongStructuredFormatting(
    @SerializedName("main_text") val mainText: String? = null,
    @SerializedName("secondary_text") val secondaryText: String? = null
)

/** Mo ta vai tro cua GoongPlaceDetailsResponse trong module hien tai. */
data class GoongPlaceDetailsResponse(
    @SerializedName("result") val result: GoongPlaceResult? = null,
    @SerializedName("status") val status: String? = null
)

/** Mo ta vai tro cua GoongPlaceResult trong module hien tai. */
data class GoongPlaceResult(
    @SerializedName("place_id") val placeId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("formatted_address") val formattedAddress: String? = null,
    @SerializedName("geometry") val geometry: GoongGeometry? = null
)

/** Mo ta vai tro cua GoongGeometry trong module hien tai. */
data class GoongGeometry(
    @SerializedName("location") val location: GoongLocation? = null
)

/** Mo ta vai tro cua GoongLocation trong module hien tai. */
data class GoongLocation(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lng") val lng: Double
)
