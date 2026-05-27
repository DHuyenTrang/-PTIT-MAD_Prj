package com.n3t.mobile.data.model.car

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua PenaltyNotificationRequest trong module hien tai. */
data class PenaltyNotificationRequest(
    @SerializedName("enable_penalty_notification") val enablePenaltyNotification: Boolean,
)

