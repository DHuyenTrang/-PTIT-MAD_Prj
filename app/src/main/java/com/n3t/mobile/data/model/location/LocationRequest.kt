package com.n3t.mobile.data.model.location

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua LocationRequest trong module hien tai. */
data class LocationRequest(
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)
