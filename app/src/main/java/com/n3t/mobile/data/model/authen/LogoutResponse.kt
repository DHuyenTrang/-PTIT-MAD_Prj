package com.n3t.mobile.data.model.authen

import com.google.gson.annotations.SerializedName

/** Response toi thieu cua API dang xuat tai khoan. */
data class LogoutResponse(
    @SerializedName("success") val success: Boolean? = null,
)
