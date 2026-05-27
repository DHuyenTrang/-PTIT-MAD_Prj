package com.n3t.mobile.data.model.nominatim

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua GridDataModel trong module hien tai. */
data class GridDataModel (
    @SerializedName("geohash") val geohash: String?,
    @SerializedName("osm") val osm: ArrayList<OsmModel>?,
)
