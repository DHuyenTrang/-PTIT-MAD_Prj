package com.n3t.mobile.data.model.road

/** Mo ta vai tro cua SearchRouteType trong module hien tai. */
enum class SearchRouteType(val value: Int)  {
    OSRM(0), VALHALLA(1), GOOGLE(2);

    /** Xu ly nghiep vu cua ham toString. */
    override fun toString(): String {
        return when (this) {
            OSRM -> "osrm"
            VALHALLA -> "valhalla"
            GOOGLE -> "google"
        }
    }
}

