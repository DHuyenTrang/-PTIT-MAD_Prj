package com.n3t.mobile.data.model.map

/** Mo ta vai tro cua MapType trong module hien tai. */
enum class MapType {
    MAP_4D, MAP_3D, SATELLITE, AUTO_FOCUS
}

/** Xu ly nghiep vu cua ham MapType. */
fun MapType.getDescription(): String {
    return when (this) {
        MapType.MAP_4D -> "MAP_4D"
        MapType.MAP_3D -> "MAP_3D"
        MapType.SATELLITE -> "SATELLITE"
        MapType.AUTO_FOCUS -> "AUTO_FOCUS"
    }
}
