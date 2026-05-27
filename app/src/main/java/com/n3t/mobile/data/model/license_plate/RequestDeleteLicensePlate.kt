package com.n3t.mobile.data.model.license_plate

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua RequestDeleteLicensePlate trong module hien tai. */
data class RequestDeleteLicensePlate (
    @SerializedName("license_plate") val licensePlate : List<String>
)

