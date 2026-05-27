package com.n3t.mobile.data.model.authen.verify_otp

/** Mo ta vai tro cua VerifyOTPStatus trong module hien tai. */
enum class VerifyOTPStatus {
    RESEND,
    COUNT_DOWN,
}

/** Mo ta vai tro cua VerifyOTPState trong module hien tai. */
data class VerifyOTPState(
    val otpCodeError: Int? = null,
    val otpCode: String = "",
)

