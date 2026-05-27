package com.n3t.mobile.data.model.traffic

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua SearchPointResponse trong module hien tai. */
data class SearchPointResponse(
    @SerializedName("data") val data: String
)

