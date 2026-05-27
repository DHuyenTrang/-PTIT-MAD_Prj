package com.n3t.mobile.data.model.app_profile

/** Mo ta vai tro cua LocationPuckType trong module hien tai. */
enum class LocationPuckType {
    NATIONAL_FLAG,
    CAR_ICON_3D,
    NORMAL
}

/** Mo ta vai tro cua LocationPuckProfile trong module hien tai. */
data class LocationPuckProfile(
    val type: LocationPuckType = LocationPuckType.NORMAL,
    val icon: String = ""
)

