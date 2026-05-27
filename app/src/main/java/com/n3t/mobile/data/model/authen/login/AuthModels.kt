package com.n3t.mobile.data.model.authen.login

import com.google.gson.annotations.SerializedName

/** Body gui len API dang nhap bang email va mat khau. */
data class LoginWithPasswordRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

/** Response tong quat cua API dang nhap bang mat khau. */
data class LoginWithPasswordResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: LoginData? = null,
)

/** Du lieu phien dang nhap dung de luu token va thong tin user vao AppStore. */
data class LoginData(
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("refresh_token") val refreshToken: String? = null,
    @SerializedName("expire_time") val expireTime: Long? = null,
    @SerializedName("customer_id") val customerId: Int? = null,
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("email") val email: String? = null,
)

/** Body gui len API kiem tra trang thai tai khoan theo email. */
data class GetAccountStatus(
    @SerializedName("email") val email: String,
)

/** Response cho biet email da dang ky va co mat khau hay chua. */
data class GetAccountStatusResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: AccountStatusData? = null,
)

/** Trang thai tai khoan dung de chon luong dang ky, dang nhap mat khau hoac dang nhap OTP. */
data class AccountStatusData(
    @SerializedName("has_password") val hasPassword: Boolean? = null,
    @SerializedName("is_registered") val isRegistered: Boolean? = null,
)

/** Body gui len API quen mat khau. */
data class PasswordForgotRequest(
    @SerializedName("email") val email: String,
)

/** Response cua API quen mat khau. */
data class PasswordForgotResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
)

/** Body cap nhat mat khau, ho tro ca doi bang mat khau cu va dat lai bang OTP. */
data class PasswordUpdateRequest(
    @SerializedName("old_password") val oldPassword: String? = null,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("otp_code") val otpCode: String? = null,
    @SerializedName("email") val email: String? = null,
)

/** Response cua API cap nhat mat khau. */
data class PasswordUpdateResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
)

/** Body yeu cau backend gui lai OTP cho email. */
data class ReSendOtpRequest(
    @SerializedName("email") val email: String,
)

/** Response cua API gui lai OTP. */
data class ReSendOtpResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
)


