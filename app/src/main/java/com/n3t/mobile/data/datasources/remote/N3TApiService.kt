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

/** Mo ta vai tro cua N3TApiService trong module hien tai. */
interface N3TApiService {

    // ====== AUTH ======

    @POST(ApiEndPoint.CHECK_EMAIL_EXIST)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham checkEmailExist. */
    fun checkEmailExist(@Body data: GetAccountStatus): Call<GetAccountStatusResponse>

    @POST(ApiEndPoint.LOGIN_WITH_PASSWORD)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham loginWithPassword. */
    fun loginWithPassword(@Body data: LoginWithPasswordRequest): Call<LoginWithPasswordResponse>

    @POST(ApiEndPoint.RESEND_OTP)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham reSendOtp. */
    fun reSendOtp(@Body data: ReSendOtpRequest): Call<ReSendOtpResponse>

    @POST(ApiEndPoint.PASSWORD_FORGOT)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham forgotPassword. */
    fun forgotPassword(@Body data: PasswordForgotRequest): Call<PasswordForgotResponse>

    @POST(ApiEndPoint.PASSWORD_UPDATE)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham updatePassword. */
    fun updatePassword(@Body data: PasswordUpdateRequest): Call<PasswordUpdateResponse>

    @POST(ApiEndPoint.VERIFY_OTP)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham verifyOTP. */
    fun verifyOTP(@Body body: VerifyOTPRequest): Call<VerifyOTPData>

    @POST(ApiEndPoint.REGISTER)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham register. */
    fun register(@Body body: VerifyOTPRequest): Call<ApiResponse<VerifyOTPData>>

    @POST(ApiEndPoint.REFRESH_TOKEN)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham refreshToken. */
    fun refreshToken(@Body body: RefreshTokenRequest): Call<RefreshTokenResponse>

    @POST(ApiEndPoint.LOGOUT)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham logout. */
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
    /** Goi API ben ngoai hoac endpoint backend thong qua ham getUserProfile. */
    fun getUserProfile(): Call<JsonElement>

    @PUT(ApiEndPoint.USER_PROFILE_APP)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham updateUserProfile. */
    fun updateUserProfile(@Body request: UpdateProfileRequest): Call<JsonElement>

    @POST(ApiEndPoint.CHANGE_PASSWORD)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham changePassword. */
    fun changePassword(@Body request: ChangePasswordRequest): Call<JsonElement>

    @DELETE(ApiEndPoint.DELETE_ACCOUNT)
    /** Goi API ben ngoai hoac endpoint backend thong qua ham deleteAccount. */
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
