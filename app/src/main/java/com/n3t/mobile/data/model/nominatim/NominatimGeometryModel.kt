package com.n3t.mobile.data.model.nominatim

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua NominatimGeometryModel trong module hien tai. */
data class NominatimGeometryModel (
    @SerializedName("coordinates") val coordinates: ArrayList<ArrayList<Double?>?>?,
)
