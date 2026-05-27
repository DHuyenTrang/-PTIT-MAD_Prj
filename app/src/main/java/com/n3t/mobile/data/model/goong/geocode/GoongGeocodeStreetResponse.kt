package com.n3t.mobile.data.model.goong.geocode

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua GoongGeocodeStreetResponse trong module hien tai. */
data class GoongGeocodeStreetResponse(
    @SerializedName("results") val results: List<GoongGeocodeStreetResult>?,
    @SerializedName("status") val status: String?
)

/** Mo ta vai tro cua GoongGeocodeStreetResult trong module hien tai. */
data class GoongGeocodeStreetResult(
    @SerializedName("formatted_address") val formattedAddress: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("address") val address: String?
)
