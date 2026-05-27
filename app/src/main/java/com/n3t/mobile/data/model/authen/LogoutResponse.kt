package com.n3t.mobile.data.model.authen

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua LogoutResponse trong module hien tai. */
data class LogoutResponse(
    @SerializedName("success") val success: Boolean? = null,
)
