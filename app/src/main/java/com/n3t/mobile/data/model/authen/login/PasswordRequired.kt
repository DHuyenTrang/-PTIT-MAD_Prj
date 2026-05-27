package com.n3t.mobile.data.model.authen.login

import com.google.gson.annotations.SerializedName
/** Body dat mat khau khi backend yeu cau ma xac thuc kem mat khau moi. */
data class PasswordRequiredRequest(
    @SerializedName("password")
    val password: String,
    @SerializedName("code")
    val code: String,
)

/** Response tra ve token sau khi dat mat khau thanh cong. */
data class PasswordRequiredResponse(
    @SerializedName("access_token")
    val accessToken: String? = null,
    @SerializedName("refresh_token")
    val refreshToken: String? = null,
)

