package com.n3t.mobile.data.repositories

import com.n3t.mobile.core.services.NetworkService
import com.n3t.mobile.data.api.HandleApiResponse
import com.n3t.mobile.data.datasources.remote.N3TApiService
import com.n3t.mobile.data.model.api_util.Either
import com.n3t.mobile.data.model.api_util.ErrorType
import com.n3t.mobile.data.model.api_util.Failure
import com.n3t.mobile.data.model.api_util.toApiResponseFail
import com.n3t.mobile.data.model.authen.LogoutResponse
import com.google.gson.JsonElement
import com.n3t.mobile.data.model.authen.login.*
import com.n3t.mobile.data.model.authen.refresh_token.RefreshTokenRequest
import com.n3t.mobile.data.model.authen.refresh_token.RefreshTokenResponse
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPData
import com.n3t.mobile.data.model.authen.verify_otp.VerifyOTPRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Mo ta vai tro cua AuthenRepository trong module hien tai. */
interface AuthenRepository {
    /** Xu ly nghiep vu cua ham checkEmailExist. */
    suspend fun checkEmailExist(email: String): Either<Failure, GetAccountStatusResponse>
    /** Xu ly nghiep vu cua ham loginWithPassword. */
    suspend fun loginWithPassword(data: LoginWithPasswordRequest): Either<Failure, LoginWithPasswordResponse?>
    /** Xu ly nghiep vu cua ham resendOtp. */
    suspend fun resendOtp(data: ReSendOtpRequest): Either<Failure, ReSendOtpResponse?>
    /** Xu ly nghiep vu cua ham verifyOTP. */
    suspend fun verifyOTP(data: VerifyOTPRequest): Either<Failure, VerifyOTPData?>
    /** Xu ly nghiep vu cua ham register. */
    suspend fun register(data: VerifyOTPRequest): Either<Failure, VerifyOTPData?>
    /** Xu ly nghiep vu cua ham refreshToken. */
    suspend fun refreshToken(data: RefreshTokenRequest): Either<Failure, RefreshTokenResponse?>
    /** Xu ly nghiep vu cua ham forgotPassword. */
    suspend fun forgotPassword(data: PasswordForgotRequest): Either<Failure, PasswordForgotResponse?>
    /** Xu ly nghiep vu cua ham updatePassword. */
    suspend fun updatePassword(data: PasswordUpdateRequest): Either<Failure, PasswordUpdateResponse?>
    /** Xu ly nghiep vu cua ham logout. */
    suspend fun logout(): Either<Failure, LogoutResponse?>
    /** Xu ly nghiep vu cua ham getUserProfile. */
    suspend fun getUserProfile(): Either<Failure, JsonElement>
}

/** Mo ta vai tro cua AuthenRepositoryImpl trong module hien tai. */
class AuthenRepositoryImpl(
    private val remoteDataSource: N3TApiService,
    private val networkService: NetworkService,
) : AuthenRepository {

    /** Xu ly nghiep vu cua ham checkEmailExist. */
    override suspend fun checkEmailExist(email: String): Either<Failure, GetAccountStatusResponse> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let {
                return@withContext it
            }
            try {
                val data = GetAccountStatus(email)
                val response = remoteDataSource.checkEmailExist(data).execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        return@withContext Either.success(body)
                    }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }



    /** Xu ly nghiep vu cua ham loginWithPassword. */
    override suspend fun loginWithPassword(data: LoginWithPasswordRequest): Either<Failure, LoginWithPasswordResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let {
                return@withContext it
            }
            try {
                val response = remoteDataSource.loginWithPassword(data).execute()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        return@withContext Either.success(body)
                    }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham resendOtp. */
    override suspend fun resendOtp(data: ReSendOtpRequest): Either<Failure, ReSendOtpResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let {
                return@withContext it
            }
            try {
                val response = remoteDataSource.reSendOtp(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham verifyOTP. */
    override suspend fun verifyOTP(data: VerifyOTPRequest): Either<Failure, VerifyOTPData?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.verifyOTP(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham register. */
    override suspend fun register(data: VerifyOTPRequest): Either<Failure, VerifyOTPData?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                // Notice that `register` in N3TApiService returns ApiResponse<VerifyOTPData>, we need to map it if needed.
                val response = remoteDataSource.register(data).execute()
                if (response.isSuccessful) {
                    // Extracting the data field from ApiResponse
                    val body = response.body()
                    if (body != null && body.success == true) {
                        return@withContext Either.success(body.data)
                    }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham refreshToken. */
    override suspend fun refreshToken(data: RefreshTokenRequest): Either<Failure, RefreshTokenResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.refreshToken(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham forgotPassword. */
    override suspend fun forgotPassword(data: PasswordForgotRequest): Either<Failure, PasswordForgotResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.forgotPassword(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham updatePassword. */
    override suspend fun updatePassword(data: PasswordUpdateRequest): Either<Failure, PasswordUpdateResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.updatePassword(data).execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham logout. */
    override suspend fun logout(): Either<Failure, LogoutResponse?> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.logout().execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                }
                val responseFail = response.toApiResponseFail()?.message
                return@withContext Either.failure(
                    Failure(ErrorType.SERVER_RESPONSE_ERROR)
                )
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }

    /** Xu ly nghiep vu cua ham getUserProfile. */
    override suspend fun getUserProfile(): Either<Failure, JsonElement> =
        withContext(Dispatchers.IO) {
            HandleApiResponse.whenInternetError(networkService)?.let { return@withContext it }
            try {
                val response = remoteDataSource.getUserProfile().execute()
                if (response.isSuccessful) {
                    response.body()?.let { return@withContext Either.success(it) }
                        ?: return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
                }
                return@withContext Either.failure(Failure(ErrorType.SERVER_RESPONSE_ERROR))
            } catch (e: Exception) {
                return@withContext Either.failure(Failure(ErrorType.SERVER_ERROR))
            }
        }
}


