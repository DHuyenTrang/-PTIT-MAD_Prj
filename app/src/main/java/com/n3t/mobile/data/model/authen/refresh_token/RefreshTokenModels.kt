package com.n3t.mobile.data.model.authen.refresh_token

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua RefreshTokenRequest trong module hien tai. */
data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String,
)

/** Mo ta vai tro cua RefreshTokenResponse trong module hien tai. */
data class RefreshTokenResponse(
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("refresh_token") val refreshToken: String? = null,
    @SerializedName("expire_time") val expireTime: Long? = null,
)
