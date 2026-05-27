package com.n3t.mobile.data.model.authen.login

import com.google.gson.annotations.SerializedName
/** Mo ta vai tro cua PasswordRequiredRequest trong module hien tai. */
data class PasswordRequiredRequest(
    @SerializedName("password")
    val password: String,
    @SerializedName("code")
    val code: String,
)

/** Mo ta vai tro cua PasswordRequiredResponse trong module hien tai. */
data class PasswordRequiredResponse(
    @SerializedName("access_token")
    val accessToken: String? = null,
    @SerializedName("refresh_token")
    val refreshToken: String? = null,
)

