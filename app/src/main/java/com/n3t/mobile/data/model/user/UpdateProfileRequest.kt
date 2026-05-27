package com.n3t.mobile.data.model.user

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua UpdateProfileRequest trong module hien tai. */
data class UpdateProfileRequest(
    @SerializedName("fullName") val fullName: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("avatarUrl") val avatarUrl: String?
)
