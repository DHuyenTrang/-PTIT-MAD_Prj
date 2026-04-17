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

interface N3TApiService {

    // ====== AUTH ======

    @POST(ApiEndPoint.CHECK_EMAIL_EXIST)
    fun checkEmailExist(@Body data: GetAccountStatus): Call<GetAccountStatusResponse>

    @POST(ApiEndPoint.LOGIN_WITH_PASSWORD)
    fun loginWithPassword(@Body data: LoginWithPasswordRequest): Call<LoginWithPasswordResponse>

    @POST(ApiEndPoint.RESEND_OTP)
    fun reSendOtp(@Body data: ReSendOtpRequest): Call<ReSendOtpResponse>

    @POST(ApiEndPoint.PASSWORD_FORGOT)
    fun forgotPassword(@Body data: PasswordForgotRequest): Call<PasswordForgotResponse>

    @POST(ApiEndPoint.PASSWORD_UPDATE)
    fun updatePassword(@Body data: PasswordUpdateRequest): Call<PasswordUpdateResponse>

    @POST(ApiEndPoint.VERIFY_OTP)
    fun verifyOTP(@Body body: VerifyOTPRequest): Call<VerifyOTPData>

    @POST(ApiEndPoint.REGISTER)
    fun register(@Body body: VerifyOTPRequest): Call<ApiResponse<VerifyOTPData>>

    @POST(ApiEndPoint.REFRESH_TOKEN)
    fun refreshToken(@Body body: RefreshTokenRequest): Call<RefreshTokenResponse>

    @POST(ApiEndPoint.LOGOUT)
    fun logout(): Call<LogoutResponse>

    // ====== LICENSE PLATE ======
    @POST(ApiEndPoint.CAR_ADD)
    fun addLicensePlate(@Body body: AddLicensePlateRequest): Call<JsonElement>

    @POST(ApiEndPoint.LICENSE_PLATE_QUERY)
    fun licensePlateQuery(@Body body: LookupLicensePlateRequest): Call<List<TrafficInfoModel>>

    @GET(ApiEndPoint.GET_LICENSE_PLATES)
    fun getLicensePlates(): Call<ApiResponse<List<String>>>

    @POST(ApiEndPoint.DELETE_LICENSE_PLATE)
    fun deleteLicensePlate(@Body body: RequestDeleteLicensePlate): Call<JsonElement>


    // ====== PROFILE / USER ======
    @GET(ApiEndPoint.USER_PROFILE_APP)
    fun getUserProfile(): Call<JsonElement>

    @PUT(ApiEndPoint.USER_PROFILE_APP)
    fun updateUserProfile(@Body request: UpdateProfileRequest): Call<JsonElement>

    @POST(ApiEndPoint.CHANGE_PASSWORD)
    fun changePassword(@Body request: ChangePasswordRequest): Call<JsonElement>

    @DELETE(ApiEndPoint.DELETE_ACCOUNT)
    fun deleteAccount(): Call<JsonElement>

    // ====== LOCATION ======
    @POST(ApiEndPoint.LOCATION_FAVORITE)
    fun addFavoriteLocation(@Body request: LocationRequest): Call<JsonElement>

    @GET(ApiEndPoint.LOCATION_FAVORITE)
    fun getFavoriteLocations(): Call<ApiResponse<List<LocationResponse>>>

    @POST(ApiEndPoint.LOCATION_HISTORY)
    fun saveSearchHistory(@Body request: LocationRequest): Call<JsonElement>

    @GET(ApiEndPoint.LOCATION_RECENT)
    fun getRecentLocations(): Call<ApiResponse<List<LocationResponse>>>

    // ====== TRACKING / HISTORY ======
    @POST(ApiEndPoint.TRACKING_MOVEMENT)
    fun trackingMovement(@Body body: RequestTrackingMovementModel): Call<JsonElement>

    @POST(ApiEndPoint.TRACKING_MOVEMENT) // Use same or V2 path if available
    fun trackingMovementV2(@Body body: RequestTrackingMovementModelV2): Call<JsonElement>

    @GET(ApiEndPoint.TRACKING_HISTORY)
    fun trackingHistory(
        @Query("beginTime") beginTime: Long,
        @Query("endTime") endTime: Long,
    ): Call<ApiResponse<List<TrackingHistoryInformation>>>

}
