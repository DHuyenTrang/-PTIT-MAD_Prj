package com.n3t.mobile.data.model.authen.login

import com.google.gson.annotations.SerializedName

/** Mo ta vai tro cua LoginWithPasswordRequest trong module hien tai. */
data class LoginWithPasswordRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

/** Mo ta vai tro cua LoginWithPasswordResponse trong module hien tai. */
data class LoginWithPasswordResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: LoginData? = null,
)

/** Mo ta vai tro cua LoginData trong module hien tai. */
data class LoginData(
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("refresh_token") val refreshToken: String? = null,
    @SerializedName("expire_time") val expireTime: Long? = null,
    @SerializedName("customer_id") val customerId: Int? = null,
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("email") val email: String? = null,
)

/** Mo ta vai tro cua GetAccountStatus trong module hien tai. */
data class GetAccountStatus(
    @SerializedName("email") val email: String,
)

/** Mo ta vai tro cua GetAccountStatusResponse trong module hien tai. */
data class GetAccountStatusResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: AccountStatusData? = null,
)

/** Mo ta vai tro cua AccountStatusData trong module hien tai. */
data class AccountStatusData(
    @SerializedName("has_password") val hasPassword: Boolean? = null,
    @SerializedName("is_registered") val isRegistered: Boolean? = null,
)

/** Mo ta vai tro cua PasswordForgotRequest trong module hien tai. */
data class PasswordForgotRequest(
    @SerializedName("email") val email: String,
)

/** Mo ta vai tro cua PasswordForgotResponse trong module hien tai. */
data class PasswordForgotResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
)

/** Mo ta vai tro cua PasswordUpdateRequest trong module hien tai. */
data class PasswordUpdateRequest(
    @SerializedName("old_password") val oldPassword: String? = null,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("otp_code") val otpCode: String? = null,
    @SerializedName("email") val email: String? = null,
)

/** Mo ta vai tro cua PasswordUpdateResponse trong module hien tai. */
data class PasswordUpdateResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
)

/** Mo ta vai tro cua ReSendOtpRequest trong module hien tai. */
data class ReSendOtpRequest(
    @SerializedName("email") val email: String,
)

/** Mo ta vai tro cua ReSendOtpResponse trong module hien tai. */
data class ReSendOtpResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
)


