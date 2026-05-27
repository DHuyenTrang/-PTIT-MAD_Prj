package com.n3t.mobile.data.model.authen.verify_otp

/** Trang thai dieu khien nut gui lai OTP va bo dem thoi gian. */
enum class VerifyOTPStatus {
    RESEND,
    COUNT_DOWN,
}

/** State noi bo cho noi dung OTP va loi validate OTP. */
data class VerifyOTPState(
    val otpCodeError: Int? = null,
    val otpCode: String = "",
)

