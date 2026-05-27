package com.n3t.mobile.data.model.map

/** Mo ta vai tro cua Map3DType trong module hien tai. */
enum class Map3DType {
    DUSK,
    DAWN,
    DAY,
    NIGHT,
    FLOW_THEME,
    AUTO;

    /** Xu ly nghiep vu cua ham getMapStyle. */
    fun getMapStyle(): String? {
        return when (this) {
            DUSK -> "dusk"
            DAWN -> "dawn"
            DAY -> "day"
            NIGHT -> "night"
            else -> null
        }
    }
}

