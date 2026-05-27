package com.n3t.mobile.data.model.api_util

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua ApiResponse trong module hien tai. */
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null,
)

