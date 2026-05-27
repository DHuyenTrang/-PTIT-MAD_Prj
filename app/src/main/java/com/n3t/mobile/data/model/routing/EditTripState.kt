package com.n3t.mobile.data.model.routing

/** Mo ta vai tro cua EditTripState trong module hien tai. */
enum class EditTripState {
    EDITING_START_POINT,
    ADDING_WAYPOINT, // di?m d?ng/di?m trung gian
    EDITING_END_POINT,
    NONE
}
