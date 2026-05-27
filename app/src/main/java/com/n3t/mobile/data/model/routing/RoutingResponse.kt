package com.n3t.mobile.data.model.routing

import com.google.gson.annotations.SerializedName
import com.google.gson.internal.LinkedTreeMap

/** Mo ta vai tro cua RouteResponse trong module hien tai. */
data class RouteResponse(
    @SerializedName("type") val type: String,
    @SerializedName("routes") val routes: List<Any>,
) {
    companion object {
        /** Xu ly nghiep vu cua ham fromJson. */
        fun fromJson(json: LinkedTreeMap<String, Any>): RouteResponse {
            val type = json["type"] as? String ?: ""
            return RouteResponse(type, emptyList())
        }
    }
}

/** Mo ta vai tro cua SampleRouteStepData trong module hien tai. */
data class SampleRouteStepData(
    @SerializedName("step_geometry") val stepGeometry: String? = null,
    @SerializedName("geohash") val geohash: ArrayList<String>? = null,
)
