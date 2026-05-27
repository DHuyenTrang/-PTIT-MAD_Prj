package com.n3t.mobile.data.model.location

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua LocationResponse trong module hien tai. */
data class LocationResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?
)
