package com.n3t.mobile.data.model.user

import com.google.gson.annotations.SerializedName

/** Body doi mat khau cua nguoi dung dang dang nhap. */
data class ChangePasswordRequest(
    @SerializedName("oldPassword") val oldPassword: String,
    @SerializedName("newPassword") val newPassword: String
)
