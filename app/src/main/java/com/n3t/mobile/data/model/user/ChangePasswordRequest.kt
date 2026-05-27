package com.n3t.mobile.data.model.user

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua ChangePasswordRequest trong module hien tai. */
data class ChangePasswordRequest(
    @SerializedName("oldPassword") val oldPassword: String,
    @SerializedName("newPassword") val newPassword: String
)
