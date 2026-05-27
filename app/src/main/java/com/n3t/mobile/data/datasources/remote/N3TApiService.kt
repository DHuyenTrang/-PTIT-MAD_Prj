package com.n3t.mobile.data.datasources.remote

import com.n3t.mobile.data.api.ApiEndPoint
import com.n3t.mobile.data.model.api_util.ApiResponse
import com.n3t.mobile.data.model.authen.LogoutResponse
import com.n3t.mobile.data.model.authen.login.*
import com.n3t.mobile.data.model.tracking.RequestTrackingMovementModel
import com.n3t.mobile.data.model.tracking.RequestTrackingMovementModelV2
import com.n3t.mobile.data.model.tracking.ResponseReverseMultipleLocation
import com.n3t.mobile.data.model.tracking.TrackingHistoryInformation
import com.n3t.mobile.data.model.authen.refresh_token.RefreshTokenRequest
import com.n3t.mobile.data.model.authen.refresh_token.RefreshTokenResponse
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPData
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPRequest
import com.n3t.mobile.data.model.car.AddLicensePlateRequest
import com.n3t.mobile.data.model.car.LookupLicensePlateRequest
import com.n3t.mobile.data.model.car.RequestDeleteLicensePlate
import com.n3t.mobile.data.model.car.TrafficInfoModel
import com.n3t.mobile.data.model.search_map.PlaceDetailResponseModel
import com.n3t.mobile.data.model.search_map.PlaceResponseModel
import com.n3t.mobile.data.model.search_map.SearchRouteRequest
import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import com.n3t.mobile.data.model.user.ChangePasswordRequest
import com.n3t.mobile.data.model.user.UpdateProfileRequest
import com.n3t.mobile.data.model.location.LocationRequest
import com.n3t.mobile.data.model.location.LocationResponse
import retrofit2.http.DELETE
import retrofit2.http.PUT

/** Retrofit service dinh nghia cac endpoint backend cua ung dung N3T. */
interface N3TApiService {

    // ====== AUTH ======

    @POST(ApiEndPoint.CHECK_EMAIL_EXIST)
    /** Goi endpoint kiem tra email de biet tai khoan da dang ky va co mat khau hay chua. */
    fun checkEmailExist(@Body data: GetAccountStatus): Call<GetAccountStatusResponse>

    @POST(ApiEndPoint.LOGIN_WITH_PASSWORD)
    /** Goi endpoint dang nhap bang email/mat khau, response chua access token va refresh token. */
    fun loginWithPassword(@Body data: LoginWithPasswordRequest): Call<LoginWithPasswordResponse>

    @POST(ApiEndPoint.RESEND_OTP)
    /** Goi endpoint gui lai OTP cho email cua nguoi dung. */
    fun reSendOtp(@Body data: ReSendOtpRequest): Call<ReSendOtpResponse>

    @POST(ApiEndPoint.PASSWORD_FORGOT)
    /** Goi endpoint bat dau quy trinh quen mat khau. */
    fun forgotPassword(@Body data: PasswordForgotRequest): Call<PasswordForgotResponse>

    @POST(ApiEndPoint.PASSWORD_UPDATE)
    /** Goi endpoint cap nhat mat khau bang mat khau cu hoac OTP. */
    fun updatePassword(@Body data: PasswordUpdateRequest): Call<PasswordUpdateResponse>

    @POST(ApiEndPoint.VERIFY_OTP)
    /** Goi endpoint xac thuc OTP cho luong dang nhap OTP. */
    fun verifyOTP(@Body body: VerifyOTPRequest): Call<VerifyOTPData>

    @POST(ApiEndPoint.REGISTER)
    /** Goi endpoint dang ky tai khoan moi sau khi nhap OTP hop le. */
    fun register(@Body body: VerifyOTPRequest): Call<ApiResponse<VerifyOTPData>>

    @POST(ApiEndPoint.REFRESH_TOKEN)
    /** Goi endpoint lam moi token khi access token het han. */
    fun refreshToken(@Body body: RefreshTokenRequest): Call<RefreshTokenResponse>

    @POST(ApiEndPoint.LOGOUT)
    /** Goi endpoint dang xuat phien dang nhap hien tai. */
    fun logout(): Call<LogoutResponse>

    // ====== LICENSE PLATE ======
    @POST(ApiEndPoint.CAR_ADD)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham addLicensePlate. */
    fun addLicensePlate(@Body body: AddLicensePlateRequest): Call<JsonElement>

    @POST(ApiEndPoint.LICENSE_PLATE_QUERY)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham licensePlateQuery. */
    fun licensePlateQuery(@Body body: LookupLicensePlateRequest): Call<List<TrafficInfoModel>>

    @GET(ApiEndPoint.GET_LICENSE_PLATES)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham getLicensePlates. */
    fun getLicensePlates(): Call<ApiResponse<List<String>>>

    @POST(ApiEndPoint.DELETE_LICENSE_PLATE)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham deleteLicensePlate. */
    fun deleteLicensePlate(@Body body: RequestDeleteLicensePlate): Call<JsonElement>


    // ====== PROFILE / USER ======
    @GET(ApiEndPoint.USER_PROFILE_APP)
    /** Goi endpoint lay ho so nguoi dung tren app. */
    fun getUserProfile(): Call<JsonElement>

    @PUT(ApiEndPoint.USER_PROFILE_APP)
    /** Goi endpoint cap nhat thong tin ho so nguoi dung. */
    fun updateUserProfile(@Body request: UpdateProfileRequest): Call<JsonElement>

    @POST(ApiEndPoint.CHANGE_PASSWORD)
    /** Goi endpoint doi mat khau cho tai khoan dang dang nhap. */
    fun changePassword(@Body request: ChangePasswordRequest): Call<JsonElement>

    @DELETE(ApiEndPoint.DELETE_ACCOUNT)
    /** Goi endpoint xoa tai khoan nguoi dung. */
    fun deleteAccount(): Call<JsonElement>

    // ====== LOCATION ======
    @POST(ApiEndPoint.LOCATION_FAVORITE)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham addFavoriteLocation. */
    fun addFavoriteLocation(@Body request: LocationRequest): Call<JsonElement>

    @GET(ApiEndPoint.LOCATION_FAVORITE)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham getFavoriteLocations. */
    fun getFavoriteLocations(): Call<ApiResponse<List<LocationResponse>>>

    @POST(ApiEndPoint.LOCATION_HISTORY)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham saveSearchHistory. */
    fun saveSearchHistory(@Body request: LocationRequest): Call<JsonElement>

    @GET(ApiEndPoint.LOCATION_RECENT)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham getRecentLocations. */
    fun getRecentLocations(): Call<ApiResponse<List<LocationResponse>>>

    // ====== TRACKING / HISTORY ======
    @POST(ApiEndPoint.TRACKING_MOVEMENT)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham trackingMovement. */
    fun trackingMovement(@Body body: RequestTrackingMovementModel): Call<JsonElement>

    @POST(ApiEndPoint.TRACKING_MOVEMENT) // Use same or V2 path if available
    /** Goi API ben ngoai hoac endpoint backend thong qua ham trackingMovementV2. */
    fun trackingMovementV2(@Body body: RequestTrackingMovementModelV2): Call<JsonElement>

    @GET(ApiEndPoint.TRACKING_HISTORY)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham trackingHistory. */
    fun trackingHistory(
        @Query("beginTime") beginTime: Long,
        @Query("endTime") endTime: Long,
    ): Call<ApiResponse<List<TrackingHistoryInformation>>>

}
